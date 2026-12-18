#!/usr/bin/env bash
# iWallet on K3s: ONE-CLICK STOP.
#
#   bash iwallet-k3s/scripts/stop.sh          stop the demo apps, Kafka and the database
#   bash iwallet-k3s/scripts/stop.sh --all    also stop K3s itself and all its containers (asks for sudo)
#
# The default mode keeps K3s running and keeps everything stored: the namespaces, the routes, the
# traffic split, the secrets and the database VOLUME. Nothing is deleted. Start again with start.sh.
#
# It only stops port-forwards that start.sh started (recorded in scripts/.run/). A port-forward you
# started yourself is left running and reported.
set -uo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
RUN_DIR="$SCRIPT_DIR/.run"

INFRA_NS=iwallet-infra
STABLE_NS=iwallet-stable
CANARY_NS=iwallet-canary

ALL=0
case "${1:-}" in
  "") ;;
  --all) ALL=1 ;;
  -h|--help) sed -n '2,12p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; exit 0 ;;
  *) echo "unknown option: $1 (use --all or --help)" >&2; exit 2 ;;
esac

if [ -t 1 ]; then G=$'\e[32m'; Y=$'\e[33m'; D=$'\e[2m'; O=$'\e[0m'; else G=; Y=; D=; O=; fi
step() { printf '\n%s== %s%s\n' "$D" "$*" "$O"; }
ok()   { printf '%s  ok%s    %s\n' "$G" "$O" "$*"; }
warn() { printf '%s  warn%s  %s\n' "$Y" "$O" "$*"; }
info() { printf '        %s\n' "$*"; }

command -v kubectl >/dev/null || { echo "kubectl not found" >&2; exit 1; }
api_up() { kubectl get --raw /readyz >/dev/null 2>&1; }

# ---------------------------------------------------------------- 1. workloads
step "1/3  stopping the workloads (apps first, then Kafka, then the database)"
if ! api_up; then
  ok "K3s is not running, so there is nothing to scale down"
else
  for ns in "$CANARY_NS" "$STABLE_NS"; do
    if kubectl get ns "$ns" >/dev/null 2>&1; then
      kubectl -n "$ns" scale deploy --all --replicas=0 >/dev/null && ok "$ns: apps scaled to 0"
    fi
  done
  if kubectl -n "$INFRA_NS" get statefulset broker >/dev/null 2>&1; then
    kubectl -n "$INFRA_NS" scale statefulset broker --replicas=0 >/dev/null && ok "Kafka scaled to 0"
  fi
  if kubectl -n "$INFRA_NS" get statefulset db >/dev/null 2>&1; then
    kubectl -n "$INFRA_NS" scale statefulset db --replicas=0 >/dev/null && ok "database scaled to 0 (the data volume is kept)"
  fi
  end=$((SECONDS+180))
  while [ "$SECONDS" -lt "$end" ]; do
    left=$(kubectl get pods -A --no-headers 2>/dev/null | grep -cE '^(iwallet-stable|iwallet-canary|iwallet-infra) ' || true)
    [ "${left:-0}" -eq 0 ] && break
    sleep 3
  done
  left=$(kubectl get pods -A --no-headers 2>/dev/null | grep -cE '^(iwallet-stable|iwallet-canary|iwallet-infra) ' || true)
  if [ "${left:-0}" -eq 0 ]; then ok "no iWallet pods are running"; else warn "$left pod(s) still terminating"; fi
fi

# ---------------------------------------------------------------- 2. port-forwards
step "2/3  localhost port-forwards"
for lport in 8080 8081; do
  pidf="$RUN_DIR/pf-$lport.pid"
  if [ -f "$pidf" ]; then
    pid=$(cat "$pidf")
    if kill -0 "$pid" 2>/dev/null && tr '\0' ' ' </proc/"$pid"/cmdline 2>/dev/null | grep -q 'port-forward'; then
      kill "$pid" 2>/dev/null && ok "stopped the port-forward on $lport (started by start.sh)"
    else
      ok "port-forward on $lport was already gone"
    fi
    rm -f "$pidf"
  fi
  if ss -ltn "sport = :$lport" 2>/dev/null | grep -q LISTEN; then
    info "port $lport is still open: a port-forward that was started elsewhere. Stop it with Ctrl-C in its terminal."
  fi
done

# ---------------------------------------------------------------- 3. K3s
step "3/3  K3s"
if [ "$ALL" -eq 1 ]; then
  info "stopping K3s and all its containers (sudo may ask for your password)"
  sudo systemctl stop k3s
  if [ -x /usr/local/bin/k3s-killall.sh ]; then sudo /usr/local/bin/k3s-killall.sh >/dev/null 2>&1; fi
  ok "K3s stopped. It starts again by itself at boot, or with: bash iwallet-k3s/scripts/start.sh"
else
  ok "K3s is still running (use --all to stop it too)"
fi

printf '\n%sStopped.%s Your data is kept. Start again with: bash iwallet-k3s/scripts/start.sh\n' "$G" "$O"
