# Quote Assistant Chatbot - Visual Architecture

## System Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────────────┐
│                           CLIENT LAYER                                   │
│  ┌────────────────────────┐         ┌─────────────────────────────────┐ │
│  │   Web Browser (UI)     │         │   External API Client           │ │
│  │   - Thymeleaf Template │         │   - REST API Consumer           │ │
│  │   - JavaScript/AJAX    │         │   - Mobile App, etc.            │ │
│  │   - CSS Styling        │         │                                 │ │
│  └────────┬───────────────┘         └────────────┬────────────────────┘ │
│           │                                      │                       │
└───────────┼──────────────────────────────────────┼───────────────────────┘
            │                                      │
            │ HTTP/AJAX                            │ HTTP/JSON
            ▼                                      ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                        PRESENTATION LAYER                                │
│  ┌────────────────────────┐         ┌─────────────────────────────────┐ │
│  │  ChatMvcController     │         │   ChatRestController            │ │
│  │  @Controller           │         │   @RestController               │ │
│  │                        │         │                                 │ │
│  │  GET  /chat-ui        │         │   POST /v1/chat/ask             │ │
│  │  POST /chat-ui/message│         │   GET  /v1/chat/health          │ │
│  │                        │         │                                 │ │
│  │  Returns: chat.html   │         │   Returns: ChatResponse (JSON)  │ │
│  └────────┬───────────────┘         └────────────┬────────────────────┘ │
│           │                                      │                       │
│           └──────────────────┬───────────────────┘                       │
└──────────────────────────────┼───────────────────────────────────────────┘
                               │
                               │ ChatService.processMessage()
                               ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                        APPLICATION LAYER                                 │
│  ┌─────────────────────────────────────────────────────────────────────┐│
│  │                        ChatService                                   ││
│  │                   (Core Orchestration Logic)                         ││
│  │                                                                       ││
│  │  ┌─────────────────────────────────────────────────────────────┐   ││
│  │  │  handleInput(session, message)                              │   ││
│  │  │  ┌────────────────────────────────────────────────────────┐ │   ││
│  │  │  │  1. Command Matching                                    │ │   ││
│  │  │  │     ✓ "restart", "reset"                                │ │   ││
│  │  │  │                                                          │ │   ││
│  │  │  │  2. Entity Matching (Deterministic)                     │ │   ││
│  │  │  │     ✓ Product, Customer, Opportunity, Location, Category│ │   ││
│  │  │  │     ✓ By ID or Name (case-insensitive)                  │ │   ││
│  │  │  │                                                          │ │   ││
│  │  │  │  3. AI Fallback (No State Change)                       │ │   ││
│  │  │  │     ✓ OpenAI conversational response                    │ │   ││
│  │  │  └────────────────────────────────────────────────────────┘ │   ││
│  │  └─────────────────────────────────────────────────────────────┘   ││
│  │                                                                       ││
│  │  Session Management: ConcurrentHashMap<String, ChatSession>          ││
│  │  State Machine: QuoteState enum                                      ││
│  └─────────────────────────────────────────────────────────────────────┘│
│                                                                           │
│  ┌─────────────────────────────────────────────────────────────────────┐│
│  │                        QuoteState (Enum)                             ││
│  │                                                                       ││
│  │  GREETING → AWAITING_PRODUCT → AWAITING_CUSTOMER →                  ││
│  │  AWAITING_OPPORTUNITY → AWAITING_LOCATION → AWAITING_CATEGORY →     ││
│  │  QUOTE_READY → RESTART                                               ││
│  │                                                                       ││
│  │  Each state has:                                                     ││
│  │  - Default message                                                   ││
│  │  - Expected entity type                                              ││
│  │  - Next state transition                                             ││
│  └─────────────────────────────────────────────────────────────────────┘│
└───────────────────────┬───────────────────────┬───────────────────────────┘
                        │                       │
                        │                       │
                        ▼                       ▼
┌─────────────────────────────────┐   ┌─────────────────────────────────┐
│       DOMAIN LAYER              │   │    INTEGRATION LAYER            │
│                                 │   │                                 │
│  ┌──────────────────────────┐  │   │  ┌──────────────────────────┐  │
│  │  Repositories            │  │   │  │   OpenAIClient           │  │
│  │  (Spring Data MongoDB)   │  │   │  │   (Spring AI)            │  │
│  │                          │  │   │  │                          │  │
│  │  • ProductRepository     │  │   │  │  System Prompt:          │  │
│  │  • CustomerRepository    │  │   │  │  "You are a helpful,     │  │
│  │  • OpportunityRepository │  │   │  │   professional Quote     │  │
│  │  • LocationRepository    │  │   │  │   Assistant..."          │  │
│  │  • CategoryRepository    │  │   │  │                          │  │
│  │  • QuoteRepository       │  │   │  │  Methods:                │  │
│  │                          │  │   │  │  • generateResponse()    │  │
│  └────────┬─────────────────┘  │   │  └────────┬─────────────────┘  │
│           │                     │   │           │                     │
│  ┌────────▼─────────────────┐  │   └───────────┼─────────────────────┘
│  │  Entities (@Document)    │  │               │
│  │                          │  │               │
│  │  • Product               │  │               │
│  │  • Customer              │  │               ▼
│  │  • Opportunity           │  │   ┌─────────────────────────────────┐
│  │  • Location              │  │   │     OpenAI API                  │
│  │  • Category              │  │   │     (gpt-3.5-turbo)             │
│  │  • Quote                 │  │   │                                 │
│  └────────┬─────────────────┘  │   │  Input: User message + Context  │
│           │                     │   │  Output: Conversational reply   │
└───────────┼─────────────────────┘   └─────────────────────────────────┘
            │
            ▼
