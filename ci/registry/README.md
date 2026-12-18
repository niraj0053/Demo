# Local image registry

A private place on your own machine where Docker images are stored, so a Kubernetes cluster
on the same machine can pull them. This folder only does that. It knows nothing about iWallet,
Jenkins or the pipeline.

```
./registry.sh up        # create and start it
./registry.sh status    # check it, list stored images
```

Needs Docker (usable without sudo) and curl. Nothing else is installed or changed.

Use it
```
docker tag  myapp:1.0  localhost:5000/myapp:1.0
docker push localhost:5000/myapp:1.0
```
In a pod spec, write `image: localhost:5000/myapp:1.0`.

Notes
- Listens on 127.0.0.1:5000 only, no password. Do not publish the port.
- Images live in the Docker volume `iwallet-registry` and survive restarts (`--restart unless-stopped`).
- Other port or name: `REGISTRY_PORT=5001 REGISTRY_NAME=myreg ./registry.sh up`.
- Pulling from `localhost:5000` inside the cluster works on K3s (tested). Other clusters differ:
  kind and minikube run the node in a container, where `localhost` is not your machine and the
  registry must be connected to their network; Docker Desktop's cluster shares Docker's images
  and needs no registry for local images.
- To delete everything it stored: `./registry.sh purge`.
