# Quote Assistant Chatbot - API Examples

This document provides REST API examples for testing the chatbot programmatically.

## Base URL
```
http://localhost:8080
```

## API Endpoints

### 1. Health Check
```bash
curl http://localhost:8080/v1/chat/health
```

**Response:**
```
Quote Assistant API is running
```

---

### 2. Complete Quote Flow

#### Step 1: Greeting
```bash
curl -X POST http://localhost:8080/v1/chat/ask \
  -H "Content-Type: application/json" \
  -d '{
    "sessionId": "test-session-001",
    "message": "Hello"
  }'
```

**Response:**
```json
{
  "reply": "Welcome to Quote Assistant! I'll help you generate a quote. Great! Which product are you interested in?",
  "buttons": [
    {"label": "Insurance", "value": "..."},
    {"label": "Loans", "value": "..."},
    {"label": "Credit Cards", "value": "..."}
  ],
  "state": "AWAITING_PRODUCT"
}
```

---

#### Step 2: Select Product
```bash
curl -X POST http://localhost:8080/v1/chat/ask \
  -H "Content-Type: application/json" \
  -d '{
    "sessionId": "test-session-001",
    "message": "Insurance"
  }'
```

**Response:**
```json
{
  "reply": "Great choice! You've selected Insurance. Perfect! Please select a customer.",
  "buttons": [
    {"label": "Amazon India", "value": "..."},
    {"label": "Rakuten Japan", "value": "..."}
  ],
  "state": "AWAITING_CUSTOMER"
}
```

---

#### Step 3: Select Customer
```bash
curl -X POST http://localhost:8080/v1/chat/ask \
  -H "Content-Type: application/json" \
  -d '{
    "sessionId": "test-session-001",
    "message": "Amazon India"
  }'
```

**Response:**
```json
{
  "reply": "Perfect! Customer: Amazon India. Excellent! Now, choose the opportunity.",
  "buttons": [
    {"label": "SD-WAN Deployment", "value": "..."},
    {"label": "Cloud Migration", "value": "..."}
  ],
  "state": "AWAITING_OPPORTUNITY"
}
```

---

#### Step 4: Select Opportunity
```bash
curl -X POST http://localhost:8080/v1/chat/ask \
  -H "Content-Type: application/json" \
  -d '{
    "sessionId": "test-session-001",
    "message": "Cloud Migration"
  }'
```

**Response:**
```json
{
  "reply": "Excellent! Opportunity: Cloud Migration. Good! Where will this project be located?",
  "buttons": [
    {"label": "Tokyo", "value": "..."},
    {"label": "Mumbai", "value": "..."}
  ],
  "state": "AWAITING_LOCATION"
}
```

---

#### Step 5: Select Location
```bash
curl -X POST http://localhost:8080/v1/chat/ask \
  -H "Content-Type: application/json" \
  -d '{
    "sessionId": "test-session-001",
    "message": "Mumbai"
  }'
```

**Response:**
```json
{
  "reply": "Good! Location: Mumbai. Almost there! Select a quote category.",
  "buttons": [
    {"label": "Standard", "value": "..."},
    {"label": "Premium", "value": "..."}
  ],
  "state": "AWAITING_CATEGORY"
}
```

---

#### Step 6: Select Category (Generate Quote)
```bash
curl -X POST http://localhost:8080/v1/chat/ask \
  -H "Content-Type: application/json" \
  -d '{
    "sessionId": "test-session-001",
    "message": "Premium"
  }'
```

**Response:**
```json
{
  "reply": "Fantastic! Category: Premium. Your quote is ready! You can download it now.",
  "buttons": [
    {"label": "Download Quote", "value": "/api/quotes/.../download"},
    {"label": "Restart", "value": "restart"}
  ],
  "state": "QUOTE_READY",
  "quoteId": "67a5b...",
  "downloadUrl": "/api/quotes/67a5b.../download"
}
```

---

### 3. Restart Flow
```bash
curl -X POST http://localhost:8080/v1/chat/ask \
  -H "Content-Type: application/json" \
  -d '{
    "sessionId": "test-session-001",
    "message": "restart"
  }'
```

**Response:**
```json
{
  "reply": "Let's start fresh! Welcome! Let's start creating your quote.",
  "buttons": [],
  "state": "GREETING"
}
```

---

### 4. AI Fallback Test
```bash
curl -X POST http://localhost:8080/v1/chat/ask \
  -H "Content-Type: application/json" \
  -d '{
    "sessionId": "test-session-002",
    "message": "What is this chatbot about?"
  }'
```

**Response:**
```json
{
  "reply": "I'm here to help you generate quotes for IT services. To get started, just say 'Hi' or 'Hello'!",
  "buttons": [],
  "state": "GREETING"
}
```

---

## PowerShell Examples (Windows)

### Complete Flow Script
```powershell
# Set session ID
$sessionId = "ps-test-001"

# Step 1: Greeting
$response1 = Invoke-RestMethod -Uri "http://localhost:8080/v1/chat/ask" `
  -Method Post `
  -ContentType "application/json" `
  -Body (@{sessionId=$sessionId; message="Hello"} | ConvertTo-Json)
