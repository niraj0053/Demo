#!/usr/bin/env bash
# One job: push the image built by build-image.sh to the local registry.
#   ci/pipeline/push-image.sh <service>      needs REF (from the state file, or set it)
set -euo pipefail
. "$(dirname "$0")/lib.sh"
use_service "${1:-}"
need REF build-image.sh
registry_up || die "registry $REGISTRY is not answering (ci/registry/registry.sh up)"
say "docker push $REF"
docker push -q "$REF" >&2
