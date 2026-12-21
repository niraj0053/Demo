# Runbook — manual commands (canary deployment)

Run everything from the Demo root unless stated. The commands below are the manual equivalents of the
scripts (`scripts/start.sh`, `scripts/stop.sh`, the Dashboard helper in step 15) and of the CI pipeline
(`ci/`, step 13 and 17); run one at a time.

```
cd /home/nirajkumar/practice/Demo
```

## One-click start and stop

```
bash iwallet-k3s/scripts/start.sh          # deploy / start everything, then health-check 8080 and 8081
bash iwallet-k3s/scripts/stop.sh           # stop apps, Kafka and database; K3s keeps running; data is kept
bash iwallet-k3s/scripts/stop.sh --all     # also stop K3s and all its containers (asks for sudo)
```

`start.sh` runs steps 0 to 9 below in order and can be run again at any time. It starts K3s if it is down,
starts the local image registry if it is down, imports the Kafka image if missing, configures Traefik only if needed, brings up the database, Kafka and both
tracks, waits until the Spring services really log `Started`, **keeps an existing canary split**
(it only applies `canary-0` when none exists), starts the two port-forwards, and prints a health check.
It never stores a password: `sudo` asks you, and only when K3s must be started or restarted or the
Kafka image must be imported (the `ewallet/*` images come from the registry, no sudo). If your Wi-Fi address changed since K3s started, it says so and offers to restart K3s.
`stop.sh` only stops port-forwards that `start.sh` started (pid files in `scripts/.run/`).
The manual steps below are what the scripts do, in case one of them needs to be run alone.

Two tracks run side by side: **stable** (`iwallet-stable`, the version everyone uses) and **canary**
(`iwallet-canary`, the new version). The main URL splits traffic between them by weight; the test
URL always reaches the canary.

## 0. Check K3s

```
kubectl get nodes -o wide
kubectl get pods -n kube-system
kubectl get ingressclass
kubectl get storageclass
kubectl top node
ss -ltn | grep -E ':(8080|8081)\b' || echo "8080/8081 free"
```

If the node IP shown here differs from `ip -4 addr show` (the machine changed Wi-Fi), see
troubleshooting: K3s must be restarted (`sudo systemctl restart k3s`).

## 1. Images: the local registry

The stable and canary overlays pull the `ewallet/*` images from a **local registry** at `localhost:5000`
(Docker container `iwallet-registry`), not from Docker's own store: K3s uses containerd, which cannot see
Docker's images. containerd reaches `127.0.0.1:5000` over plain HTTP (it allows that for localhost) with no
login, so no K3s setting and no sudo are involved. This only works because the registry runs on the same
machine as the single K3s node.

```
ci/registry/registry.sh up          # create / start the registry (safe to repeat; also done by ci/setup.sh)
ci/registry/registry.sh status      # is it answering, which images and tags it holds
```

Normally the pipeline builds and pushes (step 13). By hand, for one service and tag:

```
docker build -t localhost:5000/ewallet/customermgmt:hydrogen-v1.6.0 customerMgmt     # needs the jar in customerMgmt/target/
docker push  localhost:5000/ewallet/customermgmt:hydrogen-v1.6.0
curl -s http://127.0.0.1:5000/v2/ewallet/customermgmt/tags/list
```

Only `apache/kafka:4.1.0` is still imported into containerd (`start.sh` does it when missing, needs sudo):

```
docker save apache/kafka:4.1.0 | sudo k3s ctr -n k8s.io images import -
```

`krakend:2.10.2` and `postgres:15` are public images that K3s pulls itself. Pods use
`imagePullPolicy: IfNotPresent`: a tag is downloaded once per node, so every build needs a new tag.

## 2. Namespaces, database, Kafka

```
kubectl apply -f iwallet-k3s/namespaces/
kubectl apply -k infrastructure/db/k3s
kubectl -n iwallet-infra rollout status statefulset/db
kubectl apply -k infrastructure/mq/k3s
kubectl -n iwallet-infra rollout status statefulset/broker
```

## 3. Network policies

```
kubectl apply -k iwallet-k3s/policies/network-policies
```

## 4. One-time: set the service role passwords (fresh database only)

