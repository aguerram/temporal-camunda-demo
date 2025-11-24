# Temporal + DMN Hybrid - Customer Onboarding

Hybrid approach combining Temporal workflows for orchestration with Camunda DMN for business rules. Best of both worlds.

## Architecture

```
Web UI ──► REST API ──► Temporal Client ──► Temporal Server
                                                    │
                                                    ▼
                                            Temporal Worker
                                                    │
                                                    ├──► Workflows (Java)
                                                    ├──► Activities (Java)
                                                    └──► DMN Service
                                                            │
                                                            ▼
                                                    Camunda DMN Engine
                                                            │
                                                            ▼
                                                      PostgreSQL
                                                    (Projections)
```

## Features

- **Temporal Orchestration**: Reliable workflow execution
- **DMN Business Rules**: Visual decision tables
- **Separation of Concerns**: Workflow logic ≠ Business rules
- **Type Safety**: Java for workflows, DMN for rules
- **Best of Both**: Reliability + Visual rules

## Technology Stack

- **Spring Boot 3.2.5**
- **Java 21**
- **Temporal SDK 1.24.1**
- **Camunda DMN Engine 7.21.0** (standalone)
- **PostgreSQL 15**
- **Lombok**
- **JPA/Hibernate**

## Prerequisites

- Docker Desktop running
- Java 21+ installed
- Maven installed
- Ports available: 8084 (API), 8083 (Temporal UI), 7234 (Temporal gRPC), 5434 (PostgreSQL)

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

- **Web UI**: http://localhost:8084
- **Temporal UI**: http://localhost:8083
- **API**: http://localhost:8084/api/onboarding

### 3. Run Tests

```bash
# In another terminal
./test.sh
```

## How It Works

### Workflow Layer (Temporal)

Handles orchestration, state management, retries, and timeouts:

```java
@Override
public void startOnboarding(...) {
    // Wait for questionnaire
    Workflow.await(() -> questionnaire != null);

    // Calculate discount using DMN
    discountPercentage = activities.calculateOfferUsingDmn(
        customerType,
        questionnaire.companySize(),
        questionnaire.annualRevenue(),
        questionnaire.transactionVolume()
    );

    // Continue workflow...
}
```

### Business Rules Layer (DMN)

Handles decision logic in visual tables:

```xml
<!-- DMN Decision Table -->
<decision id="discount-decision">
  <decisionTable>
    <rule>
      <inputEntry>"PREMIUM"</inputEntry>
      <inputEntry>&gt; 1000000</inputEntry>
      <inputEntry>&gt; 1000</inputEntry>
      <outputEntry>25</outputEntry>
    </rule>
    <!-- More rules... -->
  </decisionTable>
</decision>
```

### Integration

Activity calls DMN service:

```java
@Override
public BigDecimal calculateOfferUsingDmn(...) {
    // Use DMN service to evaluate decision
    BigDecimal discount = dmnService.calculateDiscount(
        customerType.name(),
        annualRevenue,
        transactionVolume
    );

    log.info("DMN calculated discount: {}%", discount);
    return discount;
}
```

## Manual Testing

### Create Onboarding

```bash
curl -X POST http://localhost:8084/api/onboarding/start \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Acme Corp",
    "customerType": "PREMIUM",
    "salesPersonId": "sales1"
  }'
```

### Submit Questionnaire (Triggers DMN)

```bash
curl -X POST http://localhost:8084/api/onboarding/{workflowId}/questionnaire \
  -H "Content-Type: application/json" \
  -d '{
    "companySize": "LARGE",
    "annualRevenue": 2000000,
    "transactionVolume": 1500
  }'
```

**Expected**: DMN will calculate 25% discount for Premium + high revenue + high volume

### Customer Response

```bash
curl -X POST http://localhost:8084/api/onboarding/{workflowId}/customer-response \
  -H "Content-Type: application/json" \
  -d '{
    "responseType": "ACCEPT"
  }'
```

### Sales Decision

```bash
curl -X POST http://localhost:8084/api/onboarding/{workflowId}/sales-decision \
  -H "Content-Type: application/json" \
  -d '{
    "decision": "ACCEPT",
    "finalDiscount": 28
  }'
```

