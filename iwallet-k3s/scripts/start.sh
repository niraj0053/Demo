#!/usr/bin/env bash
# iWallet on K3s: ONE-CLICK START / DEPLOY.
#
#   bash iwallet-k3s/scripts/start.sh
#
# Brings the whole demo up in the right order and is safe to run again at any time:
#   K3s -> images -> Traefik settings -> database -> Kafka -> network policies ->
#   stable + canary apps -> routing -> localhost port-forwards 8080 / 8081 -> health check.
#
# What it never does:
#   * it never stores or asks for a password; `sudo` asks you itself, and only when needed
#     (starting/restarting K3s, importing missing images);
#   * it never resets the canary split: if a split already exists (e.g. canary-25) it is kept;
#   * it never stops a port-forward it did not start itself.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"        # the Demo folder
RUN_DIR="$SCRIPT_DIR/.run"                      # pid + log files of the port-forwards started here
mkdir -p "$RUN_DIR"
cd "$ROOT"

INFRA_NS=iwallet-infra
STABLE_NS=iwallet-stable
CANARY_NS=iwallet-canary
ALL_DEPLOYS=(customermgmt-service programmngr-service api-gateway)
SPRING_DEPLOYS=(customermgmt-service programmngr-service)
# Images that K3s cannot download itself (they exist only in your local Docker), plus Kafka.
# Read from the overlays, so a new release tag written there is picked up without editing this script.
mapfile -t IMAGES < <(
  { kubectl kustomize iwallet-k3s/applications/overlays/stable
    kubectl kustomize iwallet-k3s/applications/overlays/canary
    kubectl kustomize infrastructure/mq/k3s; } \
  | awk '/^ *image: /{print $2}' | grep -E '^(ewallet/|apache/kafka)' | sort -u
)
[ "${#IMAGES[@]}" -gt 0 ] || { echo "could not read the image list from the overlays" >&2; exit 1; }

if [ -t 1 ]; then G=$'\e[32m'; Y=$'\e[33m'; R=$'\e[31m'; D=$'\e[2m'; O=$'\e[0m'; else G=; Y=; R=; D=; O=; fi
step() { printf '\n%s== %s%s\n' "$D" "$*" "$O"; }
ok()   { printf '%s  ok%s    %s\n' "$G" "$O" "$*"; }
warn() { printf '%s  warn%s  %s\n' "$Y" "$O" "$*"; PROBLEMS=$((PROBLEMS+1)); }
info() { printf '        %s\n' "$*"; }
die()  { printf '%s  FAIL%s  %s\n' "$R" "$O" "$*" >&2; exit 1; }
PROBLEMS=0

command -v kubectl >/dev/null || die "kubectl not found"

api_up() { kubectl get --raw /readyz >/dev/null 2>&1; }
wait_for() { # seconds, description, command...
  local secs=$1 what=$2; shift 2
  local end=$((SECONDS+secs))
  while ! "$@" >/dev/null 2>&1; do
    [ "$SECONDS" -lt "$end" ] || { warn "timed out waiting for $what"; return 1; }
    sleep 3
  done
}

# ---------------------------------------------------------------- 1. K3s
step "1/9  K3s"
if ! api_up; then
  warn "K3s is not answering; starting it (sudo may ask for your password)"
  sudo systemctl start k3s
  wait_for 120 "the K3s API" api_up || die "K3s did not come up. Check: sudo journalctl -u k3s -n 50"
fi
kubectl wait --for=condition=Ready node --all --timeout=180s >/dev/null || die "node is not Ready"
ok "K3s API is up, node Ready"

# The node IP is fixed when K3s starts. If the machine changed network (Wi-Fi), pods lose the API server.
node_ip=$(kubectl get nodes -o jsonpath='{.items[0].status.addresses[?(@.type=="InternalIP")].address}' | awk '{print $1}')
if ! ip -4 -o addr show | grep -q " ${node_ip}/"; then
  warn "K3s still uses the old IP $node_ip, which this machine no longer has (network changed)."
  info "Pods cannot reach the API server or cluster DNS until K3s is restarted."
  if [ -t 0 ]; then
    read -r -p "        Restart K3s now? (sudo will ask for your password) [y/N] " ans
    if [[ "$ans" =~ ^[Yy]$ ]]; then
      sudo systemctl restart k3s
      wait_for 120 "the K3s API" api_up || die "K3s did not come back"
      ok "K3s restarted"
      sleep 20
    else
      info "Skipped. Run: sudo systemctl restart k3s"
    fi
  else
    info "Run: sudo systemctl restart k3s"
  fi
