# iWallet on K3s — local canary deployment demonstration

Real iWallet services (`customermgmt-service`, `programmngr-service`, `api-gateway`) and a shared
`db` running on a single-node K3s. A new version is released as a **canary**: it receives a small,
adjustable share of the traffic on the main URL while the **stable** version keeps the rest. Native
Kubernetes resources and the Traefik bundled with K3s. Local only: `https://127.0.0.1:8080` (main,
split by weight) and `https://127.0.0.1:8081` (test, always the canary).

This replaced the earlier Blue-Green design; the old `iwallet-blue` and `iwallet-green` namespaces were deleted.

**Releases are automated.** A commit on `main` is built by Jenkins, pushed to a local registry
(`localhost:5000`) and deployed to whichever side has **0% of the traffic**: the canary normally, the
stable namespace while the canary carries 100%. Jenkins never changes the traffic; you raise or lower it
with `canary-N`. Details: [../ci/README.md](../ci/README.md), and "Releases" in the runbook (step 13).

One-click: `bash iwallet-k3s/scripts/start.sh` brings everything up, `bash iwallet-k3s/scripts/stop.sh`
stops it (data is kept); both are described at the top of the runbook.

Commands live in [docs/runbook.md](docs/runbook.md); problems in [docs/troubleshooting.md](docs/troubleshooting.md);
a plain-language walk through every YAML file in [docs/yaml-explained.md](docs/yaml-explained.md).

## Architecture

```
 127.0.0.1:8080 (main)                         127.0.0.1:8081 (test)
        |  kubectl port-forward, loopback only, target = Traefik deployment (stable)
        v                                              v
   Traefik entrypoint `primary`                   Traefik entrypoint `preview`     (kube-system)
        |                                              |
   IngressRoute -> TraefikService "api-gateway-weighted"      IngressRoute -> canary gateway only
        |  weight 100-N                  weight N
        v                                v                                v
  iwallet-stable                    iwallet-canary  <----------------------+
  api-gateway (KrakenD, HTTPS)      api-gateway
    customermgmt  programmngr         customermgmt  programmngr
        \_______________________________  iwallet-infra  _______________________________/
                          db (Postgres 15, PVC, Retain)     broker (Kafka 4.1, PVC)
```

Why this shape:

- **Three namespaces, not one.** Stable and canary keep the real service names (`customermgmt-service`
  etc., which are hard-coded in `krakend.json` and `remoteResources.yml`). A canary gateway in the
  stable namespace would call the stable services, so only a separate namespace gives a full-stack canary.
  A NetworkPolicy per namespace guarantees stable pods only talk to stable pods and canary pods to canary pods.
- **A weighted `TraefikService` does the split.** It lives in `iwallet-stable` and lists both gateways with
  weights. The five folders `routing/primary/canary-{0,10,25,50,100}` differ only in those two numbers.
  Changing the split is one `kubectl apply -k`.
- **Cross-namespace routing is switched on in Traefik** (`allowCrossNamespace`), because the splitter must
  point at a Service in another namespace. This loosens one isolation rule for the whole cluster.
- **Port-forward targets Traefik, not an application pod,** so changing the split never restarts it.
- **A new build goes to the idle side.** `ci/pipeline/pick-target.sh` reads the weights first (every pipeline step is its own script in `ci/pipeline/`): canary 0% means the
  build goes to `iwallet-canary`; stable 0% (canary at 100%) means it goes to `iwallet-stable`, so the side
  that serves users is never overwritten; any split in between makes the build fail on purpose.
  Namespace names never change, so `iwallet-stable` can briefly hold the newest, not yet live, build.
- **The test URL (8081) reaches the canary** unless the request carries `X-Iwallet-Target: stable`
  (route `routing/stable-direct`), which reaches `iwallet-stable`. Both routes add the demo headers
  `X-Iwallet-Environment` and `X-Iwallet-Release` (Traefik middleware, no application code touched); the first value is the
  **namespace** (`STABLE` or `CANARY`), not the role. The main URL adds no header,
  because one route serves both tracks; the split is read from Traefik's JSON access log.

## Where the files are

Each service owns its manifests in a `k3s/` folder next to its code and compose file:

| Service | Manifests |
|---|---|
| customermgmt-service | `../customerMgmt/k3s/` |
| programmngr-service | `../programMngrMgmt/k3s/` |
| api-gateway | `../apigateway/k3s/` |
| db | `../infrastructure/db/k3s/` |
| broker (Kafka) | `../infrastructure/mq/k3s/` |

Cross-cutting pieces stay here:

