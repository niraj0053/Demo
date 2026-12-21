#!/usr/bin/env bash
# One job: print how to test, ramp and roll back the build that was just deployed. Changes nothing.
#   ci/pipeline/next-steps.sh <service>      needs TARGET
set -euo pipefail
. "$(dirname "$0")/lib.sh"
use_service "${1:-}"
need TARGET pick-target.sh
if [ "$TARGET" = stable ]; then
  echo "   Test it:   curl -k -H 'X-Iwallet-Target: stable' https://127.0.0.1:8081/__health"
  echo "   Ramp it:   kubectl apply -k iwallet-k3s/routing/primary/canary-90   (stable 10%), then -80, -70 ... -0"
  echo "   Roll back: kubectl apply -k iwallet-k3s/routing/primary/canary-100"
else
  echo "   Test it:   curl -k https://127.0.0.1:8081/__health"
  echo "   Ramp it:   kubectl apply -k iwallet-k3s/routing/primary/canary-10   (then 20, 30 ... 100)"
  echo "   Roll back: kubectl apply -k iwallet-k3s/routing/primary/canary-0"
fi
