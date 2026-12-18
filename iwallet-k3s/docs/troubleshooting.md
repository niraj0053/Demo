# Troubleshooting (problems actually hit while building this)

| Symptom | Cause | Fix |
|---|---|---|
| `ImagePullBackOff` for `ewallet/...` | Image only in Docker, or imported into containerd's `default` namespace | Import into `k8s.io` (containerd's namespace name): `docker save <image> \| sudo k3s ctr -n k8s.io images import -` (runbook step 1), then `kubectl -n <ns> rollout restart deploy/<name>` |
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
kubectl -n iwallet-infra exec -it db-0 -- sh -c 'psql -U "$POSTGRES_USER" -d programMngrMgmt'
```
