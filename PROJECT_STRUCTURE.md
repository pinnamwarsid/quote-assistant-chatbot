# Quote Assistant Chatbot - Project Structure

```
quote-assistant/
│
├── pom.xml                                    # Maven configuration with all dependencies
├── README.md                                  # Comprehensive project documentation
├── QUICKSTART.md                              # Quick start guide for developers
├── .gitignore                                 # Git ignore patterns
├── .env.example                               # Environment variables template
├── application.yml.example                    # YAML configuration example
│
├── src/
│   ├── main/
│   │   ├── java/com/example/quoteassistant/
│   │   │   │
│   │   │   ├── QuoteAssistantApplication.java       # Spring Boot main class
│   │   │   │
│   │   │   ├── api/                                  # Presentation Layer
│   │   │   │   ├── ChatRestController.java          # REST API endpoints (/v1/chat/*)
│   │   │   │   └── ChatMvcController.java           # MVC controller (/chat-ui)
│   │   │   │
│   │   │   ├── application/                          # Application/Business Logic Layer
│   │   │   │   ├── ChatService.java                 # Core orchestration logic
│   │   │   │   ├── QuoteState.java                  # State machine enum
│   │   │   │   └── model/                            # DTOs and Response Models
│   │   │   │       ├── ChatMessage.java             # Message entity for history
│   │   │   │       ├── ChatRequest.java             # API request DTO
│   │   │   │       ├── ChatResponse.java            # API response DTO
│   │   │   │       └── ButtonOption.java            # Button option model
│   │   │   │
│   │   │   ├── domain/                               # Domain/Data Layer
│   │   │   │   ├── model/                            # MongoDB entities
│   │   │   │   │   ├── Product.java                 # Product entity
│   │   │   │   │   ├── Customer.java                # Customer entity
│   │   │   │   │   ├── Opportunity.java             # Opportunity entity
│   │   │   │   │   ├── Location.java                # Location entity
│   │   │   │   │   ├── Category.java                # Category entity
│   │   │   │   │   └── Quote.java                   # Quote entity
│   │   │   │   │
│   │   │   │   └── repository/                       # Spring Data repositories
│   │   │   │       ├── ProductRepository.java
│   │   │   │       ├── CustomerRepository.java
│   │   │   │       ├── OpportunityRepository.java
│   │   │   │       ├── LocationRepository.java
│   │   │   │       ├── CategoryRepository.java
│   │   │   │       └── QuoteRepository.java
│   │   │   │
│   │   │   ├── integration/                          # External Integration Layer
│   │   │   │   └── OpenAIClient.java                # Spring AI wrapper
│   │   │   │
│   │   │   └── config/                               # Configuration
│   │   │       └── DataSeeder.java                  # Startup data seeding
│   │   │
│   │   └── resources/
│   │       ├── application.properties                # Main configuration file
│   │       │
│   │       ├── templates/                            # Thymeleaf templates
│   │       │   └── chat.html                        # Main chat UI template
│   │       │
│   │       ├── static/                               # Static web resources
│   │       │   └── css/
│   │       │       └── styles.css                   # Custom CSS for chat UI
│   │       │
│   │       └── seed/                                 # Seed data (JSON files)
│   │           ├── products.json                    # Product seed data
│   │           ├── customers.json                   # Customer seed data
│   │           ├── opportunities.json               # Opportunity seed data
│   │           ├── locations.json                   # Location seed data
│   │           └── categories.json                  # Category seed data
│   │
│   └── test/
│       └── java/com/example/quoteassistant/
│           └── ChatServiceTest.java                  # Unit tests for ChatService
│
└── target/                                           # Build output (gitignored)
    └── quote-assistant-1.0.0.jar                    # Executable JAR
```

## Layer Responsibilities

### 1. API Layer (`api/`)
- **Purpose:** Handle HTTP requests/responses
- **Components:**
  - `ChatRestController`: REST API for programmatic access
  - `ChatMvcController`: Web UI controller with Thymeleaf
- **Key Endpoints:**
  - `GET /chat-ui` - Chat interface
  - `POST /v1/chat/ask` - REST API endpoint
  - `GET /v1/chat/health` - Health check

