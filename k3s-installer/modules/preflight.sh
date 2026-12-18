preflight() {
    if (( EUID == 0 )); then TARGET_USER="${SUDO_USER:-}"; else TARGET_USER="$(id -un)"; fi
    [[ -n "$TARGET_USER" && "$TARGET_USER" != root ]] || error 'Run as a normal sudo-capable user.'
    TARGET_HOME="$(getent passwd "$TARGET_USER" | cut -d: -f6)"
    [[ -n "$TARGET_HOME" && -d "$TARGET_HOME" ]] || error 'User home not found.'
    [[ -f /etc/os-release ]] || error 'OS unknown.'
    source /etc/os-release
    case "$ID" in ubuntu|debian) ;; *) error 'Only Ubuntu/Debian supported.';; esac
    [[ "$(ps -p 1 -o comm=)" == systemd ]] || error 'Systemd required.'
    if (( EUID != 0 )); then sudo -v; fi
    [[ "$(systemctl show -p LoadState --value k3s-agent.service)" == not-found ]] || error 'Existing agent service detected.'
    log "Validated $PRETTY_NAME for $TARGET_USER"
}
