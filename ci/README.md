# CI pipeline with Jenkins: commit -> image in the local registry -> canary

```
git push (branch main)
   -> Jenkins (container iwallet-jenkins, http://127.0.0.1:9090) notices it within 2 minutes (poll)
   -> Jenkinsfile runs these steps, one stage each, for every service whose files changed
        1. pick-target.sh    read the traffic split, choose the side with 0% (or refuse)
        2. build-image.sh    mvn package + docker build -> localhost:5000/ewallet/<image>:<pom-version>-<commit>
        3. push-image.sh     docker push into the local registry (container iwallet-registry)
        4. set-image-tag.sh  write the new tag into that side's overlay
        5. deploy.sh         kubectl apply -k (K3s pulls from localhost:5000: no import, no sudo)
        6. wait-started.sh   wait for the Spring log line "Started ... in"
        7. next-steps.sh     print the test / ramp / roll-back commands
   -> the new side runs the new version with the traffic share it already had (0%)
   -> you raise it:  kubectl apply -k iwallet-k3s/routing/primary/canary-10   (then 20, 30 ...)
```

## One script per job

Each step is its own script in `ci/pipeline/`, does one thing, and can be run alone. They share settings and a few
helpers through `lib.sh` (sourced, never run) and hand values to each other in `.ci-state/<service>.env`
(`TARGET`, `TAG`, `REF`; git-ignored). Any of those values can also be given in the environment.

| Script | Single job | Needs | Gives |
|---|---|---|---|
| `pick-target.sh <service>` | Decide the side; only reads the traffic split | none | prints `canary`\|`stable`, records `TARGET`; exit 1 if no side is idle |
| `pick-target.sh --check <target>` | Is `<target>` still idle? | target | exit 0 or 1 |
| `build-image.sh <service>` | Maven build and `docker build`; pushes nothing | none | prints the image reference, records `TAG`, `REF` |
| `push-image.sh <service>` | `docker push` | `REF` | none |
| `set-image-tag.sh <service>` | Edit the overlay (3 lines per service; fails if fewer than 3 carry the tag) | `TARGET`, `TAG` | edited overlay, nothing applied |
| `deploy.sh <service>` | Re-check the target is still idle, `kubectl apply -k`, wait for the rollout; does nothing if the cluster is stopped | `TARGET` | none |
| `wait-started.sh <service>` | Wait for `Started ... in` in the pod log (the TCP probe is Ready long before) | `TARGET`, `TAG` | none |
| `next-steps.sh <service>` | Print how to test, ramp and roll back | `TARGET` | text |
| `build-and-push.sh <service>` | Only runs the steps above in order (manual use); `DRY_RUN=1` stops after the decision | none | none |

Why split: Jenkins shows which step failed, a failed stage can be rerun without rebuilding the image, and a step
such as `pick-target.sh` or `set-image-tag.sh` can be reused by another job (for example a promotion job). The
decision is made first and checked again in `deploy.sh`, because the traffic can change while the image builds.

## Where a new build goes: the side that has 0% traffic

The script reads the split (`TraefikService api-gateway-weighted`) before it builds anything.

| Split | New build goes to | Test it | Ramp it |
|---|---|---|---|
| canary 0%, stable 100% | `iwallet-canary` | `curl -k https://127.0.0.1:8081/__health` | `canary-10`, `canary-20` ... `canary-100` |
| canary 100%, stable 0% | `iwallet-stable` | `curl -k -H 'X-Iwallet-Target: stable' https://127.0.0.1:8081/__health` | `canary-90` (stable 10%), `canary-80` ... `canary-0` |
| anything in between | nobody: the run fails | | finish the release or roll back (`canary-0`) first |

- The namespaces keep their names. `iwallet-stable` can therefore hold the newest build while
  the canary serves everyone; the response header `X-Iwallet-Environment` names the namespace.
- The side that has been serving users keeps running untouched, so rolling back is one command
  (`canary-100` or `canary-0`).
- The script never changes traffic. Stable and the split change only when you run `canary-N`.
- `FORCE_TARGET=canary|stable` skips the check (manual use only); `DRY_RUN=1` prints the target.
- If the split cannot be read (cluster unreachable) the run stops instead of guessing.

## Why polling and not a webhook

GitHub cannot call a laptop (127.0.0.1 is not reachable from the internet), so Jenkins asks
GitHub every ~2 minutes whether the branch has a new commit (`pollSCM` in the Jenkinsfile).
Nothing is opened to the internet.

## One-time setup (any Linux machine with Docker and a working kubectl)

Needs: Docker usable without sudo, `kubectl` that reaches the cluster, `curl`. JDK and Maven are
not needed on the host; they are inside the Jenkins image.

1. `ci/setup.sh` checks those, creates the local registry container, and builds and starts Jenkins.
   Names and ports (registry 5000, Jenkins 9090) are in `ci/config.env`; change them there.
   It is safe to run again. `ci/setup.sh --registry-only` skips Jenkins.
2. Open `http://127.0.0.1:9090`, unlock with the password the script prints, choose
   "Select plugins to install" -> None (the needed plugins are already in the image),
   create your admin user.
3. Credentials (you create them; never paste them in a chat): Manage Jenkins -> Credentials ->
   System -> Global -> Add -> "Username with password": your Git user and a new personal access
   token with read access to the repository. ID: `git-read`.
4. Job: New Item -> Pipeline -> Pipeline script from SCM -> Git -> your repository URL,
   credential `git-read`, branch `*/main` (the branch to watch), Script Path `Jenkinsfile`. Save.
5. First run: "Build with Parameters" -> tick `BUILD_ALL` once. Jenkins needs one run to read
   the Jenkinsfile and to learn the polling schedule; after that only changed services build.

Not portable as is: macOS and Windows (the Jenkins container uses host networking and the Linux
Docker socket path). The repository host is not fixed to GitHub: any Git URL Jenkins can reach works.

## What the container is given (and what that means)

| Mounted from the host | Why | Consequence |
|---|---|---|
| `/var/run/docker.sock` | build and push images | Anyone who controls Jenkins controls Docker, which is root-equivalent on this laptop. |
| the `k3s` binary as `kubectl`, `~/.kube/config` | deploy to the canary | Jenkins has cluster-admin rights on your K3s. |
| the Demo folder (same path inside) | overlays and the git-ignored secrets | The pipeline edits `overlays/canary` here, not in the Git checkout. |
| `~/.m2` | Maven cache | Faster builds. |

Jenkins listens on 127.0.0.1 only and has an admin login. Keep it that way; do not publish port 9090.

## Good to know

- Tag = pom version + short commit, e.g. `hydrogen-v1.6.0-a966d68`: unique per commit, so K3s
  always pulls the new image (no `:latest` trap).
- The overlay edited by the pipeline is not committed back to Git.
- Tests are skipped, like the project's own `build.sh`. Add `mvn test` to the script for a gate.
- The script does its own Maven and Docker build and deliberately does **not** call the services' `build.sh`, which
  stops and removes any Docker container named like the service, deletes all dangling images and runs
  `mvn versions:set` on the poms. The version is read from the root pom's first `<version>` line.
- If the cluster is stopped, the script pushes the image and updates the overlay, then stops;
  `iwallet-k3s/scripts/start.sh` deploys it on the next start.
- `changeset` conditions only see commits Jenkins has fetched; the very first run builds nothing
  unless `BUILD_ALL` is ticked.
- The registry has no password and listens on 127.0.0.1 only.
- To clear old images from the registry: `docker rm -f iwallet-registry; docker volume rm iwallet-registry`,
  recreate it and push the tags you still need.
