#!/usr/bin/env bash
# Run every step for one service, in order. It decides nothing itself: each step is its own script.
#
#   ci/pipeline/build-and-push.sh customermgmt|programmngr
#
#   pick-target -> build-image -> push-image -> set-image-tag -> deploy -> wait-started -> next-steps
#
# The Jenkinsfile runs the same steps as separate stages. Use this one for a manual run.
# Environment (all optional): SRC_DIR, DEPLOY_DIR, REGISTRY, FORCE_TARGET, CI_STATE_DIR (see the scripts),
#   DRY_RUN=1  only decide and print the target; build and change nothing.
set -euo pipefail
D="$(cd "$(dirname "$0")" && pwd)"
. "$D/lib.sh"
use_service "${1:-}"

rm -f "$(state_file)"                                   # no leftovers from an earlier run
registry_up || [ "${DRY_RUN:-0}" = 1 ] || die "registry $REGISTRY is not answering (ci/registry/registry.sh up)"
"$D/pick-target.sh" "$SERVICE" >/dev/null
[ "${DRY_RUN:-0}" = 1 ] && { echo "   DRY_RUN: nothing built or changed" >&2; exit 0; }
for step in build-image push-image set-image-tag deploy wait-started; do
  "$D/$step.sh" "$SERVICE" >/dev/null
done
"$D/next-steps.sh" "$SERVICE"
