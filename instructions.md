```markdown
# Onboarding Workflow Comparison Project

This project demonstrates three approaches to building a customer onboarding workflow system:
1. **Temporal Only** - Pure Temporal workflows with Java/Spring Boot
2. **Camunda Embedded** - Camunda BPMN engine embedded in Spring Boot
3. **Temporal + DMN** - Temporal workflows with Camunda DMN for business rules

Each implementation includes:
- Backend API (Spring Boot)
- Simple Web UI (HTML/CSS/JS)
- Docker Compose for required services
- Database for query/reporting
- Working examples with questionnaires, offers, and counter-offers

---

## Prerequisites

Before you start, ensure you have:
- Docker Desktop installed and running
- Java 21+ installed (`java -version`)
- Maven installed (`mvn -version`)
- Git installed
- At least 8GB RAM available for Docker

---

## Project Structure

Ask Claude to create this structure:

```
onboarding-comparison/
├── temporal-only/
│   ├── docker-compose.yml
│   ├── pom.xml
│   ├── src/
│   │   └── main/
│   │       ├── java/com/bank/onboarding/
│   │       │   ├── OnboardingApplication.java
│   │       │   ├── config/
│   │       │   ├── controller/
│   │       │   ├── workflow/
│   │       │   ├── activity/
│   │       │   ├── model/
│   │       │   └── repository/
│   │       └── resources/
│   │           ├── application.yml
│   │           └── static/
│   │               └── index.html
│   └── README.md
│
├── camunda-embedded/
│   ├── docker-compose.yml
│   ├── pom.xml
│   ├── src/
│   │   └── main/
│   │       ├── java/com/bank/onboarding/
│   │       │   ├── OnboardingApplication.java
│   │       │   ├── config/
│   │       │   ├── controller/
│   │       │   ├── delegate/
│   │       │   ├── model/
│   │       │   └── repository/
│   │       └── resources/
│   │           ├── application.yml
│   │           ├── onboarding-process.bpmn
│   │           ├── discount-rules.dmn
│   │           └── static/
│   │               └── index.html
│   └── README.md
│
├── temporal-dmn/
│   ├── docker-compose.yml
│   ├── pom.xml
│   ├── src/
│   │   └── main/
│   │       ├── java/com/bank/onboarding/
│   │       │   ├── OnboardingApplication.java
│   │       │   ├── config/
│   │       │   ├── controller/
│   │       │   ├── workflow/
│   │       │   ├── activity/
│   │       │   ├── dmn/
│   │       │   ├── model/
│   │       │   └── repository/
│   │       └── resources/
│   │           ├── application.yml
│   │           ├── discount-rules.dmn
│   │           └── static/
│   │               └── index.html
│   └── README.md
│
└── COMPARISON.md
```

---

## Instructions for Claude

Copy and paste these instructions to Claude Code (in your terminal):

### Step 1: Setup Temporal-Only Implementation

```
Create a Spring Boot project for customer onboarding using Temporal workflow engine.

Requirements:
1. Create maven project with Spring Boot 3.2.x and Java 21
2. Dependencies needed:
   - spring-boot-starter-web
   - spring-boot-starter-data-jpa
   - postgresql driver
   - temporal-sdk version 1.24.1
   - lombok
   - jackson

3. Docker Compose file must include:
   - Temporal server (temporalio/auto-setup:1.24.1)
   - Temporal UI (temporalio/ui:2.28.0) on port 8081
   - PostgreSQL 15 on port 5432
   - Expose Temporal gRPC on port 7233

4. Implement this workflow:
   - Start onboarding (creates workflow)
   - Sales team submits questionnaire (signal method)
   - Calculate offer based on answers (activity)
   - Send offer to customer (activity)
   - Wait for customer response with 30-day timeout (signal method)
   - Handle counter-offers (can loop up to 3 times)
   - Generate contract (activity)

5. Database schema:
   - onboarding_view table with: workflow_id, customer_id, customer_name, sales_person_id, status, offer_amount, created_at, updated_at
   - onboarding_events table for audit trail

6. REST API endpoints:
   POST /api/onboarding/start - Start new onboarding
   POST /api/onboarding/{workflowId}/questionnaire - Submit answers
   POST /api/onboarding/{workflowId}/customer-response - Customer accepts/rejects/counter-offers
   POST /api/onboarding/{workflowId}/sales-decision - Sales accepts/rejects counter-offer
   GET /api/onboarding/list - List all onboardings
   GET /api/onboarding/{workflowId} - Get details

7. Simple HTML UI at src/main/resources/static/index.html with:
   - Form to start onboarding (customer name, type: regular/premium)
   - Table showing all in-progress onboardings
   - Buttons to submit questionnaire, respond as customer, sales decision
   - Status display for each onboarding
   - Use vanilla JavaScript, no frameworks
   - Simple CSS, clean layout

