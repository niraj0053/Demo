# Program Manager Management Service (programMngrMgmt)

This module manages program manager lifecycle and account operations for iWalletX. It uses Spring Boot, Java 17, Docker, Kafka, and Elastic APM.

## Quick Reference

### Build
```bash
cd /path/to/iWalletX/programMngrMgmt
./build.sh
```

### Run
```bash
cd /path/to/iWalletX
docker compose up -d programmngr-service
```

### Stop / Restart / Logs
```bash
docker compose down programmngr-service
docker compose restart programmngr-service
docker logs -f programmngr-mgmt
```

### API Docs
- [Swagger UI](http://localhost:8085/swagger-ui.html)

---


## Architecture

Hexagonal Architecture (Ports & Adapters):

- Application: Business logic
- Domain: Core models/rules
- Infrastructure: Persistence, integrations
- Ports: Layer interfaces

---

## Common Commands
```bash
./build.sh           # Build service
mvn test             # Run tests
mvn dependency:tree  # Check dependencies
```

---

## Troubleshooting

- **Permission denied**: `chmod +x build.sh`
- **Maven/Docker not found**: Ensure installed and in PATH
- **Service fails to start**: Check logs, dependencies, port 8085
- **Cannot access localhost:8085**: Check container status, port mapping, logs

---

## Contributing

1. Make changes in the correct layer
2. Write tests
3. Run `./build.sh` and `mvn test`
4. Follow code structure/naming
5. Test integration with dependencies

---

## Service Info

- **Service Name**: programmngr-service
- **Container**: programmngr-mgmt
- **Port**: 8085
- **Dependencies**: eventlogging-service, broker (Kafka), db

---

## AI Agent Cheat Sheet

```bash
# Build (from /programMngrMgmt)
cd /path/to/iWalletX/programMngrMgmt
./build.sh

# Run (from /iWalletX)
cd /path/to/iWalletX
docker compose up -d programmngr-service

# Stop
docker compose down programmngr-service

# View logs
docker logs -f programmngr-mgmt

# Restart
docker compose restart programmngr-service


```

**Note:** Always run build commands from `/programMngrMgmt` and Docker commands from `/iWalletX`.

