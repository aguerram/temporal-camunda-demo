# Camunda Embedded - Customer Onboarding

Camunda BPMN engine embedded in Spring Boot. Visual process modeling with BPMN diagrams and DMN decision tables.

## Architecture

```
Web UI ──► REST API ──► Camunda Engine (Embedded)
                              │
                              ├──► BPMN Process
                              ├──► DMN Decision Tables
                              └──► Service Delegates
                              │
                              ▼
                         PostgreSQL
                      (State + Events)
```

## Features

- **Visual Process Modeling**: BPMN 2.0 diagrams
- **Business Rule Tables**: DMN decision tables
- **User Tasks**: Built-in human task management
- **Service Tasks**: Java delegate classes
- **Message Events**: Waiting for external events
- **No External Infrastructure**: Embedded engine

## Technology Stack

- **Spring Boot 3.2.5**
- **Java 21**
- **Camunda BPM 7.21.0** (embedded)
- **PostgreSQL 15**
- **Lombok**
- **JPA/Hibernate**

## Prerequisites

- Docker Desktop running
- Java 21+ installed
- Maven installed
- Port available: 8082 (API), 5433 (PostgreSQL)

## Quick Start

### 1. Start Everything

```bash
./start.sh
```

This will:
1. Start Docker services (PostgreSQL only)
2. Wait 20 seconds for PostgreSQL to be ready
3. Build the application with Maven
4. Start the Spring Boot application (with embedded Camunda)

### 2. Access the Application

- **Web UI**: http://localhost:8082
- **API**: http://localhost:8082/api/onboarding
- **Camunda Admin**: http://localhost:8082/camunda/app (user: demo / demo)

### 3. Run Tests

```bash
# In another terminal
./test.sh
```

## Process Definition (BPMN)

The workflow is defined in `src/main/resources/onboarding-process.bpmn`:

```
Start Event
    │
    ▼
Send Questionnaire (Service Task)
    │
    ▼
Complete Questionnaire (User Task)
    │
    ▼
Calculate Offer (Business Rule Task → DMN)
    │
    ▼
Send Offer (Service Task)
    │
    ▼
Wait for Customer Response (Message Event)
    │
    ▼
Response Type? (Gateway)
    ├─► Accept → Generate Contract → End
    ├─► Reject → Notify Rejection → End
    └─► Counter → Review Counter Offer (User Task)
                      │
                      ▼
                  Decision? (Gateway)
                      ├─► Accept → Generate Contract → End
                      └─► Reject → Notify Rejection → End
```

## Business Rules (DMN)

The discount calculation is defined in `src/main/resources/discount-rules.dmn`:

| Customer Type | Annual Revenue | Transaction Volume | Discount % |
|--------------|----------------|-------------------|------------|
| "PREMIUM" | > 1000000 | > 1000 | 25 |
| "PREMIUM" | > 500000 | > 500 | 20 |
| "REGULAR" | - | > 1000 | 15 |
| - | - | - | 10 |

## Manual Testing

### Create Onboarding

```bash
curl -X POST http://localhost:8082/api/onboarding/start \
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
  "processInstanceId": "a1b2c3d4-...",
  "message": "Onboarding started successfully"
}
```

### Get Pending Tasks

```bash
curl http://localhost:8082/api/onboarding/tasks
```

### Complete Questionnaire Task

```bash
# Get task ID from the tasks endpoint
curl -X POST http://localhost:8082/api/onboarding/tasks/{taskId}/complete \
  -H "Content-Type: application/json" \
  -d '{
    "companySize": "LARGE",
    "annualRevenue": 2000000,
    "transactionVolume": 1500
  }'
```

### Send Customer Response

```bash
curl -X POST http://localhost:8082/api/onboarding/customer-response \
  -H "Content-Type: application/json" \
  -d '{
    "processInstanceId": "a1b2c3d4-...",
    "responseType": "ACCEPT"
  }'
```

### Complete Counter-Offer Review Task

```bash
curl -X POST http://localhost:8082/api/onboarding/tasks/{taskId}/complete \
  -H "Content-Type: application/json" \
  -d '{
    "salesDecision": "ACCEPT",
    "finalDiscount": 28
  }'
```

## Project Structure

```
src/main/
├── java/com/bank/onboarding/
│   ├── controller/
│   │   └── OnboardingController.java      # REST API
│   ├── delegate/
│   │   ├── SendQuestionnaireDelegate.java # Service task implementations
│   │   ├── SendOfferDelegate.java
│   │   ├── GenerateContractDelegate.java
│   │   └── NotifyRejectionDelegate.java
│   ├── model/                              # Entities and DTOs
│   ├── repository/                         # JPA repositories
│   └── OnboardingApplication.java
│
└── resources/
    ├── application.yml                     # Configuration
    ├── onboarding-process.bpmn            # BPMN process definition
    ├── discount-rules.dmn                  # DMN decision table
    └── static/
        └── index.html                      # Web UI
```

## Service Delegates

### Example: SendOfferDelegate