8. Application must:
   - Start Temporal worker on startup
   - Connect to PostgreSQL for projections
   - Emit events from workflow to update database
   - Log all actions to console

9. Configure application.yml with:
   - Server port 8080
   - PostgreSQL connection
   - Temporal connection to localhost:7233

10. Create startup script: start.sh that:
    - Runs docker compose up -d
    - Waits 30 seconds for Temporal to be ready
    - Runs mvn clean package
    - Runs java -jar target/*.jar

11. Create test script: test.sh that runs these curl commands:
    - Create onboarding
    - Submit questionnaire
    - Submit customer response (accept)
    - List all onboardings
    - Verify database has records

All files must use NO Autowired annotations - use constructor injection only.
Use record classes for DTOs where possible.
Include detailed logging at INFO level.
```

### Step 2: Setup Camunda Embedded Implementation

```
Create a Spring Boot project for customer onboarding using embedded Camunda 7.21 engine.

Requirements:
1. Create maven project with Spring Boot 3.2.x and Java 21
2. Dependencies needed:
   - spring-boot-starter-web
   - spring-boot-starter-data-jpa
   - postgresql driver
   - camunda-bpm-spring-boot-starter version 7.21.0
   - lombok
   - jackson

3. Docker Compose file must include:
   - PostgreSQL 15 on port 5433 (different from temporal project)
   - No Camunda containers (using embedded engine)

4. Create BPMN process file (onboarding-process.bpmn):
   - Start event
   - Service task: Send questionnaire
   - User task: Sales complete questionnaire (form fields: companySize, annualRevenue, transactionVolume)
   - Business rule task: Calculate offer (calls DMN)
   - Service task: Send offer to customer
   - Message receive: Wait for customer response
   - Exclusive gateway: Response type (accept/reject/counter)
   - User task: Sales review counter-offer (if counter path)
   - Service task: Generate contract (if accept path)
   - End events

5. Create DMN file (discount-rules.dmn):
   Decision table with inputs: customerType, annualRevenue, transactionVolume
   Output: discountPercentage
   Rules:
   - Premium + revenue>1M + transactions>1000 = 25%
   - Premium + revenue>500K + transactions>500 = 20%
   - Regular + transactions>1000 = 15%
   - Default = 10%

6. Database schema: Same as temporal project

7. REST API endpoints:
   POST /api/onboarding/start - Start process instance
   GET /api/onboarding/tasks - Get user tasks for sales team
   POST /api/onboarding/tasks/{taskId}/complete - Complete user task
   POST /api/onboarding/customer-response - Send message to process
   GET /api/onboarding/list - List all process instances
   GET /api/onboarding/{processId} - Get process details

8. Simple HTML UI at src/main/resources/static/index.html with:
   - Form to start onboarding
   - Table showing all in-progress onboardings
   - Table showing pending tasks
   - Forms to complete tasks (questionnaire, sales decision)
   - Button to send customer response
   - Status display
   - Use vanilla JavaScript
   - Simple CSS, clean layout

9. Application must:
   - Auto-deploy BPMN and DMN files on startup
   - Save process events to database for queries
   - Implement JavaDelegate classes for service tasks
   - Log all process steps to console

10. Configure application.yml with:
    - Server port 8082
    - PostgreSQL connection
    - Camunda admin user: demo/demo
    - Camunda REST API enabled
    - Disable Camunda webapps (we use custom UI)

11. Create startup script: start.sh (same pattern as temporal)

12. Create test script: test.sh with curl commands

Use constructor injection only, no Autowired.
Include detailed logging.
```

### Step 3: Setup Temporal + DMN Implementation

```
Create a Spring Boot project combining Temporal workflows with Camunda DMN engine for business rules.

Requirements:
1. Create maven project with Spring Boot 3.2.x and Java 21
2. Dependencies needed:
   - spring-boot-starter-web
   - spring-boot-starter-data-jpa
   - postgresql driver
   - temporal-sdk version 1.24.1
   - camunda-engine-dmn version 7.21.0 (DMN engine only, no full Camunda)
   - lombok
   - jackson

3. Docker Compose file must include:
   - Temporal server (same as temporal-only)
   - Temporal UI on port 8083
   - PostgreSQL 15 on port 5434
   - Expose Temporal gRPC on port 7234

4. Create DMN files:
   - discount-rules.dmn (same as Camunda example)
   - questionnaire-rules.dmn (determines which questions to ask based on customer type)

5. Implement workflow (same as temporal-only) BUT:
   - Use DMN activity to determine questionnaire questions
   - Use DMN activity to calculate offer discount
   - Keep workflow orchestration in Temporal
   - Keep business rules in DMN

6. DMNService class that:
   - Initializes Camunda DMN engine
   - Evaluates DMN decisions
   - Returns results to activities

7. Database schema: Same as previous projects

8. REST API endpoints: Same as temporal-only

9. Simple HTML UI: Same as temporal-only but on port 8084

10. Application must:
    - Start Temporal worker
    - Initialize DMN engine with decision files
    - Connect to PostgreSQL
    - Log DMN evaluations

11. Configure application.yml with:
    - Server port 8084
    - PostgreSQL connection
    - Temporal connection to localhost:7234

12. Create startup and test scripts

Use constructor injection only.
Show DMN evaluation results in logs.
```

### Step 4: Create Comparison Document

```
Create a detailed COMPARISON.md file at the root of the project with:

1. Architecture diagrams (ASCII art) showing:
   - Temporal-only flow
   - Camunda embedded flow
   - Temporal + DMN flow

2. Comparison table with columns:
   - Feature
   - Temporal Only
   - Camunda Embedded
   - Temporal + DMN
   
   Rows for:
   - Setup complexity
   - Memory usage (measured)
   - Learning curve
   - Business rules management
   - Visual process design
   - Long-running workflows
   - Human task management
   - Retry handling
   - Timeout handling
   - Query capabilities
   - Monitoring UI
   - When to use

3. Code comparison showing same feature (calculate discount) in all three approaches

4. Performance test results:
   - Time to start 100 onboarding processes
   - Memory usage under load
   - Database size after 1000 processes

5. Recommendations section:
   - When to choose Temporal
   - When to choose Camunda
   - When to choose hybrid approach

6. Real screenshots or curl output examples from testing

Include actual measurements, not estimates.
```

### Step 5: Testing Instructions

```
For each implementation, create a comprehensive test.sh script that:

1. Waits for services to be healthy
2. Creates 5 onboarding processes with different customer types
3. Completes questionnaires for 3 of them
4. Sends customer responses (1 accept, 1 reject, 1 counter-offer)
5. Handles the counter-offer flow
6. Lists all onboardings and verifies status
7. Queries database and shows counts
8. Prints summary report

Each test should:
- Use curl with -v for verbose output
- Show request and response
- Verify HTTP status codes
- Parse JSON responses
- Print clear test results (PASS/FAIL)
- Run in under 2 minutes total

Create master test script: test-all.sh that:
- Runs temporal-only tests
- Runs camunda-embedded tests
- Runs temporal-dmn tests
- Generates comparison metrics
- Creates RESULTS.md with findings
```

---

## Running the Demos

### Temporal-Only

```bash
cd temporal-only
./start.sh
# Wait for "Application started" message
# Open browser: http://localhost:8080
# Temporal UI: http://localhost:8081
./test.sh
```

### Camunda Embedded

```bash
cd camunda-embedded
./start.sh
# Wait for "Application started" message
# Open browser: http://localhost:8082
./test.sh
```

### Temporal + DMN

```bash
cd temporal-dmn
./start.sh
# Wait for "Application started" message
# Open browser: http://localhost:8084
# Temporal UI: http://localhost:8083
./test.sh
```

---

## Manual Testing Scenarios

### Scenario 1: Happy Path (Customer Accepts)

```bash
# Start onboarding
curl -X POST http://localhost:8080/api/onboarding/start \
  -H "Content-Type: application/json" \
  -d '{"customerName":"Acme Corp","customerType":"PREMIUM","salesPersonId":"sales1"}'
# Note the workflowId from response

# Submit questionnaire
curl -X POST http://localhost:8080/api/onboarding/{workflowId}/questionnaire \
  -H "Content-Type: application/json" \
  -d '{"companySize":"LARGE","annualRevenue":2000000,"transactionVolume":1500}'

# Customer accepts
curl -X POST http://localhost:8080/api/onboarding/{workflowId}/customer-response \
  -H "Content-Type: application/json" \
  -d '{"responseType":"ACCEPT"}'

# Check status
curl http://localhost:8080/api/onboarding/{workflowId}
```

### Scenario 2: Counter-Offer Flow

```bash
# Start and submit questionnaire (same as above)

# Customer counter-offers
curl -X POST http://localhost:8080/api/onboarding/{workflowId}/customer-response \
  -H "Content-Type: application/json" \
  -d '{"responseType":"COUNTER_OFFER","requestedDiscount":30}'

# Sales accepts counter-offer
curl -X POST http://localhost:8080/api/onboarding/{workflowId}/sales-decision \
  -H "Content-Type: application/json" \
  -d '{"decision":"ACCEPT","finalDiscount":28}'

# Check final status
curl http://localhost:8080/api/onboarding/{workflowId}
```

### Scenario 3: Timeout Test

```bash
# In each implementation, there's a special test endpoint:
curl -X POST http://localhost:8080/api/onboarding/start-with-short-timeout \
  -H "Content-Type: application/json" \
  -d '{"customerName":"Test Timeout","customerType":"REGULAR","salesPersonId":"sales1"}'

# Wait 35 seconds (timeout is 30 seconds)
sleep 35

# Check status - should show TIMEOUT
curl http://localhost:8080/api/onboarding/{workflowId}
```

---

## Verification Checklist

After Claude creates everything, verify:

### For Each Implementation:

- [ ] `docker compose up` starts without errors
- [ ] Application starts and prints "Application started on port XXXX"
- [ ] Can access UI in browser
- [ ] Can create new onboarding via UI
- [ ] Can see onboarding in list
- [ ] Can submit questionnaire
- [ ] Can respond as customer
- [ ] Database contains records (check with: `docker exec -it <postgres_container> psql -U postgres -d onboarding -c "SELECT * FROM onboarding_view;"`)
- [ ] `./test.sh` runs successfully
- [ ] All curl commands return 200 or 201
- [ ] Logs show workflow/process progression

### Temporal-Specific:

- [ ] Temporal UI accessible at http://localhost:8081
- [ ] Can see workflows in Temporal UI
- [ ] Workflow history shows all steps
- [ ] Can restart application and workflow continues

### Camunda-Specific:

- [ ] BPMN file loads successfully
- [ ] DMN file loads successfully
- [ ] Can see process definition in logs
- [ ] Tasks appear in pending tasks list

### Temporal + DMN Specific:

- [ ] DMN engine initializes
- [ ] DMN evaluations appear in logs
- [ ] Discount calculations use DMN
- [ ] Temporal workflow shows DMN activities

---

## Troubleshooting

### Services won't start:
```bash
# Check if ports are already in use
lsof -i :8080
lsof -i :8081
lsof -i :8082

# Kill conflicting processes or change ports in application.yml
```

### Application won't connect to Temporal:
```bash
# Verify Temporal is running
docker ps | grep temporal

# Check Temporal logs
docker logs <temporal_container_id>

# Test connection
telnet localhost 7233
```

### Database connection fails:
```bash
# Check PostgreSQL is running
docker ps | grep postgres

# Test connection
docker exec -it <postgres_container> psql -U postgres

# Check credentials in application.yml match docker-compose.yml
```

### Application crashes on startup:
```bash
# Check logs
tail -f logs/application.log

# Check Java version
java -version  # Must be 21+

# Check Maven build
mvn clean package -X  # -X for debug output
```

---

## Expected Results

After running all three implementations and test scripts, you should see:

1. **Temporal-Only**:
   - Fastest to change business logic (just code)
   - Excellent retry/timeout handling out of box
   - Best developer experience
   - Temporal UI shows detailed workflow history
   - Memory: ~1.5GB total (Temporal server + app)

2. **Camunda Embedded**:
   - Visual BPMN process diagram
   - DMN decision tables for business rules
   - Good for stakeholder communication
   - Built-in task management
   - Memory: ~800MB (just app + DB)

3. **Temporal + DMN**:
   - Best of both worlds
   - Workflow orchestration in code
   - Business rules in visual DMN
   - Flexible and maintainable
   - Memory: ~1.6GB (Temporal + app)

All three implementations will complete the same test scenarios successfully.

---

## Project Completion Criteria

The project is complete when:

1. All three implementations start without errors
2. All test scripts pass (exit code 0)
3. COMPARISON.md contains actual measurements
4. Can run full onboarding flow manually via curl
5. UI works in browser for all three
6. Database contains correct records
7. README files are complete for each implementation
8. Can demo to stakeholders in under 10 minutes

---

## Next Steps After Demo

Based on the comparison results, choose the approach that fits your needs:

- **Choose Temporal-Only** if: Development speed is priority, team knows Java well, business rules change frequently
- **Choose Camunda Embedded** if: Business users need to see/understand process, compliance/audit is critical, rules are relatively stable
- **Choose Temporal + DMN** if: You want flexibility in workflow + visual business rules, team can handle complexity, long-term maintainability is key

Remember: Start simple. You can always migrate later. The database projection pattern works with all approaches.

---

## Support

If Claude gets confused or stuck:

1. Ask it to read this README again
2. Ask it to show you the current project structure
3. Ask it to fix one implementation at a time
4. Provide specific error messages
5. Ask it to verify prerequisites (Java version, Docker running, etc.)

Good luck! 🚀
```

---

**Note**: Save this as `INSTRUCTIONS.md` and give it to Claude Code. It should be able to create all three implementations, test them, and generate the comparison report without any intervention from you.