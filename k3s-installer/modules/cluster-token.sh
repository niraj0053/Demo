validate_cluster_tokens() {
    SERVER_TOKEN_PATH=/var/lib/rancher/k3s/server/token
    AGENT_TOKEN_PATH=/var/lib/rancher/k3s/server/agent-token
    run_root test -s "$SERVER_TOKEN_PATH" || error 'Server token missing'
    run_root test -s "$AGENT_TOKEN_PATH" || error 'Agent token missing'
    log 'K3s join tokens available in protected original files'
    # Do not print, copy, or persist credentials in logs.
}