```java
@Component("sendOfferDelegate")
public class SendOfferDelegate implements JavaDelegate {

    private final OnboardingViewRepository viewRepository;

    public SendOfferDelegate(OnboardingViewRepository viewRepository) {
        this.viewRepository = viewRepository;
    }

    @Override
    public void execute(DelegateExecution execution) {
        String customerName = (String) execution.getVariable("customerName");
        Long discountPercentage = (Long) execution.getVariable("discountPercentage");

        // Business logic here...

        execution.setVariable("offerAmount", calculatedAmount);
    }
}
```

## User Tasks

User tasks appear in the tasks list and can be completed via:

1. **REST API**: `POST /api/onboarding/tasks/{taskId}/complete`
2. **Web UI**: Interactive forms
3. **Camunda Tasklist** (if enabled)

### Task Form Fields

Defined in BPMN with `camunda:formData`:

```xml
<camunda:formData>
    <camunda:formField id="companySize" label="Company Size" type="enum">
        <camunda:value id="SMALL" name="Small"/>
        <camunda:value id="MEDIUM" name="Medium"/>
        <camunda:value id="LARGE" name="Large"/>
    </camunda:formField>
    <camunda:formField id="annualRevenue" label="Annual Revenue" type="long"/>
</camunda:formData>
```

## Message Events

The process waits for customer response using a message event:

```xml
<bpmn:intermediateCatchEvent id="WaitForCustomerResponse">
    <bpmn:messageEventDefinition messageRef="Message_CustomerResponse"/>
</bpmn:intermediateCatchEvent>
```

Triggered via:
```java
runtimeService.createMessageCorrelation("CustomerResponse")
    .processInstanceId(processInstanceId)
    .setVariables(variables)
    .correlate();
```

## Configuration

### application.yml

```yaml
server:
  port: 8082

camunda:
  bpm:
    admin-user:
      id: demo
      password: demo
    authorization:
      enabled: false
    job-execution:
      enabled: true
    auto-deployment-enabled: true

spring:
  datasource:
    url: jdbc:postgresql://localhost:5433/onboarding
    username: postgres
    password: postgres
```

## Database Schema

Camunda creates its own tables automatically:
- `act_ru_*` - Runtime data
- `act_re_*` - Repository data
- `act_hi_*` - History data

Plus our custom tables:
- `onboarding_view` - Query projections
- `onboarding_events` - Audit trail

## Advantages of This Approach

✅ **Visual Modeling**: Business users can understand BPMN diagrams
✅ **Low Infrastructure**: No external orchestration engine
✅ **DMN Tables**: Business rules visible and maintainable
✅ **User Tasks**: Built-in task management
✅ **Lower Memory**: ~800MB total (no external engine)
✅ **Compliance**: Visual documentation for audits
✅ **Proven Technology**: Mature, battle-tested engine

## Disadvantages

❌ **BPMN Knowledge**: Team needs to learn BPMN/DMN
❌ **XML**: Process definitions in XML can be verbose
❌ **Retry Logic**: Manual implementation required
❌ **Scaling**: Limited by embedded nature
❌ **Testing**: Requires Camunda test framework

## Best Used For

- Workflows that need visual documentation
- Processes with human tasks and approvals
- Business-user-driven process changes
- Compliance and audit requirements
- Teams with BPMN/DMN experience
- Lower infrastructure overhead

## BPMN Modeling Tips

1. **Use Camunda Modeler** to edit BPMN/DMN files visually
2. **Service Tasks**: Use `delegateExpression` to reference Spring beans
3. **User Tasks**: Define form fields in the modeler
4. **Gateways**: Use exclusive gateways for decision points
5. **Variables**: Pass data between tasks using process variables

## DMN Modeling Tips

1. **Input Expressions**: Define input variables
2. **Output**: Name your output variable
3. **Hit Policy**: Use FIRST for rule order, UNIQUE for exclusive rules
4. **Rules**: Order matters - first matching rule wins
5. **Default Rule**: Add a catch-all rule at the end

## Troubleshooting

### Process not deploying

```bash
# Check BPMN file syntax
# Use Camunda Modeler to validate

# Check logs for deployment errors
tail -f logs/application.log | grep "deploy"
```

### DMN evaluation fails

```bash
# Verify input variable names match
# Check DMN file in Camunda Modeler
# Review logs for evaluation errors
```

### Tasks not appearing

```bash
# Check if process reached user task
# Query runtime service: GET /api/onboarding/tasks
# Review process instance state
```

## Web UI Features

- **Start Onboarding**: Create new process instances
- **Pending Tasks**: View and complete user tasks
- **Customer Response**: Send messages to processes
- **Active Onboardings**: List all process instances
- **Auto-refresh**: Updates every 5 seconds

## Next Steps

1. Open BPMN file in **Camunda Modeler** to see visual diagram
2. Modify DMN rules and test discount calculation
3. Add new service tasks for additional functionality
4. Experiment with parallel gateways
5. Compare with the other two implementations

## Resources

- [Camunda Documentation](https://docs.camunda.org/manual/7.21/)
- [BPMN 2.0 Tutorial](https://camunda.com/bpmn/)
- [DMN Tutorial](https://camunda.com/dmn/)
- [Camunda Modeler](https://camunda.com/download/modeler/)
- [Spring Boot Integration](https://docs.camunda.org/manual/7.21/user-guide/spring-boot-integration/)

---

**Enjoy visual workflow modeling with Camunda!** 📊
