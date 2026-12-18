# Runbook — manual commands (canary deployment)

Run everything from the Demo root unless stated. One command at a time; there are no scripts
(except the Dashboard helper in step 15).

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
imports any missing images, configures Traefik only if needed, brings up the database, Kafka and both
tracks, waits until the Spring services really log `Started`, **keeps an existing canary split**
(it only applies `canary-0` when none exists), starts the two port-forwards, and prints a health check.
It never stores a password: `sudo` asks you, and only when K3s must be started or restarted or an
image must be imported. If your Wi-Fi address changed since K3s started, it says so and offers to restart K3s.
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

## 1. Images (build, tag, export, import, verify)

K3s uses containerd, not Docker, so Docker images must be imported into the `k8s.io` namespace
(the plain `default` namespace is invisible to the kubelet). `k8s.io` is containerd's name; it is not
a folder name.

```
# Build (needs the jar in <service>/target/). Explicit version tags:
docker build -t ewallet/customermgmt:hydrogen-v1.6.0   customerMgmt
docker build -t ewallet/programmngr-mgmt:hydrogen-v1.6.0 programMngrMgmt

# Export and import (sudo password required):
docker save ewallet/customermgmt:hydrogen-v1.6.0 ewallet/customermgmt:hydrogen-v1.7.0 \
            ewallet/programmngr-mgmt:hydrogen-v1.6.0 ewallet/programmngr-mgmt:hydrogen-v1.7.0 \
            apache/kafka:4.1.0 | sudo k3s ctr -n k8s.io images import -

# Verify:
sudo k3s ctr -n k8s.io images ls -q | grep -E 'ewallet|apache/kafka'
```

Pods use `imagePullPolicy: IfNotPresent`, so imported images are used and nothing is pulled from a registry.
`krakend:2.10.2` and `postgres:15` are public images that K3s pulls itself.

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
```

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

## 13. Finish a rollout / next release

The cycle repeats: **canary runs the new version, stable runs the current one.** After the canary reaches 100%,
the stable track still holds the OLD version, so it has to catch up before the next release can start.

**A. Finish the rollout (stable takes over the new version).** Keep the canary at 100% while stable updates.
A pod shows Ready after a few seconds, but a Spring service needs 55 to 70 s to really start, so do not send
traffic back until the log says `Started`.

```
# 1. stable gets the version the canary has (replaces the tag in all 5 places of the file)
sed -i 's/hydrogen-v1.6.0/hydrogen-v1.7.0/g' iwallet-k3s/applications/overlays/stable/kustomization.yaml
grep -n 'hydrogen-v' iwallet-k3s/applications/overlays/stable/kustomization.yaml     # check
kubectl apply -k iwallet-k3s/applications/overlays/stable --server-side
# 2. wait until both Spring services of stable have really started
kubectl -n iwallet-stable rollout status deploy/customermgmt-service deploy/programmngr-service
kubectl -n iwallet-stable logs deploy/customermgmt-service  | grep -E 'Started .* in'
kubectl -n iwallet-stable logs deploy/programmngr-service   | grep -E 'Started .* in'
# 3. send everyone back to stable (now the new version)
kubectl apply -k iwallet-k3s/routing/primary/canary-0
```

**B. Deploy the next release to the canary** (the canary is now idle, so nothing is at risk):

```
# 1. import the new image into K3s (step 1), e.g. v1.8.0:
docker save ewallet/customermgmt:hydrogen-v1.8.0 ewallet/programmngr-mgmt:hydrogen-v1.8.0 | sudo k3s ctr -n k8s.io images import -
# 2. canary gets the new version (replaces the tag in all 5 places of the file)
sed -i 's/hydrogen-v1.7.0/hydrogen-v1.8.0/g' iwallet-k3s/applications/overlays/canary/kustomization.yaml
grep -n 'hydrogen-v' iwallet-k3s/applications/overlays/canary/kustomization.yaml     # check
kubectl apply -k iwallet-k3s/applications/overlays/canary --server-side
# 3. wait for the real start, then test it alone on the test URL
kubectl -n iwallet-canary logs deploy/programmngr-service | grep -E 'Started .* in'
curl -k -si https://127.0.0.1:8081/__health | grep -i x-iwallet     # X-Iwallet-Release: hydrogen-v1.8.0
```

Then go back to step 10 (`canary-10`, `canary-20`, ... `canary-100`). The five tag places in an
overlay are the two `newTag` lines, the two `iWALLET_VERSION` patches and the `X-Iwallet-Release` header.
`start.sh` reads the tags from the overlays, so it imports the right images without being edited.
If the new release is bad at any point, `canary-0` returns everyone to stable.

Both tracks use the same database and the same Kafka consumer groups. The new version must work with the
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
kubectl delete namespace iwallet-stable iwallet-canary iwallet-infra
kubectl get pv                                   # volumes are kept (Retain)
kubectl delete pv <names of the released iwallet PVs>
kubectl delete storageclass local-path-retain
kubectl delete -f iwallet-k3s/routing/traefik-entrypoints.yaml   # Traefik restarts
# stop the two port-forwards with Ctrl-C in their terminals
```

Deleting the namespaces deletes the data in the database. Keep `iwallet-infra` to keep the data.
