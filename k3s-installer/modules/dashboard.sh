install_dashboard() {
    log 'Installing legacy Kubernetes Dashboard v2.0.4 (ClusterIP only)'
    kube apply -f "$DASHBOARD_MANIFEST"
}
configure_dashboard_access() {
    log 'Configuring read-only dashboard login'
    kube apply -f - <<YAML
apiVersion: v1
kind: ServiceAccount
metadata:
  name: dashboard-viewer
  namespace: $DASHBOARD_NAMESPACE
---
apiVersion: rbac.authorization.k8s.io/v1
kind: ClusterRoleBinding
metadata:
  name: k3s-dashboard-viewer
roleRef:
  apiGroup: rbac.authorization.k8s.io
  kind: ClusterRole
  name: view
subjects:
- kind: ServiceAccount
  name: dashboard-viewer
  namespace: $DASHBOARD_NAMESPACE
YAML
}
