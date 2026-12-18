configure_kubeconfig() {
    KUBECONFIG_PATH="$TARGET_HOME/.kube/config"
    run_user mkdir -p "$TARGET_HOME/.kube"
    run_user chmod 700 "$TARGET_HOME/.kube"
    # Perform home-directory writes as the target user, not root.
    if run_user test -e "$KUBECONFIG_PATH"; then
        if ! run_root cmp -s /etc/rancher/k3s/k3s.yaml "$KUBECONFIG_PATH"; then
            run_user cp -- "$KUBECONFIG_PATH" "${KUBECONFIG_PATH}.backup.$(date +%s%N)"
            log 'Existing kubeconfig backed up'
        fi
    fi
    run_root cat /etc/rancher/k3s/k3s.yaml | run_user bash -c 'set -eu; umask 077; t=$(mktemp "$1/.config.XXXXXX"); trap '\''rm -f -- "$t"'\'' EXIT; cat > "$t"; chmod 600 "$t"; mv -T -- "$t" "$1/config"' _ "$TARGET_HOME/.kube"
    log 'Kubeconfig configured; no shell profile changes required'
}