## Project Structure

```
src/main/
├── java/com/bank/onboarding/
│   ├── activity/
│   │   ├── OnboardingActivities.java          # Activity interface
│   │   └── OnboardingActivitiesImpl.java      # Uses DMN service
│   ├── config/
│   │   └── TemporalConfig.java                # Temporal worker
│   ├── controller/
│   │   └── OnboardingController.java          # REST API
│   ├── dmn/
│   │   └── DmnService.java                    # DMN engine wrapper
│   ├── model/                                  # Entities and DTOs
│   ├── repository/                             # JPA repositories
│   ├── workflow/
│   │   ├── OnboardingWorkflow.java            # Workflow interface
│   │   └── OnboardingWorkflowImpl.java        # Workflow logic
│   └── OnboardingApplication.java
│
└── resources/
    ├── application.yml                         # Configuration
    ├── dmn/
    │   └── discount-rules.dmn                 # DMN decision table
    └── static/
        └── index.html                          # Web UI
```

## DMN Service Implementation

```java
@Service
public class DmnService {

    private DmnEngine dmnEngine;
    private DmnDecision discountDecision;

    @PostConstruct
    public void init() {
        // Create DMN engine
        dmnEngine = DmnEngineConfiguration
            .createDefaultDmnEngineConfiguration()
            .buildEngine();

        // Load DMN files
        InputStream stream = new ClassPathResource("dmn/discount-rules.dmn")
            .getInputStream();
        discountDecision = dmnEngine.parseDecision("discount-decision", stream);
    }

    public BigDecimal calculateDiscount(String customerType,
                                       BigDecimal annualRevenue,
                                       Integer transactionVolume) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("customerType", customerType);
        variables.put("annualRevenue", annualRevenue.longValue());
        variables.put("transactionVolume", transactionVolume.longValue());

        DmnDecisionResult result = dmnEngine.evaluateDecision(
            discountDecision, variables);

        return BigDecimal.valueOf(
            result.getSingleResult().getEntry("discountPercentage"));
    }
}
```

## Key Differences from Other Approaches

### vs. Temporal Only

✅ Business rules are visual (DMN tables)
✅ Business users can modify rules without code changes
✅ Clear separation between orchestration and logic
❌ Additional component (DMN engine) to manage
❌ Slightly more complex architecture

### vs. Camunda Embedded

✅ Temporal's superior reliability and retry mechanisms
✅ Better support for long-running workflows
✅ Excellent testing framework
✅ Horizontal scalability
❌ Requires Temporal infrastructure
❌ Workflow logic not visual (still code)

## Configuration

### application.yml

```yaml
server:
  port: 8084

temporal:
  target: localhost:7234
  namespace: default
  task-queue: onboarding-dmn-queue

spring:
  datasource:
    url: jdbc:postgresql://localhost:5434/onboarding
    username: postgres
    password: postgres
```

## Workflow Execution Flow

1. **Start Workflow**: Temporal creates workflow instance
2. **Wait for Questionnaire**: Workflow awaits signal
3. **Calculate Discount**: Activity calls DMN service
4. **DMN Evaluation**: DMN engine evaluates rules
5. **Continue Workflow**: Temporal manages state
6. **Wait for Response**: Another signal await
7. **Process Response**: Business logic in workflow
8. **Complete**: Final activity execution

## Advantages of This Approach

✅ **Reliability**: Temporal's proven workflow engine
✅ **Visual Rules**: DMN for business logic
✅ **Flexibility**: Change rules without code deployment
✅ **Separation**: Clear boundaries between concerns
✅ **Testing**: Easy to test workflows and rules separately
✅ **Scalability**: Temporal's horizontal scaling
✅ **Versioning**: Automatic with Temporal
✅ **Maintainability**: Business rules in one place

## Disadvantages

❌ **Complexity**: Two technologies to learn
❌ **Infrastructure**: Temporal cluster required
❌ **Memory**: Highest memory usage (~1.6GB)
❌ **Operational Overhead**: More moving parts
❌ **Learning Curve**: Steep for both technologies

