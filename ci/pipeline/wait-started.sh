#!/usr/bin/env bash
# One job: wait until the Spring service in the target namespace has really started.
#   ci/pipeline/wait-started.sh <service>    needs TARGET and TAG
# A pod is Ready on a TCP probe long before Spring is up, so this reads the log for "Started ... in".
set -euo pipefail
. "$(dirname "$0")/lib.sh"
use_service "${1:-}"
need TARGET pick-target.sh; need TAG build-image.sh
NS="iwallet-$TARGET"

cluster_running || { say "cluster is stopped: nothing to wait for"; exit 0; }
say "waiting for $DEPLOY in $NS to log 'Started'"
for _ in $(seq 1 60); do
  pod=$(kubectl -n "$NS" get pods -l "app.kubernetes.io/name=$DEPLOY" --sort-by=.metadata.creationTimestamp -o name | tail -1)
  if kubectl -n "$NS" logs "$pod" 2>/dev/null | grep -q 'Started .* in '; then
    echo "   $DEPLOY started with $TAG in $NS" >&2; exit 0
  fi
  sleep 5
done
die "$DEPLOY did not log 'Started' within 5 minutes; check: kubectl -n $NS logs deploy/$DEPLOY"
