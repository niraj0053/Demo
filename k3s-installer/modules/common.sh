log() { printf '\033[0;32m[INFO]\033[0m %s\n' "$*"; }
error() { printf '\033[0;31m[ERROR]\033[0m %s\n' "$*" >&2; exit 1; }
run_root() { if (( EUID == 0 )); then "$@"; else sudo -- "$@"; fi; }
run_user() { if (( EUID == 0 )); then sudo -H -u "$TARGET_USER" -- "$@"; else "$@"; fi; }
kube() { run_root /usr/local/bin/k3s kubectl --kubeconfig /etc/rancher/k3s/k3s.yaml "$@"; }