else
  ok "node IP $node_ip is on this machine"
fi

# ---------------------------------------------------------------- 2. images
step "2/9  images (imported into K3s's containerd, namespace k8s.io)"
have=$(kubectl get nodes -o jsonpath='{.items[0].status.images[*].names[*]}' | tr ' ' '\n')
missing=()
for img in "${IMAGES[@]}"; do
  grep -qxF "docker.io/$img" <<<"$have" || missing+=("$img")
done
if [ "${#missing[@]}" -eq 0 ]; then
  ok "all ${#IMAGES[@]} images are already in K3s"
else
  info "not found in K3s: ${missing[*]}"
  command -v docker >/dev/null || die "docker not found, cannot import: ${missing[*]}"
  for img in "${missing[@]}"; do docker image inspect "$img" >/dev/null 2>&1 || die "image $img is not in local Docker; build or pull it first (runbook step 1)"; done
  docker save "${missing[@]}" | sudo k3s ctr -n k8s.io images import - >/dev/null
  ok "imported ${#missing[@]} image(s)"
fi

# Canary images come from the local registry (settings in ci/config.env).
[ -f ci/config.env ] && . ci/config.env
REGISTRY_NAME="${REGISTRY_NAME:-iwallet-registry}"; REGISTRY_PORT="${REGISTRY_PORT:-5000}"
if kubectl kustomize iwallet-k3s/applications/overlays/canary 2>/dev/null | grep -q "image: localhost:${REGISTRY_PORT}/"; then
  if ! curl -fs --max-time 3 "http://127.0.0.1:${REGISTRY_PORT}/v2/" >/dev/null; then
    info "local registry is not answering on 127.0.0.1:${REGISTRY_PORT}, starting container ${REGISTRY_NAME}"
    docker start "$REGISTRY_NAME" >/dev/null 2>&1 || die "registry container $REGISTRY_NAME is missing; run ci/setup.sh"
    sleep 3
    curl -fs --max-time 3 "http://127.0.0.1:${REGISTRY_PORT}/v2/" >/dev/null || die "local registry still not answering on 127.0.0.1:${REGISTRY_PORT}"
  fi
  ok "local registry is up (canary images are pulled from it)"
fi

# ---------------------------------------------------------------- 3. traefik
step "3/9  Traefik settings (entrypoints, cross-namespace routing, access log)"
traefik_ready() {
  local a
  a=$(kubectl -n kube-system get deploy traefik -o jsonpath='{range .spec.template.spec.containers[0].args[*]}{@}{"\n"}{end}' 2>/dev/null) || return 1
  grep -q 'allowCrossNamespace=true' <<<"$a" && grep -q 'entryPoints.primary.address' <<<"$a" \
    && grep -q 'entryPoints.preview.address' <<<"$a" && grep -q 'accesslog=true' <<<"$a"
}
if traefik_ready; then
  ok "Traefik already configured"
else
  info "applying iwallet-k3s/routing/traefik-entrypoints.yaml (Traefik redeploys, this takes about a minute)"
  kubectl apply -f iwallet-k3s/routing/traefik-entrypoints.yaml >/dev/null
  wait_for 420 "Traefik to pick up the new settings" traefik_ready || true
  kubectl -n kube-system rollout status deploy/traefik --timeout=240s >/dev/null || warn "Traefik rollout did not finish"
  traefik_ready && ok "Traefik configured" || warn "Traefik is missing some settings; check: kubectl -n kube-system get job helm-install-traefik"
fi

