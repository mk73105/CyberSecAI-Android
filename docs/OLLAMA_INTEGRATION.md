# Ollama Integration Guide

## 🚀 What is Ollama?

**Ollama** allows you to run large language models locally on your computer. No API costs, no internet required, and complete privacy!

## 📥 Installation

### 1. Download Ollama
- **macOS/Linux/Windows**: https://ollama.ai

### 2. Start Ollama Server
```bash
ollama serve
```

This starts a server on `http://localhost:11434`

### 3. Pull a Model
In a new terminal:

```bash
# Fast model (1.1GB) - Best for beginners
ollama pull mistral

# Or try these alternatives
ollama pull neural-chat  # 4.1GB - Optimized for chat
ollama pull llama2        # 3.8GB - General purpose
ollama pull orca-mini     # 1.3GB - Smallest
```

Check available models: https://ollama.ai/library

## 💻 Using Ollama in CyberSecAI

### Configure Connection
In your Android app, the default connection is `http://localhost:11434`

If using a remote server, create custom OllamaService:
```kotlin
val ollamaService = NetworkModule.createOllamaService(
    baseUrl = "http://192.168.1.100:11434/"
)
```

### Use Ollama Model
1. Select category: **TCP/IP, Kali Linux, Vulnerabilities, or Pentesting**
2. Select AI Model: **Ollama-mistral** (or your chosen model)
3. Type your question
4. Send!

## ⚡ Performance Tips

### Model Recommendations

| Model | Size | Speed | Quality | Best For |
|-------|------|-------|---------|----------|
| **orca-mini** | 1.3GB | ⚡⚡⚡ | ⭐⭐ | Quick answers |
| **mistral** | 4.1GB | ⚡⚡ | ⭐⭐⭐ | General use |
| **neural-chat** | 4.1GB | ⚡⚡ | ⭐⭐⭐ | Chat optimized |
| **llama2** | 7.5GB | ⚡ | ⭐⭐⭐⭐ | Best quality |
| **dolphin-mixtral** | 26GB | 🐢 | ⭐⭐⭐⭐⭐ | Expert answers |

### Optimize for Android

```kotlin
val request = OllamaRequest(
    model = "mistral",
    prompt = userMessage,
    stream = false,
    temperature = 0.7,      // Lower = more focused
    top_p = 0.9,            // Affects creativity
    top_k = 40,             // Limits token choices
    num_predict = 512       // Max response length
)
```

**For faster responses:**
```kotlin
OllamaRequest(
    temperature = 0.5,      // More deterministic
    num_predict = 256       // Shorter responses
)
```

## 🔧 API Details

### Endpoint
```
POST http://localhost:11434/api/generate
```

### Request Format
```json
{
    "model": "mistral",
    "prompt": "What is OSI model?",
    "stream": false
}
```

### Response Format
```json
{
    "model": "mistral",
    "created_at": "2024-01-16T22:00:00Z",
    "response": "The OSI model is...",
    "done": true,
    "context": [1, 2, 3, ...],
    "total_duration": 1234567890,
    "eval_count": 256
}
```

## 🐛 Troubleshooting

### "Connection refused"
- Is Ollama running? Check: `ollama serve`
- Wrong address? Verify `localhost:11434` is accessible
- Firewall blocking? Allow Ollama in firewall settings

### "Model not found"
- Did you pull it? `ollama pull mistral`
- Check available: `ollama list`
- Wrong name? Check exact model name

### Slow Responses
- Model too large for your device
- Try smaller: **orca-mini** or **mistral**
- More RAM helps
- Reduce `num_predict`

### Out of Memory
- Close other apps
- Use smaller model
- Reduce context size

## 📊 System Requirements

### Minimum (Very Slow)
- 4GB RAM
- 10GB disk space

### Recommended (Good Speed)
- 8GB RAM
- 20GB disk space
- GPU support (NVIDIA/AMD)

### Excellent (Fast)
- 16GB+ RAM
- SSD with 30GB+ space
- GPU with 6GB+ VRAM

## 🎯 Customization

### Add Custom System Prompt
Edit `OllamaClient.kt`:

```kotlin
"Custom Category" -> """
    Your custom system prompt here.
    Describe the role and behavior.
""".trimIndent()
```

### Change Default Model
In `ChatbotScreen.kt`:

```kotlin
val recommendedModel = OllamaClient.RECOMMENDED_MODELS.first()
var currentSelectedModel by remember { 
    mutableStateOf("Ollama-$recommendedModel") 
}
```

### Add More Models
Edit `OllamaClient.kt`:

```kotlin
val AVAILABLE_MODELS = listOf(
    "mistral",
    "neural-chat",
    "your-new-model"  // Add here
)
```

## ✨ Advanced Features

### Streaming Responses (Future)
```kotlin
@POST("api/generate")
suspend fun generateStream(
    @Body request: OllamaRequest
): Flow<OllamaResponse>
```

### Model Management
```kotlin
// Pull model
ollama pull mistral

// Remove model
ollama rm mistral

// Show all models
ollama list

// Check tags
ollama show mistral
```

### Server Configuration
```bash
# Custom port
OLLAMA_HOST=0.0.0.0:8000 ollama serve

# Use GPU
OLLAMA_GPU_LAYERS=20 ollama serve

# Increase context window
ollama run mistral --param num_ctx=4096
```

## 📚 Resources

- Official Docs: https://github.com/jmorganca/ollama
- Model Library: https://ollama.ai/library
- API Reference: https://github.com/jmorganca/ollama/blob/main/docs/api.md

## 🎓 Learning Path

1. **Start**: Install Ollama + pull `mistral`
2. **Learn**: Try different prompts and models
3. **Optimize**: Adjust parameters for your device
4. **Advanced**: Use Ollama API programmatically
5. **Master**: Fine-tune models for specific tasks

---

**Ready to go offline? Get started with Ollama now!** 🚀
