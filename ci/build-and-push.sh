#!/usr/bin/env bash
# Build one service, push the image to the local registry, and point the CANARY at it.
#
#   ci/build-and-push.sh customermgmt|programmngr
#
# Steps: Maven build -> docker build -> docker push localhost:5000 -> write the new tag into
# the canary overlay -> kubectl apply (only if the cluster is running). Traffic is NOT changed:
# the canary keeps whatever share routing/primary/ gives it (0% on a first start).
#
# Environment (all optional):
#   SRC_DIR     code to build (default: the git checkout this script is in)
#   DEPLOY_DIR  folder whose overlay is edited and applied (default: SRC_DIR). A CI runner builds
#               in a fresh checkout, which lacks the git-ignored secrets, so point this at your
#               permanent Demo folder.
#   REGISTRY    default localhost:<REGISTRY_PORT from ci/config.env>
set -euo pipefail

SERVICE="${1:-}"
case "$SERVICE" in
  customermgmt) MODULE=customerMgmt;     IMAGE=ewallet/customermgmt;     CONFIG=customermgmt-config ;;
  programmngr)  MODULE=programMngrMgmt;  IMAGE=ewallet/programmngr-mgmt; CONFIG=programmngr-config ;;
  *) echo "usage: $0 customermgmt|programmngr" >&2; exit 2 ;;
esac

SRC_DIR="${SRC_DIR:-$(cd "$(dirname "$0")/.." && pwd)}"
[ -f "$(dirname "$0")/config.env" ] && . "$(dirname "$0")/config.env"
DEPLOY_DIR="${DEPLOY_DIR:-$SRC_DIR}"
REGISTRY="${REGISTRY:-localhost:${REGISTRY_PORT:-5000}}"
OVERLAY="$DEPLOY_DIR/iwallet-k3s/applications/overlays/canary/kustomization.yaml"
CANARY_NS=iwallet-canary

say() { printf '\n== %s\n' "$*"; }
[ -f "$OVERLAY" ] || { echo "overlay not found: $OVERLAY" >&2; exit 1; }
curl -fs --max-time 3 "http://$REGISTRY/v2/" >/dev/null \
  || { echo "registry $REGISTRY is not answering (docker start ${REGISTRY_NAME:-iwallet-registry})" >&2; exit 1; }

cd "$SRC_DIR"
# Release version = the root pom's own <version> (its first one; the root pom has no parent).
# Not "mvn help:evaluate": that loads every <module> of the root pom, and the Demo copy has only three.
POM_VERSION=$(grep -m1 -oP '(?<=<version>)[^<]+' pom.xml)
SHA=$(git rev-parse --short=7 HEAD)
TAG="${POM_VERSION}-${SHA}"                       # e.g. hydrogen-v1.7.0-3f9c2a1, unique per commit
REF="$REGISTRY/$IMAGE:$TAG"

say "1/5 Maven build of $MODULE (tests skipped, as in the project's build.sh)"
mvn -B -q -f common/pom.xml install -DskipTests          # the services depend on com.integra.common:common
mvn -B -q -f "$MODULE/pom.xml" clean package -DskipTests

say "2/5 docker build $REF"
docker build -q -t "$REF" "$MODULE"

say "3/5 docker push"
docker push -q "$REF"

say "4/5 canary overlay -> $TAG"
sed -i \
  -e "/- name: ${IMAGE//\//\\/}\$/,/newTag:/ s|newTag: .*|newTag: $TAG|" \
  -e "/name: $CONFIG}/,/iWALLET_VERSION/ s|value: [^}]*}|value: $TAG}|" \
  -e "s|X-Iwallet-Release, value: [^}]*}|X-Iwallet-Release, value: $TAG}|" \
  "$OVERLAY"
grep -c "$TAG" "$OVERLAY" | sed 's/^/   lines now carrying the new tag: /'

say "5/5 deploy to the canary"
ready=$(kubectl -n iwallet-infra get statefulset db -o jsonpath='{.status.readyReplicas}' 2>/dev/null || true)
if [ "${ready:-0}" != "1" ]; then
  echo "   cluster is stopped (database not running): overlay and registry are updated;"
  echo "   iwallet-k3s/scripts/start.sh will deploy $TAG."
  exit 0
fi
kubectl apply -k "$DEPLOY_DIR/iwallet-k3s/applications/overlays/canary" --server-side --force-conflicts >/dev/null
DEPLOY=$([ "$SERVICE" = customermgmt ] && echo customermgmt-service || echo programmngr-service)
kubectl -n "$CANARY_NS" rollout status "deploy/$DEPLOY" --timeout=180s
for _ in $(seq 1 60); do        # pods turn Ready on a TCP probe long before Spring is up
  pod=$(kubectl -n "$CANARY_NS" get pods -l "app.kubernetes.io/name=$DEPLOY" --sort-by=.metadata.creationTimestamp -o name | tail -1)
  kubectl -n "$CANARY_NS" logs "$pod" 2>/dev/null | grep -q 'Started .* in ' && { echo "   $DEPLOY started with $TAG"; exit 0; }
  sleep 5
done
echo "   $DEPLOY did not log 'Started' within 5 minutes; check: kubectl -n $CANARY_NS logs deploy/$DEPLOY" >&2
exit 1