# ---------------------------------------------------------------- 4. namespaces, db, kafka
step "4/9  namespaces, database, Kafka"
kubectl apply -f iwallet-k3s/namespaces/ >/dev/null
kubectl apply -k infrastructure/db/k3s >/dev/null
kubectl -n "$INFRA_NS" scale statefulset db --replicas=1 >/dev/null
kubectl -n "$INFRA_NS" rollout status statefulset/db --timeout=300s >/dev/null && ok "database (db-0) ready" || warn "database not ready"
kubectl apply -k infrastructure/mq/k3s >/dev/null
kubectl -n "$INFRA_NS" scale statefulset broker --replicas=1 >/dev/null
kubectl -n "$INFRA_NS" rollout status statefulset/broker --timeout=300s >/dev/null && ok "Kafka (broker-0) ready" || warn "Kafka not ready"

# ---------------------------------------------------------------- 5. policies
step "5/9  network policies"
kubectl apply -k iwallet-k3s/policies/network-policies >/dev/null
ok "applied"

# ---------------------------------------------------------------- 6. apps
step "6/9  applications: stable (v1.6.0) and canary (v1.7.0)"
kubectl apply -k iwallet-k3s/applications/overlays/stable --server-side --force-conflicts >/dev/null
kubectl apply -k iwallet-k3s/applications/overlays/canary --server-side --force-conflicts >/dev/null
for ns in "$STABLE_NS" "$CANARY_NS"; do
  for d in "${ALL_DEPLOYS[@]}"; do kubectl -n "$ns" scale deploy "$d" --replicas=1 >/dev/null; done
done