### 2. Application Layer (`application/`)
- **Purpose:** Business logic and orchestration
- **Components:**
  - `ChatService`: Core state machine and input handling
  - `QuoteState`: State definitions and transitions
  - `model/`: Request/Response DTOs
- **Key Responsibilities:**
  - State management
  - Input matching (deterministic)
  - AI fallback orchestration
  - Session management

### 3. Domain Layer (`domain/`)
- **Purpose:** Data models and persistence
- **Components:**
  - `model/`: MongoDB entities (@Document)
  - `repository/`: Spring Data MongoDB interfaces
- **Entities:**
  - Product, Customer, Opportunity, Location, Category, Quote

### 4. Integration Layer (`integration/`)
- **Purpose:** External service integration
- **Components:**
  - `OpenAIClient`: Spring AI wrapper for conversational fallback
- **Features:**
  - System prompt configuration
  - Error handling
  - Response generation

### 5. Configuration Layer (`config/`)
- **Purpose:** Application configuration and setup
- **Components:**
  - `DataSeeder`: Loads seed data on startup
- **Features:**
  - JSON file loading
  - Conditional seeding (app.seed.enabled)

## Data Flow

```
User Input (Browser/API)
        ↓
    Controller (API Layer)
        ↓
    ChatService (Application Layer)
        ↓
    ┌─────────────────────────┐
    │  Input Processing       │
    │  1. Command Match       │
    │  2. Entity Match        │
    │  3. AI Fallback         │
    └─────────────────────────┘
        ↓
    Repository (Domain Layer) ← → MongoDB
        ↓
    OpenAIClient (Integration) ← → OpenAI API
        ↓
    ChatResponse
        ↓
    User (JSON/HTML)
```

## Key Files Description

| File | Purpose | Critical Features |
|------|---------|------------------|
| `ChatService.java` | Core logic | State machine, input matching, session management |
| `QuoteState.java` | State definitions | 8 states, transitions, entity type mapping |
| `OpenAIClient.java` | AI integration | System prompt, fallback responses |
| `chat.html` | UI template | Message bubbles, buttons, AJAX |
| `styles.css` | UI styling | User (right), Bot (left), animations |
| `DataSeeder.java` | Data loading | JSON parsing, conditional seeding |
| `ChatServiceTest.java` | Testing | Flow validation, mocking |

## Build Outputs

After running `mvn clean package`:
- `target/quote-assistant-1.0.0.jar` - Executable JAR
- `target/classes/` - Compiled classes
- `target/test-classes/` - Compiled test classes

## Environment Files

- `.env.example` - Template for environment variables
- `application.properties` - Main configuration (committed)
- `application-local.properties` - Local overrides (gitignored)
- `application.yml.example` - YAML alternative

## Critical Configuration Points

1. **MongoDB Connection:**
   - `spring.data.mongodb.uri` in `application.properties`

2. **OpenAI Integration:**
   - `spring.ai.openai.api-key` (from env variable)
   - System prompt in `OpenAIClient.java`

3. **Data Seeding:**
   - `app.seed.enabled` in `application.properties`
   - JSON files in `resources/seed/`

4. **Session Management:**
   - In-memory Map in `ChatService` (can be replaced with Redis)

## Extending the Application

### Add New Entity Type:
1. Create entity in `domain/model/`
2. Create repository in `domain/repository/`
3. Add state in `QuoteState.java`
4. Add matching logic in `ChatService.java`
5. Create seed data JSON

### Add New Feature:
1. Update state machine if needed
2. Modify `ChatService` processing logic
3. Update UI if required
4. Add tests

### Change AI Provider:
1. Update `pom.xml` dependencies
2. Modify `OpenAIClient.java`
3. Update `application.properties`

## Testing Strategy

- **Unit Tests:** Mock repositories, test state transitions
- **Integration Tests:** Use Testcontainers for MongoDB
- **Manual Testing:** Use web UI or REST API with curl/Postman

## Deployment Artifacts

- **JAR:** `target/quote-assistant-1.0.0.jar`
- **Docker Image:** Build from provided Dockerfile
- **Cloud:** Deploy to AWS, Azure, GCP, Heroku, etc.
