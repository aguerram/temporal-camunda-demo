# Camunda Platform 8 vs Temporal - Demo Comparison

A comprehensive comparison demo between Camunda Platform 8 and Temporal workflow engines, implementing a sales qualification process for a banking solution.

## Overview

This project demonstrates the same business process implemented in both **Camunda Platform 8** and **Temporal**, allowing for a side-by-side comparison of:

- Development experience
- Deployment complexity
- Monitoring capabilities
- Performance characteristics
- Operational overhead

### Business Scenario

A bank wants to sell transaction monitoring and POS solutions to companies. The sales qualification process:

1. Receives customer information (company name, revenue, employees, interests)
2. Evaluates qualification criteria:
   - Must be a current banking customer
   - Must show interest in at least one solution
   - Annual revenue ≥ $500,000
   - Number of employees ≥ 50
3. Sends contract email if qualified
4. Sends regret email if not qualified

---

## Architecture

### Project Structure

```
camunda-temporal/
├── common/                          # Shared models and services
│   └── src/main/java/com/demo/common/
│       ├── model/                   # Domain models
│       └── service/                 # Business logic services
├── camunda-impl/                    # Camunda Platform 8 implementation
│   ├── src/main/java/com/demo/camunda/
│   │   ├── controller/              # Spring MVC controllers
│   │   ├── service/                 # Workflow service
│   │   └── worker/                  # Zeebe job workers
│   └── src/main/resources/
│       ├── processes/               # BPMN process definitions
│       └── templates/               # Thymeleaf templates
├── temporal-impl/                   # Temporal implementation
│   ├── src/main/java/com/demo/temporal/
│   │   ├── activity/                # Temporal activities
│   │   ├── config/                  # Temporal configuration
│   │   ├── controller/              # Spring MVC controllers
│   │   ├── service/                 # Workflow service
│   │   └── workflow/                # Temporal workflow definitions
│   └── src/main/resources/
│       └── templates/               # Thymeleaf templates
├── docker-compose.yml               # Complete infrastructure setup
├── COMPARISON.md                    # Detailed comparison analysis
└── README.md                        # This file
```

### Technologies Used

- **Java 21** - Programming language
- **Spring Boot 3.3.5** - Application framework
- **Thymeleaf** - Web template engine
- **Camunda Platform 8.6.3** - Workflow engine (Zeebe)
- **Temporal 1.25.2** - Workflow engine
- **Maven** - Build tool
- **Docker & Docker Compose** - Containerization

---

## Quick Start

### Prerequisites

- **Docker** and **Docker Compose** installed
- **Java 21** (for local development)
- **Maven 3.9+** (for local development)
- At least **4GB RAM** available for Docker

### Running the Complete Demo

1. **Clone the repository**:
   ```bash
   git clone <repository-url>
   cd camunda-temporal
   ```

2. **Start all services**:
   ```bash
   docker-compose up -d
   ```

   This will start:
   - Camunda Platform 8 (Zeebe + Operate + Elasticsearch)
   - Temporal (Server + UI + PostgreSQL)
   - Both Spring Boot applications

3. **Wait for services to be ready** (~2-3 minutes):
   ```bash
   # Check service health
   docker-compose ps

   # Watch logs
   docker-compose logs -f
   ```

4. **Access the applications**:

   | Service | URL | Description |
   |---------|-----|-------------|
   | **Camunda App** | http://localhost:8080 | Sales qualification form (Camunda) |
   | **Temporal App** | http://localhost:8081 | Sales qualification form (Temporal) |
   | **Camunda Operate** | http://localhost:8090 | Process monitoring UI |
   | **Temporal UI** | http://localhost:8088 | Workflow monitoring UI |
   | **Elasticsearch** | http://localhost:9200 | Search engine (Camunda backend) |
   | **PostgreSQL** | localhost:5432 | Database (Temporal backend) |

5. **Stop all services**:
   ```bash
   docker-compose down
   ```

---

## Testing the Workflows

### Scenario 1: Qualified Customer

