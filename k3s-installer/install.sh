#!/usr/bin/env bash
# Author: Niraj Kumar | Modular K3s installer
set -Eeuo pipefail
umask 077
BASE_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
source "$BASE_DIR/config.env"
for module in common preflight dependencies k3s-server kubeconfig cluster-token dashboard verification; do
    source "$BASE_DIR/modules/$module.sh"
done
trap 'rc=$?; printf "[ERROR] Installation stopped at line %s (exit %s).\n" "$LINENO" "$rc" >&2' ERR
main() {
    preflight
    install_dependencies
    install_k3s_server
    wait_for_cluster
    configure_kubeconfig
    validate_cluster_tokens
    if [[ "$INSTALL_DASHBOARD" == true ]]; then
        install_dashboard
        configure_dashboard_access
    fi
    verify_installation
}
main "$@"
