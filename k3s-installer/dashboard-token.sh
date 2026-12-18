#!/usr/bin/env bash
set -Eeuo pipefail
source "$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)/config.env"
exec kubectl -n "$DASHBOARD_NAMESPACE" create token dashboard-viewer --duration="$DASHBOARD_TOKEN_DURATION"
