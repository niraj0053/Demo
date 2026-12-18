# Customer Management Service (customerMgmt)

Welcome to the Customer Management Service module of iWalletX! This README provides a concise guide for developers and AI agents to understand, build, run, and troubleshoot the service.

---

## Quick Reference

### Build
```bash
cd /path/to/iWalletX/customerMgmt
chmod +x build.sh
./build.sh
```

### Run (Docker Compose)
```bash
cd /path/to/iWalletX
docker compose up -d customermgmt-service
```

### Stop / Restart / Logs
```bash
docker compose down customermgmt-service
docker compose restart customermgmt-service
docker logs -f customermgmt
```

### API Docs
- [Swagger UI](http://localhost:8081/swagger-ui.html)

---

## Project Overview

Spring Boot microservice for:
- Customer onboarding and management
- KYC (Know Your Customer) processes
- Group, permission, and role management
- Domain configuration
- Reactive processing (Spring WebFlux)
- Audit logging
- Kafka event publishing

---

## Architecture

**Hexagonal Architecture (Ports & Adapters):**
- Application: Business logic
- Domain: Core rules/models
- Infrastructure: Persistence, external calls
- Ports: Layer interfaces

---

## Project Structure

```
customerMgmt/
├── build.sh
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── run.sh
├── src/
│   ├── main/
│   │   ├── java/com/integra/customerMgmt/
│   │   │   ├── App.java
│   │   │   └── application/
│   │   │       ├── Customer/
│   │   │       ├── KYC/
│   │   │       ├── Group/
│   │   │       └── Permission/
│   │   │   ├── config/
│   │   │   ├── domain/
│   │   │   ├── infrastructure/
│   │   │   └── ports/
│   │   └── resources/
│   │       ├── application.properties
│   │       └── keystore/
│   └── test/
└── target/
```

---

## Common Commands

```bash
./build.sh           # Build service
./run.sh             # Run locally (if configured)
mvn test             # Run tests
mvn dependency:tree  # Check dependencies
```

---

## Development Workflow

1. **Build**: Run `./build.sh` from `customerMgmt` directory
2. **Run**: Use `docker compose up -d customermgmt-service` from parent `iWalletX` directory
3. **Test**: Run `mvn test` from `customerMgmt` directory
4. **Restart**: Use `docker compose restart customermgmt-service` from parent directory
5. **Logs**: Use `docker logs -f customermgmt`

**Important**: Always build before running if code changes were made. Docker commands must be run from the parent `iWalletX` directory.

---

## Troubleshooting

- **Permission denied**: `chmod +x build.sh`
- **Maven/Docker not found**: Ensure installed and in PATH
- **Service fails to start**: Check logs, dependencies, port 8081
- **Elastic APM download fails**: Check internet connection
- **Docker build fails**: Check Dockerfile syntax
- **Tests fail**: Run `mvn test` for details

---

## Service Info

- **Service Name**: customermgmt-service
- **Container**: customermgmt
- **Port**: 8081 (external), 8080 (internal)
- **Dependencies**: eventlogging-service, programmngr-service, broker (Kafka), db
- **Tech**: Java 17, Spring Boot/WebFlux, Docker, Kafka, Elastic APM

---

## Contributing

1. Make changes in the correct layer
2. Write tests for new functionality
3. Run `./build.sh` and `mvn test`
4. Follow code structure/naming conventions
5. Test integration with dependencies

---

## Getting Help

- Check build logs in `target/`
- Docker logs: `docker logs customermgmt`
- Main docs: `docs/` folder
- Review configs and dependencies

---

## Key Takeaways

- **Build**: `./build.sh` from `customerMgmt`
- **Run**: `docker compose up -d customermgmt-service` from `iWalletX`
- **Location matters**: Build from `customerMgmt`, run Docker from `iWalletX`
- **Access**: Service at [http://localhost:8081](http://localhost:8081)