The init script creates the roles without passwords. Run this once per new volume. The values are
read from the same Secrets the applications use, and are not printed.

```
CU=$(kubectl -n iwallet-stable get secret customermgmt-db-credentials -o jsonpath='{.data.DB_USER}' | base64 -d)
CP=$(kubectl -n iwallet-stable get secret customermgmt-db-credentials -o jsonpath='{.data.DB_PASSWORD}' | base64 -d)
PU=$(kubectl -n iwallet-stable get secret programmngr-db-credentials -o jsonpath='{.data.DB_USER}' | base64 -d)
PP=$(kubectl -n iwallet-stable get secret programmngr-db-credentials -o jsonpath='{.data.DB_PASSWORD}' | base64 -d)
kubectl -n iwallet-infra exec -i db-0 -- sh -c 'psql -U "$POSTGRES_USER" -d postgres -v ON_ERROR_STOP=1 -v cu="$0" -v cp="$1" -v pu="$2" -v pp="$3"' "$CU" "$CP" "$PU" "$PP" <<'SQL'
ALTER ROLE :"cu" PASSWORD :'cp';
ALTER ROLE :"pu" PASSWORD :'pp';
SQL
unset CP PP
```

(This needs the stable Secrets to exist, so on a brand-new cluster run step 6 first, then this step, then
`kubectl -n iwallet-stable rollout restart deploy/customermgmt-service deploy/programmngr-service` and the same for `iwallet-canary`.)

## 5. Traefik settings (once per cluster)

This adds the two entrypoints, turns on cross-namespace routing (the splitter in `iwallet-stable` must
point at the gateway in `iwallet-canary`) and JSON access logs. Traefik redeploys, so the port-forwards
must be restarted afterwards.

```
kubectl apply -f iwallet-k3s/routing/traefik-entrypoints.yaml
kubectl -n kube-system rollout status deploy/traefik
kubectl -n kube-system get deploy traefik -o jsonpath='{range .spec.template.spec.containers[0].args[*]}{@}{"\n"}{end}' | grep -E 'primary|preview|allowCrossNamespace|accesslog'
```

K3s applies the change through a helm job; the new Traefik pod can take a minute to appear
(`kubectl -n kube-system get job helm-install-traefik`).

## 6. Deploy stable and canary

`--server-side` is required: the gateway ConfigMap (536 KB) would exceed the annotation size limit under client-side apply.

```
kubectl apply -k iwallet-k3s/applications/overlays/stable --dry-run=server --server-side
kubectl apply -k iwallet-k3s/applications/overlays/stable --server-side
kubectl apply -k iwallet-k3s/applications/overlays/canary --server-side
kubectl -n iwallet-stable rollout status deploy/customermgmt-service deploy/programmngr-service deploy/api-gateway
kubectl -n iwallet-canary rollout status deploy/customermgmt-service deploy/programmngr-service deploy/api-gateway
```

The Spring services take about 45 to 70 s to start. Confirm they really started (the TCP probe alone can mislead):

```
kubectl -n iwallet-stable logs deploy/programmngr-service | grep -E 'Started .* in|Application run failed'
```

## 7. Initial routing: everyone on stable, canary reachable only on the test URL

```
kubectl apply -k iwallet-k3s/routing/primary/canary-0
kubectl apply -k iwallet-k3s/routing/canary-direct
kubectl apply -k iwallet-k3s/routing/stable-direct
```

`stable-direct` adds a second test route on the same test URL: only requests with the header
`X-Iwallet-Target: stable` reach `iwallet-stable` (see step 13); all others still reach the canary.

`canary-0` = 0% of the main URL goes to the canary. The folders `canary-0`, `canary-10`, `canary-20` ... `canary-90`,
`canary-100` (and `canary-25`) differ only in the two weights. `canary-N` = N% to the canary.

## 8. Localhost endpoints (loopback only). Run each in its own terminal, leave running.

```
kubectl -n kube-system port-forward --address 127.0.0.1 deploy/traefik 8080:8100
kubectl -n kube-system port-forward --address 127.0.0.1 deploy/traefik 8081:8101
```

