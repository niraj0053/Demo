install_k3s_server() (
    if [[ "$(systemctl show -p LoadState --value k3s.service)" == not-found ]]; then
        log 'Installing K3s server'
        local installer
        installer="$(mktemp)"
        trap 'rm -f -- "$installer"' EXIT
        curl -fsSL --retry 3 https://get.k3s.io -o "$installer"
        local -a args=(INSTALL_K3S_EXEC=server)
        [[ -z "$K3S_VERSION" ]] || args+=("INSTALL_K3S_VERSION=$K3S_VERSION")
        run_root env "${args[@]}" sh "$installer"
    else
        log 'Existing server service detected; skipping installation'
    fi
    run_root systemctl enable --now k3s
)
wait_for_cluster() {
    log 'Waiting for Kubernetes API'
    local i
    for ((i=0;i<60;i++)); do
        if run_root test -s /etc/rancher/k3s/k3s.yaml && systemctl is-active --quiet k3s && kube --request-timeout=5s get --raw=/readyz >/dev/null 2>&1; then
            log 'Kubernetes API ready'
            kube wait --for=condition=Ready nodes --all --timeout=180s
            return 0
        fi
        sleep 3
    done
    error 'API not ready; inspect sudo journalctl -u k3s'
}