1. Navigate to either http://localhost:8080 (Camunda) or http://localhost:8081 (Temporal)
2. Fill out the form:
   - **Company Name**: Acme Corp
   - **Contact Email**: sales@acme.com
   - **Annual Revenue**: 1000000
   - **Number of Employees**: 100
   - **Interested in Online Monitoring**: ✓ (checked)
   - **Currently a Banking Customer**: ✓ (checked)
3. Submit the form
4. Check the application logs to see the contract email being "sent"
5. Monitor the workflow execution in:
   - **Camunda**: http://localhost:8090
   - **Temporal**: http://localhost:8088

### Scenario 2: Not Qualified Customer (Low Revenue)

1. Navigate to the form
2. Fill out:
   - **Company Name**: Small Business Inc
   - **Contact Email**: info@smallbiz.com
   - **Annual Revenue**: 100000 (below threshold)
   - **Number of Employees**: 10 (below threshold)
   - **Interested in POS**: ✓ (checked)
   - **Currently a Banking Customer**: ✓ (checked)
3. Submit and observe the regret email in logs

### Scenario 3: Not a Current Customer

1. Navigate to the form
2. Fill out with all criteria met EXCEPT:
   - **Currently a Banking Customer**: ☐ (unchecked)
3. Submit and observe immediate rejection

---

## Viewing Logs

### All Services
```bash
docker-compose logs -f
```

### Specific Service
```bash
docker-compose logs -f camunda-app
docker-compose logs -f temporal-app
docker-compose logs -f zeebe
docker-compose logs -f temporal
```

### Email Mock Service Output

Both implementations log "sent emails" to the console:

```
======================================
SENDING CONTRACT EMAIL
To: sales@acme.com
Company: Acme Corp
Subject: Congratulations! Your Service Contract is Ready
Body: Dear Acme Corp...
======================================
```

---

## Development

### Building Locally

1. **Build all modules**:
   ```bash
   mvn clean install
   ```

2. **Build specific module**:
   ```bash
   mvn clean install -pl camunda-impl -am
   mvn clean install -pl temporal-impl -am
   ```

### Running Locally (Without Docker)

#### Prerequisites

You need to run the workflow engines locally:

**For Camunda:**
```bash
# Start Zeebe and Elasticsearch
docker-compose up -d zeebe elasticsearch operate
```

**For Temporal:**
```bash
# Start Temporal and PostgreSQL
docker-compose up -d temporal postgresql temporal-ui
```

#### Running Camunda Implementation

```bash
cd camunda-impl
mvn spring-boot:run
```

Access at: http://localhost:8080

#### Running Temporal Implementation

```bash
cd temporal-impl
mvn spring-boot:run
```

Access at: http://localhost:8081

---

## Monitoring & Administration

### Camunda Operate

**URL**: http://localhost:8090

**Features**:
- Visual BPMN process tracking
- Process instance search and filtering
- Incident management
- Variable inspection and modification
- Process statistics

**How to Use**:
1. Submit a form at http://localhost:8080
2. Navigate to Operate
3. Click on "sales-qualification-process"
4. See running and completed instances
5. Click on an instance to see detailed execution flow

### Temporal UI

**URL**: http://localhost:8088

**Features**:
- Workflow execution history
- Search workflows by ID or attributes
- Workflow stack traces and failures
- Activity execution details
- Query capability

**How to Use**:
1. Submit a form at http://localhost:8081
2. Navigate to Temporal UI
3. Select the "default" namespace
4. See workflow executions
5. Click on a workflow ID to see detailed history

---

## Configuration

### Camunda Configuration

**File**: `camunda-impl/src/main/resources/application.yml`

Key settings:
```yaml
camunda:
  client:
    zeebe:
      gateway-address: localhost:26500  # Zeebe broker address
      default-job-worker-timeout: PT10M # Worker timeout
```

### Temporal Configuration

**File**: `temporal-impl/src/main/resources/application.yml`

