install_dependencies() {
    log 'Installing system dependencies'
    run_root apt-get update
    run_root apt-get install -y curl ca-certificates
}
