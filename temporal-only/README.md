# Temporal Only - Customer Onboarding

Pure Temporal implementation using Java and Spring Boot. All workflow logic and business rules are implemented in code.

## Architecture

```
Web UI ──► REST API ──► Temporal Client ──► Temporal Server
                                                    │
                                                    ▼
                                              PostgreSQL
                                             (Projections)
```

## Features

- **Workflow Orchestration**: Temporal handles all workflow state
- **Activities**: Separated business logic for reusability
- **Signal Methods**: For external events (questionnaire, customer response)
- **Timeouts**: Built-in 30-day customer response timeout
- **Retries**: Automatic retry with exponential backoff
- **Database Projections**: PostgreSQL for queries

## Technology Stack

- **Spring Boot 3.2.5**
- **Java 21**
- **Temporal SDK 1.24.1**
- **PostgreSQL 15**
- **Lombok** (for reducing boilerplate)
- **JPA/Hibernate** (for database access)

## Prerequisites

- Docker Desktop running
- Java 21+ installed
- Maven installed
- Ports available: 8080 (API), 8081 (Temporal UI), 7233 (Temporal gRPC), 5432 (PostgreSQL)

## Quick Start

### 1. Start Everything

```bash
./start.sh
```

This will:
1. Start Docker services (Temporal + PostgreSQL)
2. Wait 30 seconds for services to be ready
3. Build the application with Maven
4. Start the Spring Boot application

### 2. Access the Application

- **Web UI**: http://localhost:8080
- **Temporal UI**: http://localhost:8081
- **API**: http://localhost:8080/api/onboarding

### 3. Run Tests

```bash
# In another terminal
./test.sh
```

## Manual Testing

### Create Onboarding

```bash
curl -X POST http://localhost:8080/api/onboarding/start \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Acme Corp",
    "customerType": "PREMIUM",
    "salesPersonId": "sales1"
  }'
```

Response:
```json
{
  "workflowId": "onboarding-xxxx-xxxx-xxxx",
  "message": "Onboarding started successfully"
}
```

### Submit Questionnaire

```bash
curl -X POST http://localhost:8080/api/onboarding/{workflowId}/questionnaire \
  -H "Content-Type: application/json" \
  -d '{
    "companySize": "LARGE",
    "annualRevenue": 2000000,
    "transactionVolume": 1500
  }'
```

### Customer Accepts Offer

```bash
curl -X POST http://localhost:8080/api/onboarding/{workflowId}/customer-response \
  -H "Content-Type: application/json" \
  -d '{
    "responseType": "ACCEPT"
  }'
```

### Customer Counter-Offers

```bash
curl -X POST http://localhost:8080/api/onboarding/{workflowId}/customer-response \
  -H "Content-Type: application/json" \
  -d '{
    "responseType": "COUNTER_OFFER",
    "requestedDiscount": 30
  }'
```

### Sales Decision on Counter-Offer

```bash
curl -X POST http://localhost:8080/api/onboarding/{workflowId}/sales-decision \
  -H "Content-Type: application/json" \
  -d '{
    "decision": "ACCEPT",
    "finalDiscount": 28
  }'
```

### List All Onboardings

```bash
curl http://localhost:8080/api/onboarding/list
```

## Project Structure

```
src/main/java/com/bank/onboarding/
├── activity/
│   ├── OnboardingActivities.java          # Activity interface
│   └── OnboardingActivitiesImpl.java      # Activity implementation
├── config/
│   └── TemporalConfig.java                # Temporal worker configuration
├── controller/
│   └── OnboardingController.java          # REST API endpoints
├── model/
│   ├── CustomerType.java                  # Enums and data classes
│   ├── OnboardingView.java                # JPA entity for queries
│   └── ...
├── repository/
│   ├── OnboardingViewRepository.java      # JPA repository
│   └── OnboardingEventRepository.java
├── workflow/
│   ├── OnboardingWorkflow.java            # Workflow interface
│   └── OnboardingWorkflowImpl.java        # Workflow implementation
└── OnboardingApplication.java             # Spring Boot main class
```