# The init script creates the database roles WITHOUT passwords. On a fresh volume they must be set once.
ensure_db_roles() {
  local cu cp pu pp need
  cu=$(kubectl -n "$STABLE_NS" get secret customermgmt-db-credentials -o jsonpath='{.data.DB_USER}' | base64 -d)
  pu=$(kubectl -n "$STABLE_NS" get secret programmngr-db-credentials -o jsonpath='{.data.DB_USER}' | base64 -d)
  need=$(kubectl -n "$INFRA_NS" exec -i db-0 -- sh -c 'psql -U "$POSTGRES_USER" -d postgres -At -v cu="$0" -v pu="$1"' "$cu" "$pu" 2>/dev/null <<'SQL' || true
select count(*) from pg_authid where rolname in (:'cu', :'pu') and rolpassword is null;
SQL
)
  need=${need//[[:space:]]/}
  if [ "$need" = "0" ]; then ok "database role passwords already set"; return 0; fi
  if [ -z "$need" ]; then warn "could not check the database role passwords"; return 0; fi
  info "fresh database volume: setting the role passwords from the Secrets (values are not printed)"
  cp=$(kubectl -n "$STABLE_NS" get secret customermgmt-db-credentials -o jsonpath='{.data.DB_PASSWORD}' | base64 -d)
  pp=$(kubectl -n "$STABLE_NS" get secret programmngr-db-credentials -o jsonpath='{.data.DB_PASSWORD}' | base64 -d)
  kubectl -n "$INFRA_NS" exec -i db-0 -- sh -c 'psql -U "$POSTGRES_USER" -d postgres -v ON_ERROR_STOP=1 -v cu="$0" -v cp="$1" -v pu="$2" -v pp="$3"' "$cu" "$cp" "$pu" "$pp" >/dev/null <<'SQL'
ALTER ROLE :"cu" PASSWORD :'cp';
ALTER ROLE :"pu" PASSWORD :'pp';
SQL
  unset cp pp
  for ns in "$STABLE_NS" "$CANARY_NS"; do
    for d in "${SPRING_DEPLOYS[@]}"; do kubectl -n "$ns" rollout restart deploy "$d" >/dev/null; done
  done
  ok "passwords set; Spring services restarted"
}
ensure_db_roles

for ns in "$STABLE_NS" "$CANARY_NS"; do
  for d in "${ALL_DEPLOYS[@]}"; do
    kubectl -n "$ns" rollout status "deploy/$d" --timeout=300s >/dev/null || warn "$ns/$d not rolled out"
  done
done
ok "pods are up; now waiting for the Spring services to really finish starting (the pod probe is only a TCP check)"

started() { # namespace deployment
  local pod
  pod=$(kubectl -n "$1" get pods -l "app.kubernetes.io/name=$2" --sort-by=.metadata.creationTimestamp -o name 2>/dev/null | tail -1)
  [ -n "$pod" ] && kubectl -n "$1" logs "$pod" 2>/dev/null | grep -qE 'Started .* in [0-9.]+ seconds'
}
for ns in "$STABLE_NS" "$CANARY_NS"; do
  for d in "${SPRING_DEPLOYS[@]}"; do
    if wait_for 300 "$ns/$d to log 'Started'" started "$ns" "$d"; then ok "$ns/$d started"; fi
  done
done

# ---------------------------------------------------------------- 7. routing
step "7/9  routing"
if kubectl -n "$STABLE_NS" get traefikservice api-gateway-weighted >/dev/null 2>&1; then
  ok "keeping the existing traffic split"
else
  kubectl apply -k iwallet-k3s/routing/primary/canary-0 >/dev/null
  ok "main URL: stable 100% / canary 0% (canary-0)"
fi
kubectl apply -k iwallet-k3s/routing/canary-direct >/dev/null
kubectl apply -k iwallet-k3s/routing/stable-direct >/dev/null
ok "test URL always reaches the canary"

# ---------------------------------------------------------------- 8. port-forwards
step "8/9  localhost endpoints (port-forward to Traefik, loopback only)"
port_in_use() { ss -ltn "sport = :$1" 2>/dev/null | grep -q LISTEN; }
start_pf() { # local-port traefik-port
  local lport=$1 tport=$2 pidf="$RUN_DIR/pf-$1.pid"
  if port_in_use "$lport"; then
    if [ -f "$pidf" ] && kill -0 "$(cat "$pidf")" 2>/dev/null; then ok "port $lport: this script's port-forward is already running"
    else ok "port $lport is already in use (a port-forward started elsewhere); leaving it alone"; fi
    return 0
  fi
  setsid nohup kubectl -n kube-system port-forward --address 127.0.0.1 deploy/traefik "$lport:$tport" >"$RUN_DIR/pf-$lport.log" 2>&1 &
  echo $! >"$pidf"
  wait_for 20 "port $lport to open" port_in_use "$lport" && ok "port $lport -> Traefik $tport" || warn "port-forward on $lport did not start; see $RUN_DIR/pf-$lport.log"
}
start_pf 8080 8100
start_pf 8081 8101

# ---------------------------------------------------------------- 9. health check
step "9/9  health check"
sleep 2
for p in 8080 8081; do
  hdr=$(curl -sk -D - -o /dev/null --max-time 8 "https://127.0.0.1:$p/__health" 2>/dev/null | tr -d '\r' || true)
  code=$(awk 'NR==1{print $2}' <<<"$hdr")
  env=$(awk -F': ' 'tolower($1)=="x-iwallet-environment"{print $2}' <<<"$hdr")
  if [ "$code" = "200" ]; then ok "https://127.0.0.1:$p -> HTTP 200${env:+, answered by $env}"; else warn "https://127.0.0.1:$p -> ${code:-no answer}"; fi
done
weights=$(kubectl -n "$STABLE_NS" get traefikservice api-gateway-weighted -o jsonpath='{range .spec.weighted.services[*]}{.namespace}={.weight}% {end}' 2>/dev/null || true)

printf '\n'
if [ "$PROBLEMS" -eq 0 ]; then printf '%sAll up.%s\n' "$G" "$O"; else printf '%sUp, with %d warning(s) above.%s\n' "$Y" "$PROBLEMS" "$O"; fi
cat <<EOF
  Main URL  https://127.0.0.1:8080   split: ${weights:-unknown}
  Test URL  https://127.0.0.1:8081   always the canary
  (self-signed certificate: use curl -k, or accept the browser warning)

  Change the canary share:  kubectl apply -k iwallet-k3s/routing/primary/canary-10   (0, 10, 25, 50, 100)
  Stop everything:          bash iwallet-k3s/scripts/stop.sh
EOF
[ "$PROBLEMS" -eq 0 ]
