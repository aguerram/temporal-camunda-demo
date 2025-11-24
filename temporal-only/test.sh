#!/bin/bash

echo "=========================================="
echo "Testing Temporal-Only Onboarding System"
echo "=========================================="

API_BASE="http://localhost:8080/api/onboarding"

# Function to check HTTP status
check_status() {
    if [ $1 -eq 200 ] || [ $1 -eq 201 ]; then
        echo "✓ PASS"
        return 0
    else
        echo "✗ FAIL (HTTP $1)"
        return 1
    fi
}

# Wait for application to be ready
echo -n "Waiting for application to be ready..."
for i in {1..30}; do
    if curl -s -o /dev/null -w "%{http_code}" $API_BASE/list | grep -q "200"; then
        echo " Ready!"
        break
    fi
    echo -n "."
    sleep 2
done

echo ""
echo "Test 1: Create onboarding for Premium customer"
echo "-----------------------------------------------"
RESPONSE=$(curl -s -w "\n%{http_code}" -X POST $API_BASE/start \
  -H "Content-Type: application/json" \
  -d '{"customerName":"Acme Corp","customerType":"PREMIUM","salesPersonId":"sales1"}')

HTTP_CODE=$(echo "$RESPONSE" | tail -n 1)
BODY=$(echo "$RESPONSE" | head -n -1)
WORKFLOW_ID_1=$(echo "$BODY" | grep -o '"workflowId":"[^"]*"' | cut -d'"' -f4)

echo "Response: $BODY"
echo -n "Status: "
check_status $HTTP_CODE
echo "Workflow ID: $WORKFLOW_ID_1"
echo ""

sleep 2

echo "Test 2: Create onboarding for Regular customer"
echo "-----------------------------------------------"
RESPONSE=$(curl -s -w "\n%{http_code}" -X POST $API_BASE/start \
  -H "Content-Type: application/json" \
  -d '{"customerName":"Tech Startup","customerType":"REGULAR","salesPersonId":"sales2"}')

HTTP_CODE=$(echo "$RESPONSE" | tail -n 1)
BODY=$(echo "$RESPONSE" | head -n -1)
WORKFLOW_ID_2=$(echo "$BODY" | grep -o '"workflowId":"[^"]*"' | cut -d'"' -f4)

echo "Response: $BODY"
echo -n "Status: "
check_status $HTTP_CODE
echo "Workflow ID: $WORKFLOW_ID_2"
echo ""

sleep 2

echo "Test 3: Submit questionnaire for Premium customer"
echo "--------------------------------------------------"
RESPONSE=$(curl -s -w "\n%{http_code}" -X POST $API_BASE/$WORKFLOW_ID_1/questionnaire \
  -H "Content-Type: application/json" \
  -d '{"companySize":"LARGE","annualRevenue":2000000,"transactionVolume":1500}')

HTTP_CODE=$(echo "$RESPONSE" | tail -n 1)
BODY=$(echo "$RESPONSE" | head -n -1)

echo "Response: $BODY"
echo -n "Status: "
check_status $HTTP_CODE
echo ""

sleep 3

echo "Test 4: Submit questionnaire for Regular customer"
echo "--------------------------------------------------"
RESPONSE=$(curl -s -w "\n%{http_code}" -X POST $API_BASE/$WORKFLOW_ID_2/questionnaire \
  -H "Content-Type: application/json" \
  -d '{"companySize":"SMALL","annualRevenue":500000,"transactionVolume":800}')

HTTP_CODE=$(echo "$RESPONSE" | tail -n 1)
BODY=$(echo "$RESPONSE" | head -n -1)

echo "Response: $BODY"
echo -n "Status: "
check_status $HTTP_CODE
echo ""

sleep 3

echo "Test 5: Customer accepts offer (Premium)"
echo "-----------------------------------------"
RESPONSE=$(curl -s -w "\n%{http_code}" -X POST $API_BASE/$WORKFLOW_ID_1/customer-response \
  -H "Content-Type: application/json" \
  -d '{"responseType":"ACCEPT"}')

HTTP_CODE=$(echo "$RESPONSE" | tail -n 1)
BODY=$(echo "$RESPONSE" | head -n -1)

echo "Response: $BODY"
echo -n "Status: "
check_status $HTTP_CODE
echo ""

sleep 2

echo "Test 6: Customer makes counter offer (Regular)"
echo "-----------------------------------------------"
RESPONSE=$(curl -s -w "\n%{http_code}" -X POST $API_BASE/$WORKFLOW_ID_2/customer-response \
  -H "Content-Type: application/json" \
  -d '{"responseType":"COUNTER_OFFER","requestedDiscount":20}')

HTTP_CODE=$(echo "$RESPONSE" | tail -n 1)
BODY=$(echo "$RESPONSE" | head -n -1)

echo "Response: $BODY"
echo -n "Status: "
check_status $HTTP_CODE
echo ""

sleep 2

echo "Test 7: Sales accepts counter offer"
echo "------------------------------------"
RESPONSE=$(curl -s -w "\n%{http_code}" -X POST $API_BASE/$WORKFLOW_ID_2/sales-decision \
  -H "Content-Type: application/json" \
  -d '{"decision":"ACCEPT","finalDiscount":18}')

HTTP_CODE=$(echo "$RESPONSE" | tail -n 1)
BODY=$(echo "$RESPONSE" | head -n -1)

echo "Response: $BODY"
echo -n "Status: "
check_status $HTTP_CODE
echo ""

sleep 2

echo "Test 8: List all onboardings"
echo "-----------------------------"
RESPONSE=$(curl -s -w "\n%{http_code}" $API_BASE/list)

HTTP_CODE=$(echo "$RESPONSE" | tail -n 1)
BODY=$(echo "$RESPONSE" | head -n -1)

echo "Response: $BODY"
echo -n "Status: "
check_status $HTTP_CODE
echo ""

sleep 2

echo "Test 9: Get specific onboarding details"
echo "----------------------------------------"
RESPONSE=$(curl -s -w "\n%{http_code}" $API_BASE/$WORKFLOW_ID_1)

HTTP_CODE=$(echo "$RESPONSE" | tail -n 1)
BODY=$(echo "$RESPONSE" | head -n -1)

echo "Response: $BODY"
echo -n "Status: "
check_status $HTTP_CODE
echo ""

echo "=========================================="
echo "Test Summary"
echo "=========================================="
echo "All tests completed!"
echo "Check Temporal UI at: http://localhost:8081"
echo "Check Web UI at: http://localhost:8080"
echo "=========================================="
