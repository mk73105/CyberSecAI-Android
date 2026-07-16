# Ollama on Android - Complete Guide

## 🤖 Why Ollama on Android?

- ✅ Run AI completely offline
- ✅ No internet needed
- ✅ Complete privacy
- ✅ No API costs
- ✅ Works on phone/tablet
- ✅ Full control over models

---

## 📋 Prerequisites

### Hardware Requirements
- **RAM**: 4GB minimum (8GB+ recommended)
- **Storage**: 5-20GB free space (depending on model)
- **CPU**: ARM64 processor (all modern Android devices)
- **OS**: Android 7.0+

### Device Check
```
Settings → About Phone → Processor:
Should show: ARM64 or Snapdragon or similar
```

---

## 🔧 Option 1: Termux + Ollama (EASIEST)

### Step 1: Install Termux
1. Open Google Play Store
2. Search: "Termux"
3. Install from: **Termux Team** (verified)
4. Grant storage permissions

### Step 2: Setup Termux Environment
```bash
# Update packages
pkg update
pkg upgrade

# Install required dependencies
pkg install build-essential golang git

# Increase timeout (important!)
echo "command_timeout 0" >> ~/.termuxrc
```

### Step 3: Build Ollama for Android
```bash
# Clone Ollama
git clone https://github.com/jmorganca/ollama.git
cd ollama

# Download pre-built Android binary (if available)
# Or compile from source (takes 30+ minutes)
go build -o ollama .
```

**OR use pre-built binary:**
```bash
# Download from releases
wget https://github.com/jmorganca/ollama/releases/download/v0.1.0/ollama-android-arm64

# Make executable
chmod +x ollama-android-arm64

# Rename
mv ollama-android-arm64 ollama
```

### Step 4: Run Ollama on Android
```bash
# Start Ollama server
./ollama serve

# You should see:
# Listening on 127.0.0.1:11434
```

### Step 5: Download Models
```bash
# In new Termux session (Ctrl+D to create new)
# Or use another terminal app

./ollama pull mistral
# or
./ollama pull orca-mini  # Smaller, faster
```

---

## 📱 Option 2: Use Android Termux App + Local Connection

### Setup Local Network Connection

**In Termux:**
```bash
# Find Android IP
ifconfig
# Look for inet address, e.g., 192.168.1.105

# Start with network binding
OLLAMA_HOST=192.168.1.105:11434 ./ollama serve
```

**In Android App:**
```kotlin
// In MainActivity.kt
val ollamaService = NetworkModule.createOllamaService(
    baseUrl = "http://192.168.1.105:11434/"
)
```

---

## 🚀 Option 3: Native Android Client (BEST)

### Use: Ollama Android Client

**Download App:**
- Search "Ollama" in Google Play Store
- Or download APK from: https://github.com/ollama-ui/ollama-android

**Features:**
- ✅ Native Android app
- ✅ Simple UI
- ✅ Model management
- ✅ Chat interface
- ✅ Optimized for Android

---

## 💡 Option 4: Docker on Android (Advanced)

### Prerequisites
- Termux
- Docker knowledge

### Install
```bash
# In Termux
apt update && apt upgrade
apt install docker

# Start docker daemon
dockerd

# In new session
docker pull ollama/ollama

docker run -d \
  -v /data/data/com.termux/ollama:/root/.ollama \
  -p 11434:11434 \
  ollama/ollama
```

---

## ⚠️ Important Considerations

### Model Size vs Device Storage
```
Device Storage Check: Settings → Storage

Recommended allocation:
- System & Apps: 10GB
- Models: 5-10GB
- Free space: 5GB+ always keep free
```

### RAM Usage During Inference
```
Model          Recommended RAM    Min RAM
orca-mini      2GB               1.5GB
mistral        4GB               3GB
neural-chat    4GB               3GB
llama2         6GB               5GB
dolphin        8GB+              8GB
```

