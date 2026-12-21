# Troubleshooting (problems actually hit while building this)

| Symptom | Cause | Fix |
|---|---|---|
| `ImagePullBackOff` for `localhost:5000/ewallet/...` | The registry container is down, or that tag was never pushed | `ci/registry/registry.sh status`; `ci/registry/registry.sh up`; `curl -s http://127.0.0.1:5000/v2/ewallet/customermgmt/tags/list` shows which tags exist; then `kubectl -n <ns> rollout restart deploy/<name>` |
| `ImagePullBackOff` for an `ewallet/...` image without `localhost:5000` | An old overlay still names the image only in Docker's store (containerd cannot see it; this also happened once to an imported image whose cause was not found) | Use the registry: push the tag there and set `newName: localhost:5000/ewallet/<image>` in the overlay |
| Jenkins build is red: `A release is in progress: stable has N% and canary has M%` | A ramp is under way, so no side is idle. This is intentional, nothing live was changed | Finish the release (raise the new side to 100%) or roll back (`canary-0` or `canary-100`), then run the job with `BUILD_ALL` ticked (Jenkins will not retry a commit it already saw) |
| Build fails: `cannot read the traffic split` | `kubectl` in the Jenkins container cannot reach the cluster, or the routing was never applied | `docker exec iwallet-jenkins kubectl get nodes`; apply `routing/primary/canary-0`; the node-IP row below if K3s lost its API |
| First Jenkins run is `SUCCESS` but both stages say `skipped due to when conditional` | A first run has no earlier commit to compare | Build with Parameters, tick `BUILD_ALL` once |
| Pushed a commit but Jenkins does nothing | Polling runs every ~2 min; the job has not read the `Jenkinsfile` yet; the commit touched no service folder (docs or `iwallet-k3s/` only); the Branch Specifier is not `*/main` | Wait 3 min; run it once by hand; check the job's "Git Polling Log"; the stages list the folders they watch |
| Jenkins page does not open on 9090 | Container stopped, or port taken | `docker ps -a --filter name=iwallet-jenkins`; `docker start iwallet-jenkins`; `docker logs iwallet-jenkins`; port is `JENKINS_PORT` in `ci/config.env` |
| Jenkins stage `Check environment` fails | Registry, Docker or `kubectl` not reachable from the container | The step that failed is the last line of the log (`curl localhost:5000`, `docker version`, `kubectl get nodes`); `ci/setup.sh` re-checks all of them |
| A step stops with `TARGET is not known for <service>: run pick-target.sh first` (or `REF`, `TAG`) | The steps pass values in `.ci-state/<service>.env`; an earlier step did not run in this workspace, or the file was deleted | Run the earlier step named in the message, or set the value: `TARGET=canary TAG=... ci/pipeline/set-image-tag.sh customermgmt` |
| `set-image-tag.sh`: `expected the tag on at least 3 lines ... the overlay layout changed` | Someone reformatted the overlay, so the `sed` patterns match nothing. This stops the deploy on purpose | Compare `applications/overlays/<side>/kustomization.yaml` with the layout shown in yaml-explained file 23 (image block, two `iWALLET_VERSION` patches, `X-Iwallet-Release` header) |
| `deploy.sh`: `the traffic changed since this build started` | Someone moved the dial between choosing the side and deploying; the side is no longer idle. This stops the deploy on purpose | Finish or roll back the release, then rerun with `BUILD_ALL` |
| `curl -H 'X-Iwallet-Target: stable' ...:8081` answers `CANARY` | The `stable-direct` route is missing | `kubectl apply -k iwallet-k3s/routing/stable-direct`; `kubectl get ingressroute -A` |
| The header says `STABLE` but that build is not live | The header names the **namespace**, and a new build waits in `iwallet-stable` while the canary serves everyone | Read the weights: `kubectl -n iwallet-stable get traefikservice api-gateway-weighted -o jsonpath='{range .spec.weighted.services[*]}{.namespace}={.weight} {end}'` |
| Pod Ready but nothing works | Probes are TCP only | Check the app log for `Started ... in` and `kubectl -n iwallet-infra logs db-0 \| grep 'authentication failed'` |
| DB log: `password authentication failed for user "customermgmt" ... has no password assigned` | Init script creates roles without passwords | Runbook step 4 |
| Spring pod crash-loops: `No resolvable bootstrap urls` | Kafka host `broker` not resolvable | Make sure `broker-0` is Running; apps use `broker.iwallet-infra.svc.cluster.local:9092` |
| Kafka `CrashLoopBackOff`: `/opt/kafka/config/ file not writable` | The image rewrites its config at start | Already handled by the `copy-config` init container + emptyDir |
| `api-gateway` crash: `su-exec: setgroups: Operation not permitted` | Started as root with capabilities dropped | Already set `runAsUser: 1000` (the image supports it) |
| `kubectl apply -k` fails on the gateway ConfigMap, or `metadata.annotations: Too long` | 536 KB `krakend.json` + client-side apply annotation > 1 MiB | Use `--server-side` |
| `POST /programManager/` returns 500 `Failed to resolve 'walletcompliance-service'` | Service not part of this phase | Seed the demo record with SQL (runbook step 9) |
| Gateway returns 401 on API routes | Keycloak is not deployed; auth is intentionally not bypassed | Out of scope; routing itself is shown by `/__health` and the access log |
| `kubectl get pods` says "No resources found in default namespace" | The pods are in `iwallet-stable`, `iwallet-canary` and `iwallet-infra` | Use `-n iwallet-stable`, or `kubectl get pods -A \| grep iwallet`, or `kubectl config set-context --current --namespace=iwallet-stable` |
| `http://127.0.0.1:8080` returns 404, or `curl` reports an SSL error | The ports serve HTTPS only | Use `https://` and `curl -k` (self-signed certificate) |
| `localhost:8080` refuses connection | Port-forward not running (reboot, or Traefik pod replaced) | Restart the two port-forwards (runbook step 8) |
| `localhost:8080` returns 404 from Traefik | No IngressRoute holds `primary` | `kubectl get ingressroute,traefikservice -A`; re-run runbook step 7 |
| All traffic goes to stable even after `canary-50` | The weights were not applied, or the canary pods are not Ready | `kubectl -n iwallet-stable get traefikservice api-gateway-weighted -o yaml \| grep weight`; check the canary pods |
| Requests to the main URL return 404 or 500 after enabling a canary weight | Cross-namespace routing is off, so the splitter cannot reach the canary Service | Check `kubectl -n kube-system get deploy traefik -o yaml \| grep allowCrossNamespace`; re-apply runbook step 5 |
| Cannot tell which track answered on 8080 | The main URL adds no header | Count backends in Traefik's access log (runbook step 12), or use 8081 for the canary only |
| Spring pods start slowly / probes time out | Four JVMs starting at once on one node | Wait ~70 s; `kubectl top pods -A`; apply stable first, then canary |
| Pod cannot reach another namespace | NetworkPolicy by design | `kubectl get networkpolicy -A`; only stable/canary -> db:5432 and -> broker:9092 are allowed |
| Dashboard token rejected | Tokens last 1 h | Create a new one (runbook step 15) |
| `kubectl port-forward` to a Service stops following traffic changes | Port-forward to a Service binds to one pod when it starts | Always forward to `deploy/traefik`, never to stable/canary pods |
| Traefik change does not appear: `helm-install-traefik` job stays `Running` and logs `kubernetes cluster unreachable ... 10.43.0.1:443 i/o timeout` | The machine changed network, so K3s still uses its old node IP and pods cannot reach the API server or cluster DNS (pod to pod still works) | Compare `kubectl get nodes -o wide` with `ip -4 addr`; run `sudo systemctl restart k3s`; the K3s log shows `node IP ... not found in the host's network interfaces`; the job then completes by itself (a few minutes) |

Useful one-liners:

```
kubectl -n <ns> describe pod <pod> | tail -20
kubectl -n <ns> get events --sort-by=.lastTimestamp | tail -15
kubectl -n kube-system logs deploy/traefik --tail=50
kubectl -n kube-system get job helm-install-traefik
ci/registry/registry.sh status
docker exec iwallet-jenkins tail -80 /var/jenkins_home/jobs/iwallet-canary/builds/<n>/log
kubectl -n iwallet-infra exec -it db-0 -- sh -c 'psql -U "$POSTGRES_USER" -d programMngrMgmt'
```
