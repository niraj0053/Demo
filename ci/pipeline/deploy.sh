#!/usr/bin/env bash
# One job: apply the target's overlay so Kubernetes rolls the service to the new tag.
#   ci/pipeline/deploy.sh <service>          needs TARGET
# Re-checks that the target still has no traffic, because time has passed since it was chosen.
# If the cluster is stopped it does nothing (start.sh deploys the overlay later) and exits 0.
set -euo pipefail
. "$(dirname "$0")/lib.sh"
use_service "${1:-}"
need TARGET pick-target.sh
NS="iwallet-$TARGET"

if ! cluster_running; then
  say "cluster is stopped (database not running): nothing deployed; iwallet-k3s/scripts/start.sh deploys the overlay"
  exit 0
fi
"$CI_DIR/pick-target.sh" --check "$TARGET"
say "deploy $SERVICE to $NS"
kubectl apply -k "$DEPLOY_DIR/iwallet-k3s/applications/overlays/$TARGET" --server-side --force-conflicts >/dev/null
kubectl -n "$NS" rollout status "deploy/$DEPLOY" --timeout=180s >&2
