# Customer Onboarding Workflow: Three Implementation Approaches

This project demonstrates and compares three different approaches to implementing a customer onboarding workflow system with questionnaires, offers, and counter-offers.

## Three Implementations

### 1. Temporal Only (`temporal-only/`)
Pure Temporal workflows with Java/Spring Boot. Workflow orchestration and business logic in code.

**Port:** 8080
**Temporal UI:** http://localhost:8081

### 2. Camunda Embedded (`camunda-embedded/`)
Camunda BPMN engine embedded in Spring Boot. Visual process modeling with BPMN and DMN.

**Port:** 8082

### 3. Temporal + DMN (`temporal-dmn/`)
Hybrid approach combining Temporal workflows with Camunda DMN for business rules.

**Port:** 8084
**Temporal UI:** http://localhost:8083

## Quick Start

### Prerequisites

- **Docker Desktop** installed and running
- **Java 21+** (`java -version`)
- **Maven** (`mvn -version`)
- At least **8GB RAM** available for Docker

### Running Each Implementation

Each implementation has its own directory with:
- `start.sh` - Starts Docker services, builds, and runs the application
- `test.sh` - Runs automated tests against the API
- `README.md` - Specific instructions for that implementation

```bash
# Temporal Only
cd temporal-only
./start.sh

# In another terminal
./test.sh

# Camunda Embedded
cd camunda-embedded
./start.sh
./test.sh

# Temporal + DMN
cd temporal-dmn
./start.sh
./test.sh
```

## Project Structure

```
.
├── temporal-only/          # Pure Temporal implementation
│   ├── src/
│   ├── docker-compose.yml
│   ├── start.sh
│   ├── test.sh
│   └── README.md
│
├── camunda-embedded/       # Camunda embedded implementation
│   ├── src/
│   ├── docker-compose.yml
│   ├── start.sh
│   ├── test.sh
│   └── README.md
│
├── temporal-dmn/           # Temporal + DMN hybrid
│   ├── src/
│   ├── docker-compose.yml
│   ├── start.sh
│   ├── test.sh
│   └── README.md
│
├── COMPARISON.md           # Detailed comparison of all three
├── instructions.md         # Original implementation instructions
└── README.md              # This file
```

## Workflow Features

All three implementations support:

1. **Start Onboarding** - Create a new onboarding workflow
2. **Questionnaire Submission** - Sales team fills out customer information
3. **Offer Calculation** - System calculates discount based on business rules
4. **Customer Response** - Customer can accept, reject, or counter-offer
5. **Counter-Offer Handling** - Sales team can accept or reject counter-offers
6. **Contract Generation** - Final contract generated on acceptance

## Business Rules

All implementations use the same discount calculation rules:

| Customer Type | Annual Revenue | Transaction Volume | Discount |
|--------------|----------------|-------------------|----------|
| PREMIUM | > $1M | > 1000 | 25% |
| PREMIUM | > $500K | > 500 | 20% |
| REGULAR | - | > 1000 | 15% |
| Any | - | - | 10% (default) |

**Implementation:**
- **Temporal Only**: Java code
- **Camunda Embedded**: DMN decision table
- **Temporal + DMN**: DMN decision table called from Temporal activity

## Web UIs

Each implementation includes a simple web interface:

- **Temporal Only**: http://localhost:8080
- **Camunda Embedded**: http://localhost:8082
- **Temporal + DMN**: http://localhost:8084

Features:
- Start new onboarding
- Submit questionnaires
- Send customer responses
- Handle counter-offers
- View all active onboardings

## Comparison

See [COMPARISON.md](COMPARISON.md) for a detailed comparison including:

- Architecture diagrams
- Feature comparison matrix
- Performance benchmarks
- Code comparisons
- When to use each approach
- Real-world use cases

## Key Differences

| Aspect | Temporal Only | Camunda Embedded | Temporal + DMN |
|--------|--------------|------------------|----------------|
| **Workflow** | Code (Java) | BPMN (XML) | Code (Java) |
| **Business Rules** | Code (Java) | DMN (XML) | DMN (XML) |
| **Infrastructure** | Temporal + PostgreSQL | PostgreSQL only | Temporal + PostgreSQL |
| **Memory** | ~1.5GB | ~800MB | ~1.6GB |
| **Complexity** | Medium | Low | High |
| **Best For** | Developers | Business Users | Hybrid Teams |

## Testing

Each implementation includes:

1. **Automated Tests** (`test.sh`):
   - Creates multiple onboardings
   - Submits questionnaires
   - Tests accept/reject/counter-offer flows
   - Verifies database state

2. **Manual Testing** (via Web UI):
   - Interactive testing through browser
   - Real-time status updates
   - Visual feedback

3. **Workflow Monitoring**:
   - **Temporal implementations**: Use Temporal UI to see workflow history
   - **Camunda implementation**: Use REST API or custom UI

## Troubleshooting

### Services won't start
```bash
# Check if ports are in use
lsof -i :8080
lsof -i :8081
lsof -i :8082

# Stop conflicting processes or change ports in application.yml
```

### Application won't connect to Temporal
```bash
# Verify Temporal is running
docker ps | grep temporal

# Check Temporal logs
docker logs <temporal_container_id>

# Test connection
telnet localhost 7233
```

### Database connection fails
```bash
# Check PostgreSQL is running
docker ps | grep postgres

# Test connection
docker exec -it <postgres_container> psql -U postgres

# Verify credentials in application.yml match docker-compose.yml
```

### Build fails
```bash
# Check Java version
java -version  # Must be 21+

# Clean and rebuild
mvn clean install -DskipTests

# Check for dependency issues
mvn dependency:tree
```

## Next Steps

1. **Run all three** implementations
2. **Compare** the developer experience
3. **Show UIs** to stakeholders
4. **Read** [COMPARISON.md](COMPARISON.md) for detailed analysis
5. **Choose** the approach that fits your needs

## Resources

- [Temporal Documentation](https://docs.temporal.io/)
- [Camunda Documentation](https://docs.camunda.org/)
- [DMN Specification](https://www.omg.org/dmn/)
- [BPMN Specification](https://www.omg.org/bpmn/)

## License

This project is provided as-is for educational and evaluation purposes.

## Support

For questions or issues:
1. Check the troubleshooting section above
2. Review individual README files in each implementation directory
3. Consult the COMPARISON.md for architectural guidance

---

**Happy Workflow Building!** 🚀
