# Quote Assistant Chatbot - Quick Start Guide

## Prerequisites Check

Before starting, ensure you have:

- ✅ Java 21 installed (`java -version`)
- ✅ Maven 3.8+ installed (`mvn -version`)
- ✅ MongoDB running (local or cloud)
- ✅ OpenAI API key

## Step-by-Step Setup

### 1. Install MongoDB (Choose One Option)

#### Option A: Docker (Recommended for Development)
```bash
docker run -d -p 27017:27017 --name mongodb mongo:latest
```

#### Option B: Local Installation
- Download from: https://www.mongodb.com/try/download/community
- Follow installation instructions for your OS
- Start MongoDB service

#### Option C: MongoDB Atlas (Cloud)
- Create free account at: https://www.mongodb.com/cloud/atlas
- Create a cluster
- Get connection string
- Update `application.properties` with connection string

### 2. Configure Environment Variables

**Windows (PowerShell):**
```powershell
$env:OPENAI_API_KEY="sk-your-actual-api-key-here"
```

**Linux/Mac:**
```bash
export OPENAI_API_KEY="sk-your-actual-api-key-here"
```

### 3. Build the Project

```bash
cd quote-assistant
mvn clean install
```

### 4. Run the Application

```bash
mvn spring-boot:run
```

### 5. Access the Application

Open your browser and navigate to:
```
http://localhost:8080/chat-ui
```

## Quick Test Flow

1. **Start Conversation:**
   - Type: "Hi" or "Hello"

2. **Select Product:**
   - Click button or type: "Insurance"

3. **Select Customer:**
   - Click button or type: "Amazon India"

4. **Select Opportunity:**
   - Click button or type: "Cloud Migration"

5. **Select Location:**
   - Click button or type: "Mumbai"

6. **Select Category:**
   - Click button or type: "Premium"

7. **Quote Generated!**
   - Download link will appear

8. **Restart:**
   - Type: "restart" to begin again

## REST API Testing

You can also test the REST API using curl or Postman:

```bash
curl -X POST http://localhost:8080/v1/chat/ask \
  -H "Content-Type: application/json" \
  -d '{
    "sessionId": "test-session-123",
    "message": "Hello"
  }'
```

## Common Issues & Solutions

### Issue: MongoDB Connection Failed
**Solution:** Ensure MongoDB is running and connection string is correct

```bash
# Check if MongoDB is running
mongosh

# Or for Docker:
docker ps | grep mongodb
```

### Issue: OpenAI API Error
**Solution:** Verify your API key is set correctly

```bash
# Windows PowerShell
echo $env:OPENAI_API_KEY

# Linux/Mac
echo $OPENAI_API_KEY
```

### Issue: Port 8080 Already in Use
**Solution:** Change port in `application.properties`

```properties
server.port=8081
```

### Issue: Build Fails
**Solution:** Check Java version

```bash
java -version
# Should show version 21.x
```

## Running Tests

```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=ChatServiceTest

# Skip tests during build
mvn clean install -DskipTests
```

## Production Deployment

### 1. Build Production JAR

```bash
mvn clean package -DskipTests
```

### 2. Run Production JAR

```bash
java -jar target/quote-assistant-1.0.0.jar
```

### 3. Environment Variables for Production

```bash
export OPENAI_API_KEY="your-production-key"
export SPRING_DATA_MONGODB_URI="mongodb://production-host:27017/quote_assistant"
export APP_SEED_ENABLED=false
```

## Docker Deployment

### Create Dockerfile (in project root):

```dockerfile
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/quote-assistant-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Build and Run:

```bash
# Build JAR
mvn clean package

# Build Docker image
docker build -t quote-assistant:1.0 .

# Run container
docker run -d \
  -p 8080:8080 \
  -e OPENAI_API_KEY="your-key" \
  -e SPRING_DATA_MONGODB_URI="mongodb://host:27017/quote_assistant" \
  --name quote-assistant \
  quote-assistant:1.0
```

## Monitoring

### Health Check
```bash
curl http://localhost:8080/v1/chat/health
```

### View Logs
```bash
# If running with Maven
# Logs appear in console

# If running JAR
java -jar target/quote-assistant-1.0.0.jar > app.log 2>&1 &

# If running in Docker
docker logs -f quote-assistant
```

## Data Seeding

Data seeding is enabled by default. To disable:

```properties
# In application.properties
app.seed.enabled=false
```

Seed data files are located in:
- `src/main/resources/seed/products.json`
- `src/main/resources/seed/customers.json`
- `src/main/resources/seed/opportunities.json`
- `src/main/resources/seed/locations.json`
- `src/main/resources/seed/categories.json`

## Features Overview

✅ **State Machine Flow:** Deterministic multi-step conversation
✅ **AI Fallback:** Natural language responses for unmatched input
✅ **Button & Text Input:** Both click and type options work
✅ **Session Management:** Maintains conversation context
✅ **MongoDB Storage:** Persistent data storage
✅ **REST API:** Programmatic access available
✅ **Responsive UI:** Works on desktop and mobile
✅ **Data Seeding:** Pre-populated with sample data

## Next Steps

1. Customize seed data for your use case
2. Add authentication/authorization
3. Implement PDF quote generation
4. Set up email notifications
5. Deploy to production environment
6. Configure monitoring and alerts

## Support

For issues or questions:
- Check the main README.md
- Review application logs
- Verify all prerequisites are met
- Check MongoDB and OpenAI connectivity

## License

MIT License - See LICENSE file for details