| Folder | Purpose |
|---|---|
| `namespaces/` | `iwallet-stable`, `iwallet-canary`, `iwallet-infra` |
| `applications/overlays/{stable,canary}` | version (image tag), track label, header values |
| `policies/network-policies/` | who may talk to whom |
| `routing/traefik-entrypoints.yaml` | Traefik entrypoints, cross-namespace routing, access log |
| `routing/primary/base` + `canary-{0..100}` | main URL, weighted splitter |
| `routing/canary-direct` | test URL, canary only |
| `routing/stable-direct` | test URL for the stable namespace, only with header `X-Iwallet-Target: stable` |
| `../ci/` | CI: `pipeline/` holds one script per step (`pick-target.sh`, `build-image.sh`, `push-image.sh`, `set-image-tag.sh`, `deploy.sh`, `wait-started.sh`, `next-steps.sh`; `build-and-push.sh` runs them in order), local registry (`registry/`), Jenkins container (`jenkins/`), `setup.sh`, `config.env` |
| `../Jenkinsfile` | the Jenkins pipeline (polls `main`, builds changed services) |

Original `docker-compose.yml` files are untouched copies.

## Dependency matrix (from the actual repository)

| | db | customermgmt-service | programmngr-service | api-gateway |
|---|---|---|---|---|
| Image | `postgres:15` | `ewallet/customermgmt:hydrogen-v1.x.0` | `ewallet/programmngr-mgmt:hydrogen-v1.x.0` | `krakend:2.10.2` |
| Stack | PostgreSQL 15 | Spring Boot 3.1, Java 17, Elastic APM agent | Spring Boot 3.0, Java 17, Elastic APM agent | KrakenD, 503 endpoints |
| Port | 5432 | 8080 | 8080 | 8080 (**HTTPS**, own certificate) |
| Needs | init dumps | db, Kafka | db, Kafka, walletcompliance* | Keycloak* (JWT on 491/503 endpoints) |
| Health | `pg_isready` | none exposed (TCP probe) | none exposed (TCP probe) | `/__health` |
| Migrations | dumps on first boot | none automatic | none automatic | n/a |
| Scheduled jobs | n/a | none | none | n/a |

`*` not part of this phase, see blockers.

## Verified results (measured on this machine)

| Check | Result |
|---|---|
| Pods | `db`, `broker`, and `api-gateway` + 2 Spring services in each of stable and canary are Ready; both Spring services in each track logged `Started … in 55 to 67 s` |
| Test URL | `https://127.0.0.1:8081` returned 200 with `X-Iwallet-Environment: CANARY`, `X-Iwallet-Release: hydrogen-v1.7.0` |
| Split accuracy | `canary-25`, 400 requests: **300 stable / 100 canary** (exactly 75/25), 0 failed. Traefik's weighted round robin is deterministic, so small samples are exact |
| Changing weights under load | 700 continuous requests while applying `canary-10 → 50 → 100 → 50 → 0`: **700 of 700 returned 200**. Counts observed per stage: 10% → 4 of 43, 50% → 20 of 40, 100% → 43 of 43, back to 50% → 21 of 43, 0% → 0 of 42 |
| Abort | `canary-0` sent 100% of requests to stable again within the next request window |
| Gateway auth | unchanged: routes without a JWT return 401 (authentication left intact) |
| Earlier results (measured under Blue-Green, not repeated for canary) | DB persistence across a `db-0` restart; one record readable through both environments; database and Kafka reachable only from the application namespaces |

**CI/CD pipeline (measured on this machine, Jenkins 2.x in Docker, 18 Dec 2026):**

| Check | Result |
|---|---|
| Pull from the local registry | A pod pulled the customermgmt image from `localhost:5000` in 200 ms, no K3s configuration and no sudo |
| First Jenkins run (started by hand, `BUILD_ALL` not ticked) | `SUCCESS` but both stages skipped: a first run has no earlier commit to compare, so the changed-files check matches nothing |
| Run with `BUILD_ALL` | Both services built, pushed (`hydrogen-v1.6.0-7e67a20`) and deployed to the canary in about 1.5 min; each logged `Started` about 20 s after rollout; test URL returned `X-Iwallet-Release: hydrogen-v1.6.0-7e67a20` |
| Automatic trigger | A commit touching only `customerMgmt/` started a build by itself 95 s after the push (`Started by an SCM change`); `programmngr` was skipped; the canary customermgmt pod changed to `…-28f0f45`, programmngr stayed on `…-7e67a20` |
| Idle-side rule (dry run) | 90/10 and 50/50: refused (exit 1); `canary-0`: target canary; `canary-100`: target stable; forced target honoured |
| Real build with canary at 100% | Deployed to `iwallet-stable`; canary pods untouched; `curl -H 'X-Iwallet-Target: stable' …:8081` returned `X-Iwallet-Environment: STABLE` with the new tag; without the header the test URL still returned `CANARY` |
| Ramp from the stable side | `canary-90` gave stable 4 of 40 requests (10%) in Traefik's log |

Not measured: the pipeline under real client traffic, a stop/start or reboot with the registry and
Jenkins in place, and any run with tests enabled.

Not re-measured after the move to canary: namespace isolation (the NetworkPolicies were copied from the
verified Blue-Green ones) and the Dashboard. "No downtime" is claimed only for this measured gateway
`/__health` traffic, not for real client sessions.

## Known limitations, assumptions and blockers

1. **Keycloak is not deployed.** The gateway validates JWTs against `keycloak:8080` on 491 of 503
   endpoints, so authenticated routes return 401 and the JWT flows are **untested**. Auth was not bypassed.
   A canary can therefore only be judged on `/__health`, logs, restarts and resource use, not on real API results.
