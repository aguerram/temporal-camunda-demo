# Quick Start Guide

## Prerequisites

- Docker & Docker Compose
- Java 21 (for local development)
- Maven 3.9+ (for local development)
- 4GB+ RAM available for Docker

## Option 1: Docker Compose (Recommended)

### Start Everything

```bash
# Start all services (infrastructure + applications)
docker-compose up -d

# Watch logs
docker-compose logs -f
```

### Wait for Services (~2-3 minutes)

Check service status:
```bash
docker-compose ps
```

All services should show "Up" or "Up (healthy)".

### Access Applications

| Service | URL | Description |
|---------|-----|-------------|
| **Camunda App** | http://localhost:8080 | Submit qualification forms |
| **Temporal App** | http://localhost:8081 | Submit qualification forms |
| **Camunda Operate** | http://localhost:8090 | Monitor Camunda workflows |
| **Temporal UI** | http://localhost:8088 | Monitor Temporal workflows |

### Test the Workflow

1. Go to http://localhost:8080 (Camunda) or http://localhost:8081 (Temporal)
2. Fill in the form:
   - **Company Name**: Test Corp
   - **Email**: test@example.com
   - **Revenue**: 1000000
   - **Employees**: 100
   - **Interested in Online Monitoring**: ✓
   - **Current Customer**: ✓
3. Submit
4. Check logs: `docker-compose logs -f camunda-app` or `docker-compose logs -f temporal-app`
5. You'll see the "email" being sent in the logs

### Stop Everything

```bash
docker-compose down
```

---

## Option 2: Local Development

### 1. Build the Project

```bash
# Make build script executable (first time only)
chmod +x build.sh

# Build all modules
./build.sh

# Or manually:
mvn clean package -DskipTests
```

### 2. Start Infrastructure Only

```bash
# For Camunda development
docker-compose up -d zeebe elasticsearch operate

# For Temporal development
docker-compose up -d temporal postgresql temporal-ui
```

### 3. Run Application Locally

**Camunda:**
```bash
cd camunda-impl
mvn spring-boot:run
```
Access at http://localhost:8080

**Temporal:**
```bash
cd temporal-impl
mvn spring-boot:run
```
Access at http://localhost:8081

---

## Troubleshooting

### Port Already in Use

If you see port conflicts, stop conflicting services or change ports in `docker-compose.yml`.

### Not Enough Memory

Docker needs at least 4GB RAM. Check Docker Desktop settings.

### Build Fails

Make sure you have Java 21:
```bash
java -version

# If using SDKMAN:
sdk list java
sdk use java 21.x.x-tem
```

### Services Not Starting

```bash
# Check logs
docker-compose logs [service-name]

# Restart a specific service
docker-compose restart [service-name]

# Clean restart
docker-compose down
docker-compose up -d
```

### Maven Dependency Issues

If you encounter issues with Camunda dependencies, you may need to:

1. Check Maven Central for the correct version
2. Or use a BOM (Bill of Materials) approach
3. Or update to a more stable version

---

## What's Next?

1. **Read the comparison**: See [COMPARISON.md](./COMPARISON.md) for detailed analysis
2. **Explore the code**: Check out the implementation differences
3. **Test different scenarios**: Try qualified vs not-qualified customers
4. **Monitor workflows**: Use Operate (Camunda) and Temporal UI to see workflow execution

---

## Useful Commands

```bash
# View all running containers
docker-compose ps

# Follow logs for specific service
docker-compose logs -f camunda-app

# Restart a service
docker-compose restart temporal-app

# Stop all services but keep data
docker-compose stop

# Stop and remove everything (including volumes)
docker-compose down -v

# Rebuild Docker images
docker-compose build --no-cache

# Scale workers (example)
docker-compose up -d --scale camunda-app=2
```

---

## Architecture at a Glance

```
┌─────────────────────────────────────────────┐
│           User Browser                       │
└──────────┬────────────────────┬──────────────┘
           │                    │
     :8080 │              :8081 │
           │                    │
┌──────────▼───────┐  ┌─────────▼────────────┐
│  Camunda App     │  │  Temporal App        │
│  (Spring Boot)   │  │  (Spring Boot)       │
└──────────┬───────┘  └─────────┬────────────┘
           │                    │
           │                    │
┌──────────▼───────┐  ┌─────────▼────────────┐
│  Zeebe           │  │  Temporal Server     │
│  (Workflow Eng)  │  │  (Workflow Engine)   │
└──────────┬───────┘  └─────────┬────────────┘
           │                    │
┌──────────▼───────┐  ┌─────────▼────────────┐
│  Elasticsearch   │  │  PostgreSQL          │
│  (Data Store)    │  │  (Data Store)        │
└──────────────────┘  └──────────────────────┘

┌──────────────────┐  ┌──────────────────────┐
│  Operate :8090   │  │  Temporal UI :8088   │
│  (Monitor UI)    │  │  (Monitor UI)        │
└──────────────────┘  └──────────────────────┘
```

---

## Demo Flow

1. **User submits form** → Web UI (Thymeleaf)
2. **Controller receives request** → Spring MVC
3. **Workflow starts** → Camunda/Zeebe or Temporal
4. **Evaluate qualification** → Business logic (common module)
5. **Decision made** → Qualified or Not Qualified
6. **Send email** → Mock email service (logs to console)
7. **Workflow completes** → Can be viewed in monitoring UIs

---

## Success!

If you can access both applications and see workflow executions in the monitoring UIs, you're all set! 🎉

Check out [COMPARISON.md](./COMPARISON.md) for detailed insights on which platform might be better for your use case.