Write-Host $response1.reply

# Step 2: Product
$response2 = Invoke-RestMethod -Uri "http://localhost:8080/v1/chat/ask" `
  -Method Post `
  -ContentType "application/json" `
  -Body (@{sessionId=$sessionId; message="Insurance"} | ConvertTo-Json)
Write-Host $response2.reply

# Step 3: Customer
$response3 = Invoke-RestMethod -Uri "http://localhost:8080/v1/chat/ask" `
  -Method Post `
  -ContentType "application/json" `
  -Body (@{sessionId=$sessionId; message="Amazon India"} | ConvertTo-Json)
Write-Host $response3.reply

# Step 4: Opportunity
$response4 = Invoke-RestMethod -Uri "http://localhost:8080/v1/chat/ask" `
  -Method Post `
  -ContentType "application/json" `
  -Body (@{sessionId=$sessionId; message="Cloud Migration"} | ConvertTo-Json)
Write-Host $response4.reply

# Step 5: Location
$response5 = Invoke-RestMethod -Uri "http://localhost:8080/v1/chat/ask" `
  -Method Post `
  -ContentType "application/json" `
  -Body (@{sessionId=$sessionId; message="Mumbai"} | ConvertTo-Json)
Write-Host $response5.reply

# Step 6: Category (Generate Quote)
$response6 = Invoke-RestMethod -Uri "http://localhost:8080/v1/chat/ask" `
  -Method Post `
  -ContentType "application/json" `
  -Body (@{sessionId=$sessionId; message="Premium"} | ConvertTo-Json)
Write-Host "Quote ID: $($response6.quoteId)"
Write-Host "Download URL: $($response6.downloadUrl)"
```

---

## Postman Collection

Import this JSON into Postman:

```json
{
  "info": {
    "name": "Quote Assistant API",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Health Check",
      "request": {
        "method": "GET",
        "header": [],
        "url": {
          "raw": "http://localhost:8080/v1/chat/health",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8080",
          "path": ["v1", "chat", "health"]
        }
      }
    },
    {
      "name": "1. Greeting",
      "request": {
        "method": "POST",
        "header": [{"key": "Content-Type", "value": "application/json"}],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"sessionId\": \"{{sessionId}}\",\n  \"message\": \"Hello\"\n}"
        },
        "url": {
          "raw": "http://localhost:8080/v1/chat/ask",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8080",
          "path": ["v1", "chat", "ask"]
        }
      }
    },
    {
      "name": "2. Select Product",
      "request": {
        "method": "POST",
        "header": [{"key": "Content-Type", "value": "application/json"}],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"sessionId\": \"{{sessionId}}\",\n  \"message\": \"Insurance\"\n}"
        },
        "url": {
          "raw": "http://localhost:8080/v1/chat/ask",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8080",
          "path": ["v1", "chat", "ask"]
        }
      }
    }
  ],
  "variable": [
    {
      "key": "sessionId",
      "value": "postman-test-001",
      "type": "string"
    }
  ]
}
```

---

## Testing Tips

1. **Use Unique Session IDs** for each test flow
2. **Follow the State Order** (cannot skip states)
3. **Case-Insensitive Input** works (e.g., "insurance" = "Insurance")
4. **AI Fallback** occurs when input doesn't match expected entities
5. **Restart Anytime** with "restart" or "reset" command

---

## Error Handling

### Missing Session ID
```json
{
  "reply": "Session ID is required."
}
```

### Empty Message
```json
{
  "reply": "Please provide a message."
}
```

### Server Error
```json
{
  "reply": "An error occurred processing your request. Please try again."
}
```

---

## Integration Examples

### JavaScript (Fetch API)
```javascript
async function sendMessage(sessionId, message) {
  const response = await fetch('http://localhost:8080/v1/chat/ask', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ sessionId, message })
  });
  return await response.json();
}

// Usage
const result = await sendMessage('js-test-001', 'Hello');
console.log(result.reply);
```

### Python (Requests)
```python
import requests

def send_message(session_id, message):
    url = 'http://localhost:8080/v1/chat/ask'
    data = {'sessionId': session_id, 'message': message}
    response = requests.post(url, json=data)
    return response.json()

# Usage
result = send_message('py-test-001', 'Hello')
print(result['reply'])
```

### Java (RestTemplate)
```java
RestTemplate restTemplate = new RestTemplate();
ChatRequest request = new ChatRequest("Hello", "java-test-001");
ChatResponse response = restTemplate.postForObject(
    "http://localhost:8080/v1/chat/ask",
    request,
    ChatResponse.class
);
System.out.println(response.getReply());
```

---

## Performance Testing

### Apache Bench
```bash
# Test 100 requests with 10 concurrent
ab -n 100 -c 10 -p greeting.json -T application/json \
  http://localhost:8080/v1/chat/ask
```

Where `greeting.json`:
```json
{"sessionId": "ab-test", "message": "Hello"}
```

---

## Monitoring Endpoints

Add Spring Boot Actuator for monitoring:

```properties
# In pom.xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

Then access:
- `http://localhost:8080/actuator/health`
- `http://localhost:8080/actuator/info`
- `http://localhost:8080/actuator/metrics`
