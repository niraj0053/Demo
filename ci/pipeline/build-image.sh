#!/usr/bin/env bash
# One job: build the service's jar and Docker image, tagged <pom version>-<commit>. Pushes and deploys nothing.
#   ci/pipeline/build-image.sh <service>     prints the image reference; records TAG and REF for that service
# Tests are skipped, as in the project's own build.sh (which is NOT called: it removes containers and images).
set -euo pipefail
. "$(dirname "$0")/lib.sh"
use_service "${1:-}"

cd "$SRC_DIR"
# Release version = the root pom's own <version> (its first one; the root pom has no parent).
# Not "mvn help:evaluate": that loads every <module> of the root pom, and the Demo copy has only three.
POM_VERSION=$(grep -m1 -oP '(?<=<version>)[^<]+' pom.xml)
SHA=$(git rev-parse --short=7 HEAD)
TAG="${POM_VERSION}-${SHA}"                              # e.g. hydrogen-v1.7.0-3f9c2a1, unique per commit
REF="$REGISTRY/$IMAGE:$TAG"

say "Maven build of $MODULE"
mvn -B -q -f common/pom.xml install -DskipTests          # the services depend on com.integra.common:common
mvn -B -q -f "$MODULE/pom.xml" clean package -DskipTests

say "docker build $REF"
docker build -q -t "$REF" "$MODULE" >&2

state_set TAG "$TAG"; state_set REF "$REF"
echo "$REF"
