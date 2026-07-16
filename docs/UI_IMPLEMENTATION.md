# CyberSecAI-Android - UI Implementation Guide

## ChatBot Screen Components

### 1. **Header Section**
- App title and description
- Green accent color (#00D084)
- Professional cybersecurity theme

### 2. **Selection Row**
- **AI Model Dropdown**: ChatGPT, Claude, Gemini
- **Category Dropdown**: TCP/IP, Kali Linux, Vulnerabilities, Pentesting
- Real-time selection with visual feedback

### 3. **Messages Area**
- **User Messages**: Green bubbles (#00D084) on the right
- **AI Responses**: Dark bubbles on the left with model name
- Timestamp and category display
- Scrollable lazy column for performance
- Empty state with helpful suggestions

### 4. **Loading Indicator**
- Shows "AI is thinking..." during API calls
- Circular progress indicator
- Visual feedback to user

### 5. **Input Area**
- Text field with rounded design
- Send button with smart enable/disable
- Keyboard support (send on Enter)
- Placeholder text

## UI Colors

- **Background**: #1a1a1a (Dark)
- **Surface**: #2a2a2a (Darker)
- **Primary**: #00D084 (Neon Green)
- **Text**: #FFFFFF (White)
- **Secondary**: #B0B0B0 (Light Gray)

## Architecture

```
MainActivity
    ↓
MainScreen (Composable)
    ↓
ChatbotViewModel (State Management)
    ↓
ChatRepository (Data Layer)
    ├→ Database (Room)
    ├→ API Services (Retrofit)
    └→ Models
```

## How to Use

### 1. User Selects Category & Model
- User chooses from dropdown menus
- Selection is immediately reflected

### 2. User Types Message
- Input is captured in real-time
- Send button enables when text is present

### 3. Send Message
- Message is sent to selected AI model
- Loading state appears
- Message and response are saved to database

### 4. Display Response
- User message shown in green bubble
- AI response shown in dark bubble
- Both linked with metadata

## Customization

### Change Colors
Edit `ui/theme/Theme.kt`:
```kotlin
val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF00D084), // Change here
    // ... other colors
)
```

### Add New Categories
In `ChatbotScreen.kt`:
```kotlin
val categories = listOf(
    "TCP/IP",
    "Kali Linux",
    "Vulnerabilities",
    "Pentesting",
    "New Category" // Add here
)
```

In `ChatRepository.kt`, add case in `getSystemPrompt()`:
```kotlin
"New Category" -> "System prompt for new category"
```

### Adjust UI Sizes
Modify padding and size values in composables:
```kotlin
.padding(12.dp) // Adjust spacing
.height(40.dp)  // Adjust heights
```

## Next Steps

1. Connect API keys from secure storage
2. Test with real API calls
3. Add database pre-population
4. Implement offline Ollama support
5. Add advanced features (file upload, code highlighting)
