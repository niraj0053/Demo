#!/usr/bin/env bash
# One command to prepare the CI on any Linux machine with Docker and a working kubectl:
#   ci/setup.sh            check prerequisites, create the local registry, start Jenkins
#   ci/setup.sh --registry-only
# Safe to run again. It never stores or asks for a password or token.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
. "$ROOT/ci/config.env"
ok()  { printf '  ok   %s\n' "$*"; }
die() { printf '  FAIL %s\n' "$*" >&2; exit 1; }

echo "== prerequisites"
[ "$(uname -s)" = Linux ] || die "Linux only (Jenkins container uses host networking and the Docker socket)"
command -v docker  >/dev/null || die "docker not found"
docker info >/dev/null 2>&1   || die "docker is not usable by this user (is the daemon running? are you in the docker group?)"
ok "docker $(docker version --format '{{.Server.Version}}')"
command -v kubectl >/dev/null || die "kubectl not found"
kubectl get nodes >/dev/null 2>&1 || die "kubectl cannot reach a cluster (is K3s running? is KUBECONFIG right?)"
ok "kubectl reaches the cluster"
command -v curl >/dev/null || die "curl not found"

echo "== local registry ($REGISTRY_NAME on 127.0.0.1:$REGISTRY_PORT)"
REGISTRY_NAME="$REGISTRY_NAME" REGISTRY_PORT="$REGISTRY_PORT" "$ROOT/ci/registry/registry.sh" up

# The canary overlay names the registry address; keep it in step with REGISTRY_PORT.
OVERLAY="$ROOT/iwallet-k3s/applications/overlays/canary/kustomization.yaml"
if [ -f "$OVERLAY" ] && ! grep -q "newName: localhost:${REGISTRY_PORT}/" "$OVERLAY"; then
  sed -i -E "s#(newName: )localhost:[0-9]+/#\1localhost:${REGISTRY_PORT}/#" "$OVERLAY"
  ok "canary overlay now points at localhost:${REGISTRY_PORT}"
fi
[ "${1:-}" = "--registry-only" ] && exit 0

echo "== Jenkins ($JENKINS_NAME on 127.0.0.1:$JENKINS_PORT)"
if docker ps --format '{{.Names}}' | grep -qx "$JENKINS_NAME"; then
  ok "already running (to rebuild it: ci/jenkins/run.sh)"
else
  ss -ltn 2>/dev/null | awk '{print $4}' | grep -q ":${JENKINS_PORT}\$" && die "port $JENKINS_PORT is used by another program (change JENKINS_PORT in ci/config.env)"
  "$ROOT/ci/jenkins/run.sh"
fi