They target the Traefik deployment, so they do not need restarting when the split changes.
They stop on reboot or if the Traefik pod is replaced (e.g. after step 5).

Both ports serve **HTTPS** with Traefik's self-signed default certificate (subject `TRAEFIK DEFAULT CERT`):
use `https://` and let the client accept the certificate (`curl -k`, or the browser warning). Plain
`http://` to these ports returns 404. Between Traefik and the gateway the traffic is also HTTPS
(KrakenD's own certificate).

| URL | Reaches |
|---|---|
| `https://127.0.0.1:8080` | stable and canary, split by the weights applied in step 7 / 10 |
| `https://127.0.0.1:8081` | always the canary (response header `X-Iwallet-Environment: CANARY`) |

The main URL adds no environment header, because one route serves both tracks. Use the access log
(step 12) to see which track answered.

## 9. Test the real APIs

Gateway routes need a Keycloak JWT (Keycloak is not deployed). Without one the gateway must answer 401:

```
curl -k -s -o /dev/null -w '%{http_code}\n' -X POST -H 'Content-Type: application/json' -d '{}' https://127.0.0.1:8080/programManager/
```

Direct service APIs (temporary port-forward, stop it afterwards):

```
kubectl -n iwallet-stable port-forward --address 127.0.0.1 svc/programmngr-service 18085:8080
curl -s http://127.0.0.1:18085/programManager/demo-pm/exists
curl -s http://127.0.0.1:18085/programManager/demo-pm/isActive
```

Customer Management and its call to Program Management, from inside stable:

```
kubectl -n iwallet-stable exec deploy/customermgmt-service -- wget -qO- http://localhost:8080/customermgmt/domainConfifuration/isExists
kubectl -n iwallet-stable exec deploy/customermgmt-service -- wget -qO- http://programmngr-service:8080/programManager/demo-pm/isActive
```

Synthetic demo record (creating it through the API fails without walletcompliance):

```
kubectl -n iwallet-infra exec -i db-0 -- psql -U iwallet -d programMngrMgmt <<'SQL'
insert into "ProgramMngrRepository"(program_mngr_id, value) values ('demo-pm', '{"programManagerId":{"id":"demo-pm"},"name":"Demo PM (synthetic)","status":"ACTIVE"}') on conflict (program_mngr_id) do update set value=excluded.value;
SQL
```

## 10. Run a canary rollout

This is the usual case: the new build is in the canary (canary was at 0%). If the build went to
`iwallet-stable` instead (canary was at 100%), use the second row of the table in step 13.

1. Test the canary alone on the test URL (it gets no real traffic yet):
   ```
   curl -k -si https://127.0.0.1:8081/__health | grep -i x-iwallet
   ```
2. Give it a small share, then watch (step 12):
   ```
   kubectl apply -k iwallet-k3s/routing/primary/canary-10
   ```
3. If it is healthy, raise the share. Each command takes effect about 1 to 3 s later:
   ```
   kubectl apply -k iwallet-k3s/routing/primary/canary-20
   kubectl apply -k iwallet-k3s/routing/primary/canary-30     # ... in steps of 10 up to canary-90, then
   kubectl apply -k iwallet-k3s/routing/primary/canary-100
   ```
   Watch the logs and restarts for a while at each step (step 12) before raising it.
4. Finish (step 13).

## 11. Abort and go back to stable

```
kubectl apply -k iwallet-k3s/routing/primary/canary-0
```

Nothing is rebuilt or redeployed. The canary keeps running, idle, so you can read its logs.
If the new build is in `iwallet-stable` (ramping from the canary at 100%), abort with `canary-100` instead.

## 12. Watch the split and the errors

The split and the status codes per track come from Traefik's access log:

```
START=$(date -u +%Y-%m-%dT%H:%M:%SZ)
for i in $(seq 1 400); do curl -k -s -o /dev/null https://127.0.0.1:8080/__health; done
kubectl -n kube-system logs deploy/traefik --since-time=$START | grep '"RequestPort":"8080"' \
  | grep -o '"KubernetesServiceNamespace":"[^"]*"' | sort | uniq -c
```

Errors per track (count of backend status codes):

```
kubectl -n kube-system logs deploy/traefik --since=5m | grep '"RequestPort":"8080"' \
  | grep -o -E '"KubernetesServiceNamespace":"[^"]*"|"OriginStatus":[0-9]+' | paste - - | sort | uniq -c
```

Also watch: `kubectl -n iwallet-canary logs deploy/customermgmt-service --tail=100`,
`kubectl get pods -n iwallet-canary` (restarts) and `kubectl top pods -n iwallet-canary`.
There is no Prometheus or Grafana in this demo.

Continuous-request test while changing weights (a failed request is any status other than 200):

```
for i in $(seq 1 500); do curl -k -s -o /dev/null -w '%{http_code}\n' -m 2 https://127.0.0.1:8080/__health; sleep 0.03; done | sort | uniq -c
```

## 13. Releases: a new build goes to the side with no traffic

Jenkins (step 17) or `ci/pipeline/build-and-push.sh <customermgmt|programmngr>` reads the split first and picks the target:

| Split | New build goes to | Test it | Then ramp it |
|---|---|---|---|
| canary 0%, stable 100% | `iwallet-canary` | `curl -k -si https://127.0.0.1:8081/__health \| grep -i x-iwallet` | `canary-10`, `canary-20` ... `canary-100` |
| canary 100%, stable 0% | `iwallet-stable` | `curl -k -si -H 'X-Iwallet-Target: stable' https://127.0.0.1:8081/__health \| grep -i x-iwallet` | `canary-90` (stable 10%), `canary-80` ... `canary-0` |
| anything in between | nobody: the script exits with an error | | finish the release or `canary-0`, then rerun |

The script never changes traffic and never touches the side that serves users, so there is no longer a
"copy the new version into stable" step. When the new side reaches 100% the release is complete, and the
next build goes to the other side automatically. The namespaces keep their names, so after a release
`iwallet-stable` may be the idle side while the canary serves everyone; the header `X-Iwallet-Environment`
shows the namespace, not who is live.

What happens, as seven scripts in `ci/pipeline/` (each does one job and can be run alone; `build-and-push.sh` just runs them
in order, and Jenkins runs them as seven stages): `pick-target.sh` (choose the idle side or refuse), `build-image.sh`
(Maven build, `docker build`, tag `<pom version>-<commit>`), `push-image.sh` (to `localhost:5000`), `set-image-tag.sh`
(writes the tag into the target's overlay: `images:` `newTag`, the two `iWALLET_VERSION` patches and the
`X-Iwallet-Release` header; fails if fewer than 3 lines carry it), `deploy.sh` (checks again that the side is still
idle, then `kubectl apply -k`; Kubernetes rolls the pods and K3s pulls the new tag), `wait-started.sh` (waits for the log
line `Started ... in`) and `next-steps.sh` (prints test, ramp and roll-back commands). They pass `TARGET`, `TAG` and
`REF` in `.ci-state/<service>.env`. The overlay is edited in the folder named by `DEPLOY_DIR` and is **not committed**.
Details: [ci/README.md](../../ci/README.md).

The script does its own build and deliberately does **not** call the services' `build.sh`: that script stops and removes
any Docker container named like the service, deletes all dangling images and runs `mvn versions:set` on the poms.

By hand, from your checkout (the build runs on the machine with Docker, Maven and the cluster):

```
DRY_RUN=1 ci/pipeline/build-and-push.sh customermgmt        # only prints the target and why
ci/pipeline/pick-target.sh customermgmt                      # any single step can be run on its own, e.g. just the decision
DEPLOY_DIR=$PWD ci/pipeline/build-and-push.sh customermgmt  # builds, pushes, deploys to the idle side
FORCE_TARGET=canary ci/pipeline/build-and-push.sh customermgmt   # skip the traffic check (manual use only)
```

Stepping the traffic (any direction, same folders):

```
kubectl apply -k iwallet-k3s/routing/primary/canary-10      # canary 10%, stable 90%
kubectl apply -k iwallet-k3s/routing/primary/canary-90      # canary 90%, stable 10%
kubectl apply -k iwallet-k3s/routing/primary/canary-0       # everyone on stable
kubectl apply -k iwallet-k3s/routing/primary/canary-100     # everyone on the canary
```

Roll back at any time with the folder that sends everyone to the side that was live (`canary-0` or
`canary-100`); that side was never touched, so it still runs the previous version. A pod shows Ready after a
few seconds but Spring needs 20 to 70 s, which is why builds never go to a side that has traffic.

Both sides use the same database and the same Kafka consumer groups. The new version must work with the
current database schema, and the canary consumes real messages.

## 14. Status, logs, scaling, diffs

```
kubectl get pods -A -l app.kubernetes.io/part-of=iwallet -o wide
kubectl -n iwallet-stable logs deploy/api-gateway --tail=50
kubectl -n iwallet-canary logs deploy/customermgmt-service --tail=100
kubectl -n iwallet-stable scale deploy/programmngr-service --replicas=2
kubectl diff -k iwallet-k3s/applications/overlays/canary --server-side
kubectl get ingressroute,traefikservice,middleware,serverstransport -A
kubectl get networkpolicy -A
```

## 15. Kubernetes Dashboard v2.0.4

One command (script added next to your installer; it does not change any installer file):

```
bash /home/nirajkumar/practice/Demo/k3s-installer/dashboard-open.sh
```

It checks the dashboard is running, prints a 1-hour read-only token, keeps a loopback-only
port-forward up (reconnects automatically) and opens https://localhost:8443. Ctrl-C stops it.
If 8443 is busy it says so; use `LOCAL_PORT=9443 bash .../dashboard-open.sh`.

The same thing by hand:

```
kubectl -n kubernetes-dashboard port-forward --address 127.0.0.1 svc/kubernetes-dashboard 8443:443
kubectl -n kubernetes-dashboard create token dashboard-viewer --duration=1h
```

Open https://localhost:8443 (self-signed certificate), paste the token. The account is read-only
(`view` role): it shows Namespaces, Deployments, Pods and logs, Services, ConfigMaps and PVCs for
`iwallet-stable`, `iwallet-canary` and `iwallet-infra`. It cannot list Secrets, PersistentVolumes or Traefik
`IngressRoute`s and `TraefikService`s — show those with `kubectl`. Pick the namespace in the top bar first
(it starts on `default`, which is empty).

## 16. Remove the demonstration

```
kubectl delete -k iwallet-k3s/routing/primary/canary-0 --ignore-not-found
kubectl delete -k iwallet-k3s/routing/canary-direct --ignore-not-found
kubectl delete -k iwallet-k3s/routing/stable-direct --ignore-not-found
kubectl delete namespace iwallet-stable iwallet-canary iwallet-infra
kubectl get pv                                   # volumes are kept (Retain)
kubectl delete pv <names of the released iwallet PVs>
kubectl delete storageclass local-path-retain
kubectl delete -f iwallet-k3s/routing/traefik-entrypoints.yaml   # Traefik restarts
# stop the two port-forwards with Ctrl-C in their terminals
```

Deleting the namespaces deletes the data in the database. Keep `iwallet-infra` to keep the data.

CI containers (not part of the cluster) are removed separately: `docker rm -f iwallet-jenkins`
(its data stays in the volume `iwallet-jenkins-home`), `ci/registry/registry.sh down` (keeps the images) or
`ci/registry/registry.sh purge` (deletes them).

## 17. CI pipeline (Jenkins)

```
ci/setup.sh                 # checks prerequisites, creates the registry, builds and starts Jenkins (127.0.0.1:9090)
docker logs --tail 30 iwallet-jenkins
docker exec iwallet-jenkins cat /var/jenkins_home/secrets/initialAdminPassword      # first unlock only
docker stop iwallet-jenkins          # / docker start iwallet-jenkins (it also restarts with Docker)
```

The one-time Jenkins setup (admin user, a read-only Git token as credential `git-read`, the Pipeline job on
`*/main` with Script Path `Jenkinsfile`, first run with `BUILD_ALL`) is in [ci/README.md](../../ci/README.md).
Jenkins checks the branch every ~2 minutes. A build log is in the Jenkins page, or
`docker exec iwallet-jenkins tail -80 /var/jenkins_home/jobs/iwallet-canary/builds/<n>/log`.
Names and ports are in `ci/config.env`.
