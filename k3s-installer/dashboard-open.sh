#!/usr/bin/env bash
# Open the legacy Kubernetes Dashboard locally: check it is running, print a short-lived
# read-only login token, and keep a loopback-only port-forward up (auto-reconnects).
# Usage: bash dashboard-open.sh          (Ctrl-C to stop)
#        LOCAL_PORT=9443 bash dashboard-open.sh
set -Eeuo pipefail
BASE_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
source "$BASE_DIR/config.env"          # DASHBOARD_NAMESPACE, DASHBOARD_TOKEN_DURATION
LOCAL_PORT="${LOCAL_PORT:-8443}"
URL="https://localhost:${LOCAL_PORT}"

die() { printf '[ERROR] %s\n' "$*" >&2; exit 1; }
log() { printf '[INFO] %s\n' "$*"; }

command -v kubectl >/dev/null || die 'kubectl not found.'
kubectl get ns "$DASHBOARD_NAMESPACE" >/dev/null 2>&1 \
    || die "Namespace $DASHBOARD_NAMESPACE not found. Install the dashboard first (see README.md)."

log 'Checking dashboard deployment'
kubectl -n "$DASHBOARD_NAMESPACE" rollout status deployment/kubernetes-dashboard --timeout=120s

if ss -ltnH 2>/dev/null | awk '{print $4}' | grep -qE "[:.]${LOCAL_PORT}\$"; then
    die "Local port ${LOCAL_PORT} is already in use. Free it or run: LOCAL_PORT=9443 bash $0"
fi

TOKEN="$(kubectl -n "$DASHBOARD_NAMESPACE" create token dashboard-viewer --duration="$DASHBOARD_TOKEN_DURATION")"

cat <<EOF

  Dashboard : ${URL}   (self-signed certificate: accept the browser warning)
  Login     : choose "Token" and paste the token below (read-only, valid ${DASHBOARD_TOKEN_DURATION})

${TOKEN}

  Stop with Ctrl-C.
EOF
unset TOKEN

command -v xdg-open >/dev/null 2>&1 && (sleep 3; xdg-open "$URL" >/dev/null 2>&1 || true) &

PF_PID=""
trap '[[ -z "$PF_PID" ]] || kill "$PF_PID" 2>/dev/null; log "Stopped."; exit 0' INT TERM

# Loopback only. Reconnects if the dashboard pod is replaced.
while true; do
    kubectl -n "$DASHBOARD_NAMESPACE" port-forward --address 127.0.0.1 \
        svc/kubernetes-dashboard "${LOCAL_PORT}:443" &
    PF_PID=$!
    wait "$PF_PID" || true
    log 'Port-forward ended; reconnecting in 2s (Ctrl-C to quit)'
    sleep 2
done