2. **`walletcompliance-service` is not deployed.** `POST /programManager/` returns 500
   (`Failed to resolve 'walletcompliance-service'`). The synthetic record was seeded with SQL
   instead. `customermgmt-service` also calls `cso-service` and a bank service that do not exist here.
3. **Kafka was added with your approval** (single node, in `iwallet-infra`) because both Spring
   services crash at startup if `broker` does not resolve. Consumer group ids are hard-coded in the
   code, so stable and canary **share consumer groups**: the canary consumes real messages.
4. **Stable and canary share one database.** A version that changes the schema would affect both.
5. **Database role passwords are a manual one-time step.** The init script creates the
   `customermgmt` and `programmngr` roles without passwords, so logins fail until
   `ALTER ROLE ... PASSWORD` is run (runbook step 4). Pods look Ready regardless, because probes are TCP only.
6. **Probes are TCP checks:** the Spring services expose only `metrics,beans` over HTTP, so no real health endpoint exists.
7. Resource requests and limits are my estimates. Measured usage: gateway ~240 Mi, Spring services 320 to 435 Mi, Kafka ~450 Mi, db ~60 Mi.
8. `APM_ENABLED=true` in `.env` and no APM server exists, so the agent logs connection errors continuously.
9. Image versions: stable started at `hydrogen-v1.6.0` (matches `.env`); the first canary was `hydrogen-v1.7.0`.
   Since the pipeline was tested, the canary runs v1.6.0 **test builds** tagged `hydrogen-v1.6.0-<commit>`.
   Schema compatibility of v1.7.0 or later against the v8 dump is **not verified**.
10. `apigateway/k3s/config/krakend.json`, the certificates, the DB init SQL and the `*-credentials.env`
    files are **copies** (Kustomize cannot read outside a folder). Re-copy after changing the originals.
11. HTTPS on 8080/8081 uses Traefik's self-signed default certificate (clients must accept it); no real certificate was configured.
12. The K3s Traefik was customised with a `HelmChartConfig` (`routing/traefik-entrypoints.yaml`): two
    entrypoints, **cross-namespace routing on** (any route in the cluster may now reference a Service in
    another namespace), and JSON access logs. Your installer files were not changed. The port-forwards are
    plain processes and do not survive a reboot.
13. There is no metrics stack (Prometheus/Grafana). Canary health is judged from Traefik's access log,
    pod restarts, application logs and `kubectl top`.
14. `local-path-retain` keeps data volumes after the PVC is deleted; remove PVs manually when cleaning up.
15. **The node IP is fixed at K3s start.** When the machine changes network (the Wi-Fi address changed during
    this work from 10.194.253.220 to 192.168.1.113), pods lose access to the API server and cluster DNS until
    `sudo systemctl restart k3s` is run. Running pods keep running. See troubleshooting.

16. **CI/CD limits.**
    - The build **skips the tests**, like the project's own `build.sh`. The pipeline does not call `build.sh`, because
      that script stops and removes Docker containers named like the service, deletes all dangling images and runs
      `mvn versions:set` on the poms.
    - Jenkins **polls** GitHub every ~2 min (GitHub cannot call a laptop); it needs one manual run with
      `BUILD_ALL` to read the `Jenkinsfile`.
    - The pipeline **edits the overlay in the Demo folder and does not commit it**; Git keeps the last
      tag you committed. Promoting a build to "the version" is still manual (ramp with `canary-N`).
    - While a ramp is under way (both sides above 0%) new commits make the build **fail on purpose**; rerun
      with `BUILD_ALL` after finishing or rolling back, because Jenkins will not retry a commit it already saw.
    - A new pod is Ready on a TCP probe before Spring has started (20 to 60 s), which is why builds only
      go to the side with no traffic.
    - **Jenkins has the Docker socket and cluster-admin on this K3s** (root-equivalent on this machine). It
      listens on 127.0.0.1:9090 with an admin login; the installed plugins carried four published security
      advisories at install time. Do not expose the port.
    - The registry has no password, listens on 127.0.0.1 only, never deletes old tags, and works for K3s only
      because it runs on the same machine as a single node.
    - Linux only (host networking and the Docker socket path); macOS and Windows would need changes.
17. After a restart, K3s once refused to use the imported `customermgmt:hydrogen-v1.6.0` image (it tried to
    download it); the cause was not investigated. Stable now pulls from the registry too, which avoids it.

## Old Blue-Green stacks

`iwallet-blue` and `iwallet-green` were deleted and the clean network policies applied.

## Created files

`iwallet-k3s/` (this folder), `customerMgmt/k3s/`, `programMngrMgmt/k3s/`, `apigateway/k3s/`,
`infrastructure/db/k3s/`, `infrastructure/mq/k3s/`, `ci/`, `Jenkinsfile`, `iwallet-k3s/routing/stable-direct/`,
root `.gitignore`. Copied unmodified from the
original repo: source of the four services, their compose files, `common/`, `pom.xml`, db scripts, `.env`.
No existing Docker Compose file was modified.