┌─────────────────────────────────┐
│       DATA LAYER                │
│                                 │
│  ┌──────────────────────────┐  │
│  │      MongoDB             │  │
│  │                          │  │
│  │  Collections:            │  │
│  │  • products              │  │
│  │  • customers             │  │
│  │  • opportunities         │  │
│  │  • locations             │  │
│  │  • categories            │  │
│  │  • quotes                │  │
│  │                          │  │
│  │  Port: 27017             │  │
│  └──────────────────────────┘  │
└─────────────────────────────────┘
```

## Request Flow Diagram

```
User Action: "Hi"
      │
      ▼
┌─────────────────┐
│ Browser/Client  │ GET /chat-ui or POST /v1/chat/ask
└────────┬────────┘
         │
         ▼
┌──────────────────────┐
│  Controller Layer    │
│  (MVC or REST)       │ Extract message & sessionId
└────────┬─────────────┘
         │
         ▼
┌─────────────────────────────────────┐
│  ChatService.processMessage()       │
│                                     │
│  1. Get/Create Session              │
│  2. Add user message to history     │
│  3. Process input                   │
└────────┬────────────────────────────┘
         │
         ▼
┌─────────────────────────────────────┐
│  handleInput()                      │
│                                     │
│  Check current state: GREETING      │
│  Match input: "Hi" → isGreeting()   │
│  ✓ Match found!                     │
└────────┬────────────────────────────┘
         │
         ▼
┌─────────────────────────────────────┐
│  handleGreeting()                   │
│                                     │
│  • Set state: AWAITING_PRODUCT      │
│  • Query ProductRepository          │
│  • Create buttons from products     │
│  • Build ChatResponse               │
└────────┬────────────────────────────┘
         │
         ▼
┌─────────────────────────────────────┐
│  Return ChatResponse                │
│                                     │
│  reply: "Welcome! Select product"   │
│  buttons: [Insurance, Loans, ...]   │
│  state: AWAITING_PRODUCT            │
└────────┬────────────────────────────┘
         │
         ▼
┌─────────────────────────────────────┐
│  Controller                         │
│  Return JSON or render HTML         │
└────────┬────────────────────────────┘
         │
         ▼
┌─────────────────┐
│  User sees:     │
│  - Bot message  │
│  - Buttons      │
└─────────────────┘
```

## State Machine Flow

```
┌──────────────┐
│   GREETING   │ ← User says "Hi", "Hello"
└──────┬───────┘
       │ Select greeting
       ▼
┌────────────────────┐
│ AWAITING_PRODUCT   │ ← User selects "Insurance"
└──────┬─────────────┘
       │ Select product
       ▼
┌────────────────────┐
│ AWAITING_CUSTOMER  │ ← User selects "Amazon India"
└──────┬─────────────┘
       │ Select customer
       ▼
┌─────────────────────────┐
│ AWAITING_OPPORTUNITY    │ ← User selects "Cloud Migration"
└──────┬──────────────────┘
       │ Select opportunity
       ▼
┌────────────────────┐
│ AWAITING_LOCATION  │ ← User selects "Mumbai"
└──────┬─────────────┘
       │ Select location
       ▼
┌────────────────────┐
│ AWAITING_CATEGORY  │ ← User selects "Premium"
└──────┬─────────────┘
       │ Select category
       ▼
┌────────────────┐
│  QUOTE_READY   │ ← Quote generated!
└──────┬─────────┘
       │ Download or Restart
       ▼
┌──────────────┐
│   RESTART    │ ← User says "restart"
└──────┬───────┘
       │
       └─────► (Back to GREETING)
```

## Input Processing Decision Tree

```
User Input Received
      │
      ▼
┌─────────────────────┐
│ Is "restart/reset"? │───Yes──► Reset session → GREETING
└─────────┬───────────┘
          │ No
          ▼
┌─────────────────────────────┐
│ State = QUOTE_READY?        │
│ Is "download" command?      │───Yes──► Return download link
└─────────┬───────────────────┘
          │ No
          ▼