Key settings:
```yaml
temporal:
  service-url: localhost:7233           # Temporal server address
  namespace: default                    # Temporal namespace
  task-queue: sales-qualification-queue # Task queue name
```

---

## Troubleshooting

### Services Not Starting

```bash
# Check Docker resources
docker stats

# Ensure at least 4GB RAM is allocated to Docker
# Restart Docker daemon if needed
```

### Port Conflicts

If ports are already in use, modify `docker-compose.yml`:

```yaml
# Example: Change Camunda app port
services:
  camunda-app:
    ports:
      - "8082:8080"  # Changed from 8080 to 8082
```

### Elasticsearch Issues

```bash
# Increase vm.max_map_count on Linux
sudo sysctl -w vm.max_map_count=262144

# Make it permanent
echo "vm.max_map_count=262144" | sudo tee -a /etc/sysctl.conf
```

### Workflow Not Executing

**Camunda**:
1. Check if Zeebe is running: `docker-compose logs zeebe`
2. Verify process is deployed: Check Operate UI
3. Check worker is running: Look for "JobWorker" logs in camunda-app

**Temporal**:
1. Check if Temporal server is running: `docker-compose logs temporal`
2. Verify worker is started: Look for "Started workers" in temporal-app logs
3. Check workflow registration: Look for "Registered workflow" logs

### Viewing Container Logs

```bash
# Real-time logs
docker-compose logs -f [service-name]

# Last 100 lines
docker-compose logs --tail=100 [service-name]

# Specific timestamp range
docker-compose logs --since 10m [service-name]
```

---

## Performance Testing

### Simple Load Test with curl

**Camunda**:
```bash
for i in {1..10}; do
  curl -X POST http://localhost:8080/submit \
    -H "Content-Type: application/x-www-form-urlencoded" \
    -d "companyName=Company$i&contactEmail=test$i@example.com&annualRevenue=1000000&numberOfEmployees=100&interestedInOnlineMonitoring=true&isCurrentCustomer=true"
done
```

**Temporal**:
```bash
for i in {1..10}; do
  curl -X POST http://localhost:8081/submit \
    -H "Content-Type: application/x-www-form-urlencoded" \
    -d "companyName=Company$i&contactEmail=test$i@example.com&annualRevenue=1000000&numberOfEmployees=100&interestedInOnlineMonitoring=true&isCurrentCustomer=true"
done
```

---

## Comparison Summary

For a detailed comparison, see [COMPARISON.md](./COMPARISON.md)

### Quick Takeaways

| Aspect | Camunda Platform 8 | Temporal |
|--------|-------------------|----------|
| **Approach** | BPMN visual modeling | Code-first workflows |
| **Best For** | Business-IT collaboration | Developer teams |
| **Deployment** | More complex (4+ services) | Simpler (3 services) |
| **Operations** | Elasticsearch expertise needed | Standard PostgreSQL |
| **Learning Curve** | BPMN + Zeebe API | Temporal programming model |
| **Monitoring** | Excellent visual tracking | Excellent debugging tools |

---

## Additional Resources

### Camunda
- [Official Documentation](https://docs.camunda.io/)
- [BPMN 2.0 Tutorial](https://camunda.com/bpmn/)
- [Camunda Modeler](https://camunda.com/download/modeler/)
- [Community Forum](https://forum.camunda.io/)

### Temporal
- [Official Documentation](https://docs.temporal.io/)
- [Java SDK Guide](https://docs.temporal.io/dev-guide/java)
- [Temporal University](https://learn.temporal.io/)
- [Community Slack](https://temporal.io/slack)

---

## License

This demo project is provided for educational and evaluation purposes.

---

## Contributing

This is a demo project. For production implementations, please refer to the official documentation of Camunda and Temporal.

---

## Support

For issues with this demo:
- Check the troubleshooting section above
- Review logs with `docker-compose logs`
- Ensure Docker has sufficient resources (4GB+ RAM)

For platform-specific questions:
- Camunda: https://forum.camunda.io/
- Temporal: https://temporal.io/slack
