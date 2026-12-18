verify_installation() {
    kube get nodes -o wide
    kube get pods -A
    if [[ "$INSTALL_DASHBOARD" == true ]]; then
        kube -n "$DASHBOARD_NAMESPACE" rollout status deployment/kubernetes-dashboard --timeout=180s
        kube -n "$DASHBOARD_NAMESPACE" rollout status deployment/dashboard-metrics-scraper --timeout=180s
        kube -n "$DASHBOARD_NAMESPACE" get svc kubernetes-dashboard
    fi
    log 'Installation completed'
    printf 'Kubeconfig: %s\n' "$KUBECONFIG_PATH"
    printf 'Agent token (retrieve privately): sudo cat %s\n' "$AGENT_TOKEN_PATH"
    if [[ "$INSTALL_DASHBOARD" == true ]]; then
        printf 'Dashboard token: kubectl -n %s create token dashboard-viewer --duration=%s\n' "$DASHBOARD_NAMESPACE" "$DASHBOARD_TOKEN_DURATION"
        printf 'Dashboard access: kubectl -n %s port-forward --address 127.0.0.1 svc/kubernetes-dashboard 8443:443\n' "$DASHBOARD_NAMESPACE"
        printf 'Browser: https://localhost:8443\n'
    fi
}
