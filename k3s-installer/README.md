# K3s installer — legacy Kubernetes Dashboard v2.0.4

Run `bash install.sh` on an internet-connected Ubuntu/Debian systemd host.
This installs the server and the exact requested legacy Dashboard manifest; Helm is not required.
Use only for isolated evaluation: the dashboard is obsolete and compatibility with current K3s is not established.

Run `bash dashboard-token.sh` to request a short-lived read-only login token.
Run `kubectl -n kubernetes-dashboard port-forward --address 127.0.0.1 svc/kubernetes-dashboard 8443:443` and open https://localhost:8443 (self-signed certificate expected).
For remote hosts, use an SSH local tunnel rather than exposing the dashboard.
Cluster join tokens remain in their root-protected K3s files.
This installer does not remove any previously installed Headlamp release.
Bash syntax checked; no live cluster test performed.