┌─────────────────────────────┐
│ State = GREETING?           │
│ Is greeting message?        │───Yes──► Transition to AWAITING_PRODUCT
└─────────┬───────────────────┘
          │ No
          ▼
┌─────────────────────────────┐
│ Try Entity Matching         │
│ Based on Current State:     │
│                             │
│ AWAITING_PRODUCT?           │
│   → Search ProductRepo      │───Match──► Select product
│                             │
│ AWAITING_CUSTOMER?          │
│   → Search CustomerRepo     │───Match──► Select customer
│                             │
│ AWAITING_OPPORTUNITY?       │
│   → Search OpportunityRepo  │───Match──► Select opportunity
│                             │
│ (etc...)                    │
└─────────┬───────────────────┘
          │ No Match
          ▼
┌─────────────────────────────┐
│ AI Fallback                 │
│                             │
│ • Call OpenAIClient         │
│ • Pass context about state  │
│ • Get conversational reply  │
│ • State UNCHANGED           │
│ • Re-display buttons        │
└─────────────────────────────┘
```

## Session Data Structure

```
ChatSession {
    currentState: QuoteState
    history: List<ChatMessage>
    selections: {
        selectedProductId: String
        selectedCustomerId: String
        selectedOpportunityId: String
        selectedLocationId: String
        selectedCategoryId: String
    }
    quote: {
        generatedQuoteId: String
        downloadUrl: String
    }
}

Stored in: ConcurrentHashMap<sessionId, ChatSession>
```

## UI Component Interaction

```
┌────────────────────────────────────┐
│         Chat Interface             │
│  ┌──────────────────────────────┐ │
│  │      Chat Header             │ │
│  │  "Quote Assistant"           │ │
│  └──────────────────────────────┘ │
│                                    │
│  ┌──────────────────────────────┐ │
│  │    Messages Container        │ │
│  │  ┌────────────────────────┐  │ │
│  │  │  Bot (Left, Gray)     │  │ │
│  │  │  "Welcome!"           │  │ │
│  │  └────────────────────────┘  │ │
│  │              ┌──────────────┐│ │
│  │              │User (Right, │││ │
│  │              │Blue) "Hi"   │││ │
│  │              └──────────────┘│ │
│  │  ┌────────────────────────┐  │ │
│  │  │  Bot "Select product"  │  │ │
│  │  └────────────────────────┘  │ │
│  └──────────────────────────────┘ │
│                                    │
│  ┌──────────────────────────────┐ │
│  │    Button Container          │ │
│  │  [Insurance] [Loans] [...]   │ │
│  └──────────────────────────────┘ │
│                                    │
│  ┌──────────────────────────────┐ │
│  │    Input Area                │ │
│  │  [Type message...] [Send]    │ │
│  └──────────────────────────────┘ │
└────────────────────────────────────┘
```

## Data Flow: Complete Quote Generation

```
1. User Greeting
   Browser → Controller → ChatService
   ChatService → QuoteState.GREETING → AWAITING_PRODUCT
   ChatService → ProductRepo → MongoDB
   Response → Buttons [Products]

2. Product Selection
   User clicks "Insurance"
   Browser → Controller → ChatService
   ChatService → ProductRepo.findByName("Insurance")
   Session.selectedProductId = "prod-123"
   QuoteState → AWAITING_CUSTOMER
   ChatService → CustomerRepo → MongoDB
   Response → Buttons [Customers]

3. Customer Selection
   Similar pattern...
   Session.selectedCustomerId = "cust-456"
   QuoteState → AWAITING_OPPORTUNITY

4. Opportunity Selection
   Similar pattern...
   Session.selectedOpportunityId = "opp-789"
   QuoteState → AWAITING_LOCATION

5. Location Selection
   Similar pattern...
   Session.selectedLocationId = "loc-101"
   QuoteState → AWAITING_CATEGORY

6. Category Selection (Quote Generation)
   Session.selectedCategoryId = "cat-202"
   ChatService.generateQuote():
     - Create new Quote entity
     - Set all selected IDs
     - Calculate amount
     - Generate download URL
     - Save to QuoteRepo → MongoDB
   QuoteState → QUOTE_READY
   Response → Download link + Restart button
```

## Technology Integration Points

```
┌────────────────┐      ┌──────────────┐      ┌─────────────┐
│  Spring Boot   │◄────►│   MongoDB    │      │   OpenAI    │
│                │      │              │      │     API     │
│  • REST API    │      │  • Products  │      │             │
│  • MVC         │      │  • Customers │      │ • GPT-3.5   │
│  • Sessions    │      │  • Quotes    │      │ • Fallback  │
└────────┬───────┘      └──────────────┘      └──────▲──────┘
         │                                            │
         │  ┌──────────────────────────────────────┐ │
         └─►│         ChatService                  ├─┘
            │  • State Machine                     │
            │  • Input Processing                  │
            │  • Entity Matching                   │
            └──────────────────────────────────────┘
```

This comprehensive visual guide illustrates how all components work together!
