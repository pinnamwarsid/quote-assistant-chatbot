# Quote Assistant Chatbot

A production-quality conversational AI chatbot for IT services quote generation, built with Spring Boot 3.x, MongoDB, and Spring AI.

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                     Presentation Layer                       │
│  ┌──────────────────┐         ┌─────────────────────────┐  │
│  │  ChatMvcController│         │  ChatRestController     │  │
│  │  (/chat-ui)      │         │  (/v1/chat/ask)        │  │
│  └──────────────────┘         └─────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                            │
┌─────────────────────────────────────────────────────────────┐
│                    Application Layer                         │
│  ┌────────────────────────────────────────────────────────┐ │
│  │              ChatService (Orchestration)               │ │
│  │  • State Machine Logic (QuoteState enum)              │ │
│  │  • Input Matching (Commands, Entities, Buttons)       │ │
│  │  • AI Fallback for Unmatched Input                    │ │
│  └────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
                            │
┌─────────────────────────────────────────────────────────────┐
│                      Domain Layer                            │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐     │
│  │   Product    │  │   Customer   │  │ Opportunity  │     │
│  │   Location   │  │   Category   │  │    Quote     │     │
│  └──────────────┘  └──────────────┘  └──────────────┘     │
│                                                              │
│  Repositories: ProductRepository, CustomerRepository, etc.  │
└─────────────────────────────────────────────────────────────┘
                            │
┌─────────────────────────────────────────────────────────────┐
│                   Integration Layer                          │
│  ┌────────────────────────────────────────────────────────┐ │
│  │         OpenAIClient (Spring AI Wrapper)               │ │
│  │  • Conversational Fallback for Unmatched Input        │ │
│  │  • System Prompt Configuration                        │ │
│  └────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
```

## State Machine Flow

```
GREETING → AWAITING_PRODUCT → AWAITING_CUSTOMER → AWAITING_OPPORTUNITY 
→ AWAITING_LOCATION → AWAITING_CATEGORY → QUOTE_READY → RESTART
```

| State | Purpose | Expected Input | Actions |
|-------|---------|----------------|---------|
| GREETING | Initial welcome | "Hi", "Hello", etc. | Display product options |
| AWAITING_PRODUCT | Product selection | Product name/ID | Display customer options |
| AWAITING_CUSTOMER | Customer selection | Customer name/ID | Display opportunity options |
| AWAITING_OPPORTUNITY | Opportunity selection | Opportunity name/ID | Display location options |
| AWAITING_LOCATION | Location selection | Location name/ID | Display category options |
| AWAITING_CATEGORY | Category selection | Category name/ID | Generate quote |
| QUOTE_READY | Quote generated | "Download" | Provide download link |
| RESTART | Reset flow | "restart", "reset" | Return to GREETING |

## Technology Stack

- **Java 21** - Latest LTS Java version
- **Spring Boot 3.2.0** - Application framework
- **Spring Data MongoDB** - Database persistence
- **Spring AI (OpenAI)** - Conversational AI integration
- **Thymeleaf** - Server-side templating
- **Maven** - Build tool
- **JUnit 5** - Testing framework
- **Testcontainers** - Integration testing with MongoDB

## Prerequisites

- Java 21 or higher
- Maven 3.8+
- MongoDB 6.0+ (or Docker for local development)
- OpenAI API Key (or Azure OpenAI credentials)

## Setup Instructions

### 1. Clone the Repository

```bash
git clone <repository-url>
cd quote-assistant
```

### 2. Configure MongoDB

**Option A: Local MongoDB**
```bash
# Install and start MongoDB
mongod --dbpath /path/to/data
```

**Option B: Docker**
```bash
docker run -d -p 27017:27017 --name mongodb mongo:latest
```

**Option C: MongoDB Atlas (Cloud)**
- Create a free cluster at [MongoDB Atlas](https://www.mongodb.com/cloud/atlas)
- Get your connection string

### 3. Configure Application Properties

Create `src/main/resources/application.properties` (or use environment variables):

```properties
# MongoDB Configuration
spring.data.mongodb.uri=mongodb://localhost:27017/quote_assistant
# For MongoDB Atlas: spring.data.mongodb.uri=mongodb+srv://user:pass@cluster.mongodb.net/quote_assistant

# OpenAI Configuration
spring.ai.openai.api-key=${OPENAI_API_KEY}
spring.ai.openai.chat.options.model=gpt-3.5-turbo
spring.ai.openai.chat.options.temperature=0.7

# Data Seeding
app.seed.enabled=true

# Server Configuration
server.port=8080
```

### 4. Set Environment Variables

**Windows (PowerShell):**
```powershell
$env:OPENAI_API_KEY="your-api-key-here"
```

**Linux/Mac:**
```bash
export OPENAI_API_KEY="your-api-key-here"
```

### 5. Build the Project

```bash
mvn clean install
```

### 6. Run the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## Usage

### Web UI (Recommended)
1. Navigate to `http://localhost:8080/chat-ui`
2. Start with a greeting: "Hi" or "Hello"
3. Follow the guided flow by clicking buttons or typing entity names
4. Complete the flow to generate a quote