## Workflow Implementation

### Workflow Interface

```java
@WorkflowInterface
public interface OnboardingWorkflow {
    @WorkflowMethod
    void startOnboarding(String workflowId, String customerName,
                        CustomerType customerType, String salesPersonId);

    @SignalMethod
    void submitQuestionnaire(QuestionnaireRequest questionnaire);

    @SignalMethod
    void customerResponse(CustomerResponseRequest response);

    @SignalMethod
    void salesDecision(SalesDecisionRequest decision);
}
```

### Key Concepts

1. **WorkflowMethod**: Entry point for the workflow
2. **SignalMethod**: External events that the workflow waits for
3. **ActivityStub**: Proxy for executing activities
4. **Workflow.await()**: Waits for conditions or timeouts

## Database Schema

### onboarding_view
```sql
CREATE TABLE onboarding_view (
    workflow_id VARCHAR(255) PRIMARY KEY,
    customer_name VARCHAR(255) NOT NULL,
    customer_type VARCHAR(50) NOT NULL,
    sales_person_id VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL,
    offer_amount DECIMAL(12, 2),
    discount_percentage DECIMAL(5, 2),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);
```

### onboarding_events
```sql
CREATE TABLE onboarding_events (
    id BIGSERIAL PRIMARY KEY,
    workflow_id VARCHAR(255) NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    event_data TEXT,
    created_at TIMESTAMP NOT NULL
);
```

## Temporal UI

Access at http://localhost:8081

Features:
- View all workflow executions
- See detailed workflow history
- Inspect workflow state
- View activity results
- Replay failed workflows

## Configuration

### application.yml

```yaml
server:
  port: 8080

temporal:
  target: localhost:7233
  namespace: default
  task-queue: onboarding-queue

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/onboarding
    username: postgres
    password: postgres
```

## Troubleshooting

### Temporal connection refused

```bash
# Check if Temporal is running
docker ps | grep temporal

# Check Temporal logs
docker logs <temporal-container-id>

# Restart services
docker-compose down
docker-compose up -d
```

### Application won't start

```bash
# Check if port 8080 is available
lsof -i :8080

# Check Java version
java -version  # Should be 21+

# Check logs
tail -f logs/application.log
```

### Workflow not progressing

1. Check Temporal UI for errors
2. Verify worker is running (check logs)
3. Ensure activities are registered
4. Check for exceptions in workflow implementation

## Advantages of This Approach

✅ **Type Safety**: All workflow logic is type-checked by compiler
✅ **Testability**: Easy to unit test with Temporal's test framework
✅ **Versioning**: Automatic versioning with Temporal
✅ **Reliability**: Built-in retries and timeouts
✅ **Scalability**: Easy horizontal scaling by adding workers
✅ **Debugging**: Full stack traces and workflow history

## Disadvantages

❌ **Learning Curve**: Temporal introduces new concepts
❌ **Infrastructure**: Requires running Temporal server
❌ **Visibility**: Business users can't see workflow visually
❌ **Memory**: Higher memory usage than embedded solutions

## Best Used For

- Long-running workflows (days to months)
- Microservices orchestration
- Workflows that need strong reliability guarantees
- Developer-driven workflow logic
- Systems that need to scale horizontally

## Next Steps

1. Explore the Temporal UI to see workflow execution
2. Try modifying business rules in `OnboardingActivitiesImpl.java`
3. Add new activities for additional functionality
4. Experiment with different timeout values
5. Compare with the other two implementations

## Resources

- [Temporal Documentation](https://docs.temporal.io/)
- [Temporal Java SDK](https://github.com/temporalio/sdk-java)
- [Temporal Samples](https://github.com/temporalio/samples-java)

---

**Enjoy building reliable workflows with Temporal!** ⚡
