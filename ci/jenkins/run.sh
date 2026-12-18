#!/usr/bin/env bash
# Build and start Jenkins in Docker, reachable only from this machine: http://127.0.0.1:<JENKINS_PORT>
# Normally started by ci/setup.sh. Stop: docker stop <JENKINS_NAME>. Remove: docker rm -f <JENKINS_NAME>
# (its data stays in the volume <JENKINS_NAME>-home). Linux only: it relies on host networking.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
. "$ROOT/ci/config.env"

# kubectl: the real binary, or on K3s the k3s binary (which acts as kubectl when called by that name)
KUBECTL_BIN="$(readlink -f "$(command -v kubectl)")" || { echo "kubectl not found"; exit 1; }
# kubeconfig: $KUBECONFIG, then ~/.kube/config
KUBECONFIG_FILE="${KUBECONFIG:-$HOME/.kube/config}"
[ -r "$KUBECONFIG_FILE" ] || { echo "cannot read kubeconfig $KUBECONFIG_FILE (set KUBECONFIG; on K3s: copy /etc/rancher/k3s/k3s.yaml to ~/.kube/config with your own ownership)"; exit 1; }
DOCKER_SOCK=/var/run/docker.sock
[ -S "$DOCKER_SOCK" ] || { echo "$DOCKER_SOCK not found"; exit 1; }
mkdir -p "$HOME/.m2"
curl -fs --max-time 3 "http://127.0.0.1:${REGISTRY_PORT}/v2/" >/dev/null || { echo "registry is not up on 127.0.0.1:${REGISTRY_PORT} (run ci/setup.sh)"; exit 1; }

docker build -t "$JENKINS_NAME" "$ROOT/ci/jenkins"
docker rm -f "$JENKINS_NAME" >/dev/null 2>&1 || true
docker run -d --name "$JENKINS_NAME" --restart unless-stopped \
  --network host \
  --group-add "$(stat -c %g "$DOCKER_SOCK")" \
  -e JENKINS_OPTS="--httpPort=${JENKINS_PORT} --httpListenAddress=127.0.0.1" \
  -e JAVA_OPTS="-Djenkins.model.Jenkins.slaveAgentPort=-1" \
  -e DEPLOY_DIR="$ROOT" \
  -e REGISTRY="localhost:${REGISTRY_PORT}" \
  -v "${JENKINS_NAME}-home":/var/jenkins_home \
  -v "$DOCKER_SOCK":/var/run/docker.sock \
  -v "$KUBECTL_BIN":/usr/local/bin/kubectl:ro \
  -v "$KUBECONFIG_FILE":/var/jenkins_home/.kube/config:ro \
  -v "$HOME/.m2":/var/jenkins_home/.m2 \
  -v "$ROOT":"$ROOT" \
  "$JENKINS_NAME"
echo "Jenkins is starting on http://127.0.0.1:${JENKINS_PORT} (first start takes about a minute)."
echo "Unlock password:  docker exec ${JENKINS_NAME} cat /var/jenkins_home/secrets/initialAdminPassword"