### REST API
**Endpoint:** `POST /v1/chat/ask`

**Request:**
```json
{
  "message": "Hello",
  "sessionId": "unique-session-id"
}
```

**Response:**
```json
{
  "reply": "Welcome to Quote Assistant! Let's get started...",
  "buttons": [
    {"label": "Insurance", "value": "insurance"},
    {"label": "Loans", "value": "loans"},
    {"label": "Credit Cards", "value": "credit_cards"}
  ],
  "state": "AWAITING_PRODUCT"
}
```

## Key Features

### 1. Deterministic Input Handling
The chatbot processes user input in this order:
1. **Command matching** (e.g., "restart", "reset")
2. **Entity/button matching** (based on current state)
3. **AI fallback** (conversational response without state change)

### 2. Session Management
- Sessions stored in-memory (extendable to Redis/database)
- Each session maintains conversation history and current state

### 3. Data Seeding
- Automatic seed data loading on startup
- Configurable via `app.seed.enabled` property
- JSON files in `src/main/resources/seed/`

### 4. AI Integration
- Spring AI with OpenAI GPT-3.5-turbo
- Custom system prompt for professional, concise responses
- Fallback only when input doesn't match expected entities

## Project Structure

```
src/
├── main/
│   ├── java/com/example/quoteassistant/
│   │   ├── QuoteAssistantApplication.java
│   │   ├── api/
│   │   │   ├── ChatMvcController.java
│   │   │   └── ChatRestController.java
│   │   ├── application/
│   │   │   ├── ChatService.java
│   │   │   ├── QuoteState.java
│   │   │   └── model/
│   │   │       ├── ChatMessage.java
│   │   │       ├── ChatRequest.java
│   │   │       ├── ChatResponse.java
│   │   │       └── ButtonOption.java
│   │   ├── domain/
│   │   │   ├── model/
│   │   │   │   ├── Product.java
│   │   │   │   ├── Customer.java
│   │   │   │   ├── Opportunity.java
│   │   │   │   ├── Location.java
│   │   │   │   ├── Category.java
│   │   │   │   └── Quote.java
│   │   │   └── repository/
│   │   │       ├── ProductRepository.java
│   │   │       ├── CustomerRepository.java
│   │   │       ├── OpportunityRepository.java
│   │   │       ├── LocationRepository.java
│   │   │       ├── CategoryRepository.java
│   │   │       └── QuoteRepository.java
│   │   ├── integration/
│   │   │   └── OpenAIClient.java
│   │   └── config/
│   │       └── DataSeeder.java
│   └── resources/
│       ├── application.properties
│       ├── templates/
│       │   └── chat.html
│       ├── static/
│       │   └── css/
│       │       └── styles.css
│       └── seed/
│           ├── products.json
│           ├── customers.json
│           ├── opportunities.json
│           ├── locations.json
│           ├── categories.json
│           └── quotes.json
└── test/
    └── java/com/example/quoteassistant/
        ├── ChatServiceTest.java
        └── integration/
            └── ChatRestControllerIntegrationTest.java
```

## Testing

### Run All Tests
```bash
mvn test
```

### Run Specific Test
```bash
mvn test -Dtest=ChatServiceTest
```

### Integration Tests
Integration tests use Testcontainers to spin up a MongoDB instance automatically.

## Configuration Reference

| Property | Description | Default |
|----------|-------------|---------|
| `spring.data.mongodb.uri` | MongoDB connection string | `mongodb://localhost:27017/quote_assistant` |
| `spring.ai.openai.api-key` | OpenAI API key | - |
| `spring.ai.openai.chat.options.model` | OpenAI model | `gpt-3.5-turbo` |
| `spring.ai.openai.chat.options.temperature` | Creativity level (0-1) | `0.7` |
| `app.seed.enabled` | Enable data seeding on startup | `true` |
| `server.port` | Application port | `8080` |

## Troubleshooting

### MongoDB Connection Issues
- Ensure MongoDB is running: `mongosh` or `mongo`
- Check connection string in `application.properties`
- Verify network access for MongoDB Atlas

### OpenAI API Issues
- Verify API key is set correctly
- Check API quota and billing
- Review rate limits

### Build Issues
- Ensure Java 21 is installed: `java -version`
- Clear Maven cache: `mvn clean`
- Update dependencies: `mvn clean install -U`

## Production Deployment

### Environment Variables
Set these in your production environment:
- `OPENAI_API_KEY`
- `SPRING_DATA_MONGODB_URI`
- `APP_SEED_ENABLED=false` (disable seeding in production)

### Docker Deployment
```dockerfile
FROM eclipse-temurin:21-jre
COPY target/quote-assistant-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Health Check
`GET /actuator/health` (add Spring Boot Actuator dependency)

## Future Enhancements

- [ ] Redis session storage for horizontal scaling
- [ ] User authentication and authorization
- [ ] Quote PDF generation
- [ ] Email notifications
- [ ] Advanced analytics dashboard
- [ ] Multi-language support
- [ ] WebSocket for real-time updates

## License

This project is licensed under the MIT License.

## Support

For issues or questions, please contact: support@example.com
