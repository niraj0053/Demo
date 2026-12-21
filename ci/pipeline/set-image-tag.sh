#!/usr/bin/env bash
# One job: write the new tag into the overlay of the target side. Changes nothing in the cluster.
#   ci/pipeline/set-image-tag.sh <service>   needs TARGET and TAG
# Edits three things in overlays/<target>/kustomization.yaml: the image newTag, the service's iWALLET_VERSION
# patch and the X-Iwallet-Release header. Fails if fewer than 3 lines carry the tag afterwards.
set -euo pipefail
. "$(dirname "$0")/lib.sh"
use_service "${1:-}"
need TARGET pick-target.sh; need TAG build-image.sh
OVERLAY="$DEPLOY_DIR/iwallet-k3s/applications/overlays/$TARGET/kustomization.yaml"
[ -f "$OVERLAY" ] || die "overlay not found: $OVERLAY"

say "$TARGET overlay -> $TAG"
sed -i \
  -e "/- name: ${IMAGE//\//\\/}\$/,/newTag:/ s|newTag: .*|newTag: $TAG|" \
  -e "/name: $CONFIG}/,/iWALLET_VERSION/ s|value: [^}]*}|value: $TAG}|" \
  -e "s|X-Iwallet-Release, value: [^}]*}|X-Iwallet-Release, value: $TAG}|" \
  "$OVERLAY"
n=$(grep -c "$TAG" "$OVERLAY" || true)
echo "   lines now carrying the new tag: $n" >&2
[ "$n" -ge 3 ] || die "expected the tag on at least 3 lines of $OVERLAY, found $n: the overlay layout changed, nothing was deployed"