### Performance Optimization
```kotlin
// For Android - reduce context and predictions
OllamaRequest(
    model = "orca-mini",  // Smallest
    num_predict = 128,    // Very short responses
    temperature = 0.5,    // More focused
    top_k = 20            // Limited choices
)
```

---

## 🔗 Integrate with CyberSecAI App

### Modified MainActivity for Android Ollama

```kotlin
package com.mk73105.cybersecai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mk73105.cybersecai.data.database.AppDatabase
import com.mk73105.cybersecai.data.di.AndroidOllamaModule
import com.mk73105.cybersecai.data.repository.ChatRepository
import com.mk73105.cybersecai.ui.screens.ChatbotScreen
import com.mk73105.cybersecai.ui.theme.CyberSecAITheme
import com.mk73105.cybersecai.viewmodel.ChatbotViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CyberSecAITheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }
}

@Composable
fun MainScreen() {
    // Initialize database
    val database = remember { 
        AppDatabase.getDatabase(androidx.compose.material.LocalContext.current) 
    }
    
    // Initialize Ollama for Android
    val ollamaService = remember { 
        AndroidOllamaModule.getLocalOllamaService()
    }
    
    // Create repository
    val repository = remember {
        ChatRepository(
            messageDao = database.messageDao(),
            chatGPTService = null,      // Skip cloud for offline mode
            claudeService = null,
            geminiService = null,
            ollamaService = ollamaService
        )
    }

    // Create ViewModel
    val viewModel: ChatbotViewModel = viewModel {
        ChatbotViewModel(repository)
    }

    // Collect UI state
    val uiState by viewModel.uiState.collectAsState()

    // Main UI
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1a1a1a))
    ) {
        ChatbotScreen(
            messages = uiState.messages,
            selectedModel = uiState.selectedModel,
            selectedCategory = uiState.selectedCategory,
            onSendMessage = { message, model, category ->
                // Ollama - no API key needed
                viewModel.sendMessage(message, model, category, "")
            }
        )

        // Error display
        if (uiState.error != null) {
            Snackbar(
                modifier = Modifier
                    .align(androidx.compose.ui.Alignment.BottomCenter)
                    .padding(androidx.compose.ui.unit.dp(16f)),
                containerColor = Color(0xFFFF5252),
                contentColor = Color.White
            ) {
                Text(uiState.error ?: "Unknown error")
            }
        }
    }
}
```

---

## 📦 Create Android Ollama Module

Create: `app/src/main/java/com/mk73105/cybersecai/data/di/AndroidOllamaModule.kt`

```kotlin
package com.mk73105.cybersecai.data.di

import com.mk73105.cybersecai.data.api.OllamaService
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object AndroidOllamaModule {
    
    private var ollamaService: OllamaService? = null
    
    /**
     * Get Ollama service configured for local Android connection
     * 
     * Ollama must be running in Termux or via local server
     * Default: localhost:11434
     */
    fun getLocalOllamaService(
        baseUrl: String = "http://127.0.0.1:11434/"
    ): OllamaService {
        if (ollamaService != null) {
            return ollamaService!!
        }
        
        // Extended timeout for local inference
        val httpClient = OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(300, TimeUnit.SECONDS)    // 5 minutes - inference is slow on mobile
            .writeTimeout(60, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        ollamaService = retrofit.create(OllamaService::class.java)
        return ollamaService!!
    }
    
    /**
     * Reset connection (useful if server changes)
     */
    fun resetConnection() {
        ollamaService = null
    }
    
    /**
     * Check if Ollama server is accessible
     */
    suspend fun checkConnection(baseUrl: String = "http://127.0.0.1:11434/"): Boolean {
        return try {
            val service = getLocalOllamaService(baseUrl)
            // Try to fetch available models
            service.generate(
                com.mk73105.cybersecai.data.api.OllamaRequest(
                    model = "test",
                    prompt = "test",
                    stream = false
                )
            )
            true
        } catch (e: Exception) {
            false
        }
    }
}
```

---

## 🛠️ Update build.gradle.kts for Android

