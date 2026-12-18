#!/usr/bin/env bash
# Local Docker image registry on this machine. One job only: run the registry.
#
#   ./registry.sh up       create it (or start it again); safe to repeat
#   ./registry.sh status   is it answering, and what images does it hold
#   ./registry.sh down     stop and remove the container (images are kept in the volume)
#   ./registry.sh purge    down + delete the volume, i.e. delete every stored image
#
# Needs only Docker (usable without sudo) and curl. Works on its own: copy this file and README.md.
# Settings (environment): REGISTRY_NAME (default iwallet-registry), REGISTRY_PORT (default 5000).
# The registry listens on 127.0.0.1 only, without a password. Do not publish the port.
set -euo pipefail
NAME="${REGISTRY_NAME:-iwallet-registry}"
PORT="${REGISTRY_PORT:-5000}"
URL="http://127.0.0.1:${PORT}/v2/"

answering() { curl -fs --max-time 3 "$URL" >/dev/null; }
need() { command -v "$1" >/dev/null || { echo "$1 not found" >&2; exit 1; }; }
need docker; need curl
docker info >/dev/null 2>&1 || { echo "docker is not usable by this user (daemon stopped? not in the docker group?)" >&2; exit 1; }

case "${1:-}" in
  up)
    if answering; then echo "registry already answering on 127.0.0.1:${PORT}"; exit 0; fi
    if docker ps -a --format '{{.Names}}' | grep -qx "$NAME"; then
      docker start "$NAME" >/dev/null
    else
      if ss -ltn 2>/dev/null | awk '{print $4}' | grep -q ":${PORT}\$"; then
        echo "port ${PORT} is used by another program; set REGISTRY_PORT" >&2; exit 1
      fi
      docker run -d --name "$NAME" --restart unless-stopped \
        -p "127.0.0.1:${PORT}:5000" -v "${NAME}":/var/lib/registry registry:2 >/dev/null
    fi
    for _ in 1 2 3 4 5 6 7 8 9 10; do answering && break; sleep 1; done
    answering || { echo "registry did not start; see: docker logs $NAME" >&2; exit 1; }
    echo "registry is up: 127.0.0.1:${PORT}  (push images as localhost:${PORT}/<name>:<tag>)"
    ;;
  status)
    answering || { echo "registry is NOT answering on 127.0.0.1:${PORT}"; exit 1; }
    echo "registry is answering on 127.0.0.1:${PORT}"
    for repo in $(curl -s --max-time 5 "http://127.0.0.1:${PORT}/v2/_catalog" | tr -d '[]{}"' | sed 's/repositories://' | tr ',' ' '); do
      echo "  $repo: $(curl -s --max-time 5 "http://127.0.0.1:${PORT}/v2/${repo}/tags/list" | sed 's/.*"tags":\[//; s/\].*//; s/"//g')"
    done
    ;;
  down)  docker rm -f "$NAME" >/dev/null 2>&1 || true; echo "container $NAME removed (volume $NAME kept)" ;;
  purge) docker rm -f "$NAME" >/dev/null 2>&1 || true; docker volume rm "$NAME" >/dev/null 2>&1 || true; echo "container and volume $NAME removed" ;;
  *) sed -n '2,11p' "$0"; exit 2 ;;
esac