## Best Used For

- Complex workflows with frequently changing business rules
- Teams that want workflow reliability AND visual rules
- Systems where business users need to modify rules
- Long-running workflows with complex decision logic
- Organizations ready to invest in both technologies
- Scenarios requiring strong separation of concerns

## DMN Rules Testing

### Test DMN in Isolation

```java
@Test
public void testDmnDiscount() {
    BigDecimal discount = dmnService.calculateDiscount(
        "PREMIUM",
        BigDecimal.valueOf(2000000),
        1500
    );

    assertEquals(BigDecimal.valueOf(25), discount);
}
```

### Test in Workflow

```java
@Test
public void testWorkflowWithDmn() {
    TestWorkflowEnvironment testEnv = TestWorkflowEnvironment.newInstance();
    // Test workflow execution...
}
```

## Monitoring

### Temporal UI

- View workflow executions: http://localhost:8083
- See all activities including DMN calls
- Inspect workflow history
- Check activity parameters and results

### Application Logs

```bash
tail -f logs/application.log | grep DMN
```

Look for:
- "DMN engine initialized"
- "Evaluating discount decision"
- "DMN calculated discount: X%"

## Modifying Business Rules

### Option 1: Edit DMN XML Directly

```xml
<rule>
  <inputEntry>"PREMIUM"</inputEntry>
  <inputEntry>&gt; 2000000</inputEntry>  <!-- Changed threshold -->
  <inputEntry>&gt; 2000</inputEntry>     <!-- Changed threshold -->
  <outputEntry>30</outputEntry>          <!-- Increased discount -->
</rule>
```

### Option 2: Use Camunda Modeler

1. Download Camunda Modeler
2. Open `src/main/resources/dmn/discount-rules.dmn`
3. Edit rules visually
4. Save and restart application

## Troubleshooting

### DMN engine fails to initialize

```bash
# Check if DMN file exists
ls src/main/resources/dmn/discount-rules.dmn

# Check logs for parsing errors
grep "DMN" logs/application.log

# Validate DMN file in Camunda Modeler
```

### Workflow not calling DMN

```bash
# Check Temporal UI for activity execution
# Verify activity is registered
# Check for exceptions in activity logs
```

### Wrong discount calculated

```bash
# Check DMN rules match expected inputs
# Verify variable names are correct
# Test DMN in isolation
# Check rule order (first match wins)
```

## Performance Considerations

- **DMN Evaluation**: Very fast (< 1ms for simple rules)
- **Workflow Overhead**: Minimal for Temporal
- **Database**: PostgreSQL for projections only
- **Scalability**: Add more workers for higher throughput

## Best Practices

1. **Keep Rules Simple**: DMN works best for decision tables
2. **Version DMN Files**: Track changes in git
3. **Test Rules**: Unit test DMN service
4. **Monitor Evaluations**: Log DMN results
5. **Separate Concerns**: Workflow = orchestration, DMN = decisions
6. **Document Rules**: Add descriptions to DMN tables

## Migration Strategy

### From Temporal Only

1. Identify business rules in code
2. Extract to DMN tables
3. Create DMN service
4. Update activities to call DMN
5. Test both in parallel
6. Switch over

### From Camunda

1. Keep DMN files (already compatible!)
2. Translate BPMN to Temporal workflows
3. Add DMN service (reuse existing DMN)
4. Implement activities
5. Test end-to-end

## Next Steps

1. Open DMN file in **Camunda Modeler** to see decision table
2. Modify rules and test different scenarios
3. Add new DMN decisions for other business logic
4. Explore Temporal UI to see DMN activity calls
5. Compare logs with the other two implementations
6. Measure performance in your environment

## Resources

- [Temporal Documentation](https://docs.temporal.io/)
- [Temporal Java SDK](https://github.com/temporalio/sdk-java)
- [Camunda DMN Engine](https://docs.camunda.org/manual/7.21/user-guide/dmn-engine/)
- [DMN Specification](https://www.omg.org/dmn/)
- [Camunda Modeler](https://camunda.com/download/modeler/)

---

**Enjoy the best of both worlds with Temporal + DMN!** 🎯
