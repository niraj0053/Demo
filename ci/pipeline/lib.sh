# shellcheck shell=bash
# Shared settings and small helpers for the ci/pipeline/ scripts. Sourced by them, never run on its own.
# It holds no step of the pipeline: only what every step needs (settings, the service table, state file).
CI_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"      # the ci/ folder (this file lives in ci/pipeline/)
[ -f "$CI_DIR/config.env" ] && . "$CI_DIR/config.env"
SRC_DIR="${SRC_DIR:-$(cd "$CI_DIR/.." && pwd)}"          # code to build
DEPLOY_DIR="${DEPLOY_DIR:-$SRC_DIR}"                     # folder whose overlays are edited and applied
REGISTRY="${REGISTRY:-localhost:${REGISTRY_PORT:-5000}}"
STATE_DIR="${CI_STATE_DIR:-$SRC_DIR/.ci-state}"          # one small file per service: TARGET, TAG, REF
STABLE_NS=iwallet-stable
CANARY_NS=iwallet-canary

say() { printf '\n== %s\n' "$*" >&2; }                   # progress goes to stderr; stdout is for values
die() { echo "$*" >&2; exit 1; }

# use_service <name>: sets SERVICE, MODULE (folder), IMAGE, CONFIG (ConfigMap), DEPLOY (Deployment)
use_service() {
  case "${1:-}" in
    customermgmt) MODULE=customerMgmt;    IMAGE=ewallet/customermgmt;     CONFIG=customermgmt-config; DEPLOY=customermgmt-service ;;
    programmngr)  MODULE=programMngrMgmt; IMAGE=ewallet/programmngr-mgmt; CONFIG=programmngr-config;  DEPLOY=programmngr-service ;;
    *) echo "usage: $(basename "$0") customermgmt|programmngr" >&2; exit 2 ;;
  esac
  SERVICE="$1"
}

# State passed from one step to the next (TARGET, TAG, REF), kept in $STATE_DIR/<service>.env.
state_file() { echo "$STATE_DIR/$SERVICE.env"; }
state_set()  { local f; f="$(state_file)"; mkdir -p "$STATE_DIR"; touch "$f"
               { grep -v "^$1=" "$f" || true; printf '%s=%q\n' "$1" "$2"; } > "$f.tmp"; mv "$f.tmp" "$f"; }
state_get()  { local f; f="$(state_file)"; [ -f "$f" ] || return 0; ( . "$f"; printf '%s' "${!1:-}" ); }
# need <VAR> [earlier step]: take VAR from the environment, else from the state file, else stop.
need()       { local v="${!1:-}"; [ -n "$v" ] || v="$(state_get "$1")"
               [ -n "$v" ] || die "$1 is not known for $SERVICE: run ${2:-the earlier step} first (or set $1)"
               printf -v "$1" '%s' "$v"; }

weight_of()  { kubectl -n "$STABLE_NS" get traefikservice api-gateway-weighted \
                 -o jsonpath="{.spec.weighted.services[?(@.namespace=='$1')].weight}"; }
cluster_running() { [ "$(kubectl -n iwallet-infra get statefulset db -o jsonpath='{.status.readyReplicas}' 2>/dev/null || true)" = 1 ]; }
registry_up()     { curl -fs --max-time 3 "http://$REGISTRY/v2/" >/dev/null; }