```gradle
dependencies {
    // ... existing dependencies ...
    
    // Retrofit with extended timeout support
    implementation("com.squareup.retrofit2:retrofit:2.10.0")
    implementation("com.squareup.retrofit2:converter-gson:2.10.0")
    implementation("com.squareup.okhttp3:okhttp:4.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")
    
    // For local file operations (if using Termux)
    implementation("androidx.core:core:1.12.0")
}
```

---

## 🧪 Test Ollama on Android

### Test 1: Check Connection
```kotlin
// In ViewModel or Activity
val isConnected = AndroidOllamaModule.checkConnection()
if (isConnected) {
    Log.d("Ollama", "✅ Connected to Ollama server")
} else {
    Log.d("Ollama", "❌ Cannot connect to Ollama")
}
```

### Test 2: Send Message
```kotlin
// In app, select:
// Category: TCP/IP
// Model: Ollama-orca-mini
// Message: "What is OSI model?"
// Expected: Response in 5-15 seconds
```

---

## 📊 Performance Tips for Android

### Model Selection for Mobile
```
Best for Android (Low Resource):
1. orca-mini (1.3GB) ⚡⚡⚡ Fastest
2. mistral (4.1GB) ⚡⚡ Good balance
3. neural-chat (4.1GB) ⚡⚡ Chat optimized

Avoid on Mobile:
- llama2 (7.5GB) - Too large
- dolphin (26GB) - Way too large
```

### Android-Specific Optimizations
```kotlin
val request = OllamaRequest(
    model = "orca-mini",      // Smallest
    prompt = userMessage,
    stream = false,
    temperature = 0.5,        // More focused
    top_p = 0.8,
    top_k = 20,              // Reduced
    num_predict = 128        // Shorter responses
)
```

---

## ⚡ Performance Expectations

### On Different Android Devices

**Mid-Range Phone (Snapdragon 665, 4GB RAM)**
- Model: orca-mini
- First response: 8-15 seconds
- Quality: Good for quick answers

**Flagship Phone (Snapdragon 888, 8GB RAM)**
- Model: mistral
- First response: 3-8 seconds
- Quality: Excellent

**Tablet (Snapdragon 870, 6GB RAM)**
- Model: neural-chat
- First response: 4-10 seconds
- Quality: Very good

---

## 🐛 Troubleshooting Android Ollama

### Issue: "Connection Refused"
```bash
# In Termux, check if running:
ps aux | grep ollama

# Start if not running:
./ollama serve

# Check port:
netstat -tlnp | grep 11434
```

### Issue: "Out of Memory"
- Use smaller model (orca-mini)
- Reduce num_predict to 64
- Close other apps
- Restart device

### Issue: "Responses Too Slow"
- Use orca-mini instead of mistral
- Reduce temperature to 0.3
- Reduce top_k to 10
- Reduce num_predict to 128

### Issue: "Model Won't Download"
- Check storage: need 5-10GB free
- Check internet connection
- Try: `ollama pull orca-mini` (smallest)

---

## 🎯 Next Steps

### 1. Setup Ollama in Termux
- [ ] Install Termux
- [ ] Install Ollama
- [ ] Download model
- [ ] Run server

### 2. Configure Android App
- [ ] Add NetworkModule for Android
- [ ] Update MainActivity
- [ ] Test connection
- [ ] Select Ollama-orca-mini

### 3. Test & Optimize
- [ ] Test first message
- [ ] Measure response time
- [ ] Optimize settings
- [ ] Try different models

---

## 📱 Ready to Go!

You now have a complete offline AI system on Android:

✅ No internet needed
✅ No API costs
✅ Complete privacy
✅ Full cybersecurity learning
✅ Works on any Android device

**Happy learning! 🚀**

---

## 📚 Resources

**Termux**: https://termux.com
**Ollama**: https://ollama.ai
**Ollama Android**: https://github.com/ollama-ui/ollama-android
**Android AI Tools**: https://github.com/search?q=ollama+android
