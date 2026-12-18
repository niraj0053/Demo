# CI pipeline with Jenkins: commit -> image in the local registry -> canary

```
git push (branch main)
   -> Jenkins (container iwallet-jenkins, http://127.0.0.1:9090) notices it within 2 minutes (poll)
   -> Jenkinsfile runs ci/build-and-push.sh <service> for every service whose files changed
        1. mvn package                       (jar)
        2. docker build                      localhost:5000/ewallet/<image>:<pom-version>-<commit>
        3. docker push                       into the local registry (container iwallet-registry)
        4. write the new tag                 into iwallet-k3s/applications/overlays/canary
        5. kubectl apply -k ... canary       K3s pulls from localhost:5000 (no import, no sudo)
   -> the canary runs the new version with the traffic share it already had (0% on a first start)
   -> you raise it:  kubectl apply -k iwallet-k3s/routing/primary/canary-10   (then 20, 30 ...)
```

Only the canary is touched. Stable and the traffic split change only when you run the
`canary-N` commands. "Make it stable" stays the manual step from docs/runbook.md.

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
- If the cluster is stopped, the script pushes the image and updates the overlay, then stops;
  `iwallet-k3s/scripts/start.sh` deploys it on the next start.
- `changeset` conditions only see commits Jenkins has fetched; the very first run builds nothing
  unless `BUILD_ALL` is ticked.
- The registry has no password and listens on 127.0.0.1 only.
- To clear old images from the registry: `docker rm -f iwallet-registry; docker volume rm iwallet-registry`,
  recreate it and push the tags you still need.
