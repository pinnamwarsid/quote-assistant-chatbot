# Getting Started - 5 Minute Setup

## 🚀 Fastest Way to Run the Application

### Prerequisites (One-Time Setup)
1. **Java 21** - Download from: https://adoptium.net/
2. **MongoDB** - Use Docker (easiest)
3. **OpenAI API Key** - Get from: https://platform.openai.com/api-keys

---

## ⚡ Quick Start (4 Commands)

### Windows (PowerShell)
```powershell
# 1. Start MongoDB
docker run -d -p 27017:27017 --name mongodb mongo:latest

# 2. Set API Key
$env:OPENAI_API_KEY="sk-your-actual-key-here"

# 3. Build & Run
cd g:\comviva_project
mvn spring-boot:run

# 4. Open Browser
start http://localhost:8080/chat-ui
```

### Linux/Mac
```bash
# 1. Start MongoDB
docker run -d -p 27017:27017 --name mongodb mongo:latest

# 2. Set API Key
export OPENAI_API_KEY="sk-your-actual-key-here"

# 3. Build & Run
cd /path/to/comviva_project
mvn spring-boot:run

# 4. Open Browser
open http://localhost:8080/chat-ui
```

---

## 🎯 First Conversation

1. **Type:** `Hello`
2. **Click:** `Insurance` button
3. **Click:** `Amazon India` button
4. **Click:** `Cloud Migration` button
5. **Click:** `Mumbai` button
6. **Click:** `Premium` button
7. **Done!** Quote generated!

---

## 🔧 Troubleshooting

### Problem: MongoDB Connection Failed
```powershell
# Check if MongoDB is running
docker ps

# If not, start it
docker start mongodb

# Or create new one
docker run -d -p 27017:27017 --name mongodb mongo:latest
```

### Problem: OpenAI API Error
```powershell
# Verify your key is set
echo $env:OPENAI_API_KEY  # Windows
echo $OPENAI_API_KEY      # Linux/Mac

# Set it again if needed
$env:OPENAI_API_KEY="sk-your-key"
```

### Problem: Port 8080 in Use
Edit `src/main/resources/application.properties`:
```properties
server.port=8081
```
Then use: `http://localhost:8081/chat-ui`

---

## 📚 What to Read Next

1. **QUICKSTART.md** - Detailed setup guide
2. **README.md** - Full documentation
3. **API_EXAMPLES.md** - REST API usage

---

## 💡 Tips

- **Restart flow:** Type `restart` anytime
- **Use buttons or type:** Both work the same
- **Case doesn't matter:** `insurance` = `Insurance`
- **Ask questions:** AI will respond conversationally

---

## 🎉 That's It!

You're now running a production-quality AI chatbot!

**Next Steps:**
- Customize seed data in `src/main/resources/seed/*.json`
- Add your own products, customers, etc.
- Deploy to production
- Extend features

**Need Help?**
- Check the comprehensive README.md
- Review QUICKSTART.md for detailed steps
- Check ARCHITECTURE_DIAGRAMS.md to understand how it works
