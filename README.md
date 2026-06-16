<p align="center">
  <strong>English</strong> | <a href="README_zh.md">中文</a>
</p>

# AI Chat App

A modern AI chat application for Android, built with Kotlin and Jetpack Compose. Supports OpenAI-compatible APIs with streaming responses, Markdown rendering, multi-model management, and AI persona system.

## Features

- **Streaming Chat** — Real-time token-by-token response display via SSE
- **Full Markdown Support** — Headings, bold, italic, strikethrough, code blocks (with language labels), tables, lists, task lists, blockquotes, links, math formulas (KaTeX), footnotes
- **Multi-Model Management** — Add, edit, delete multiple API connections (Base URL + API Key + Model Name)
- **AI Personas** — Built-in presets (translator, coder, writer, tutor) + custom persona creation with system prompts
- **Image Support** — Send images from gallery or camera for AI vision analysis (base64 encoding)
- **Session Management** — Create, rename, delete conversations; `/newchat` command to reset context
- **Persistent Storage** — All data stored locally via Room database
- **Material 3 Design** — Dynamic color theming, edge-to-edge UI

## Tech Stack

| Component | Technology |
|-----------|-----------|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture |
| Database | Room |
| Network | Retrofit + OkHttp SSE |
| DI | Hilt |
| Navigation | Navigation Compose |
| Markdown | org.jetbrains:markdown |
| Math | KaTeX (via WebView) |
| Image Loading | Coil |

## Screenshots

> Coming soon

## Getting Started

### Prerequisites

- Android Studio Ladybug or later
- Android SDK 26+ (minSdk)
- An OpenAI-compatible API endpoint

### Setup

1. Clone the repository:
   ```bash
   git clone https://github.com/foreverlovez/AI-Chat-App.git
   ```

2. Open in Android Studio and sync Gradle.

3. Run on a device or emulator.

4. Go to **Settings** (gear icon on conversation list) → **Model Management** → Add your API connection:
   - **Name**: A friendly name for this connection
   - **Base URL**: Your API endpoint (e.g., `https://api.example.com/v1`)
   - **API Key**: Your API key
   - **Model Name**: The model to use (e.g., `gpt-4o`)

## Project Structure

```
app/src/main/java/com/phoneapp/aichat/
├── data/
│   ├── local/          # Room entities, DAOs, database
│   ├── remote/         # Retrofit API, SSE streaming, DTOs
│   └── repository/     # Repository implementations
├── domain/
│   └── repository/     # Repository interfaces
├── di/                 # Hilt dependency injection modules
├── service/            # ChatService (streaming logic)
└── ui/
    ├── component/      # MarkdownText, MessageBubble, MathBlock
    ├── navigation/     # App navigation graph
    ├── screen/
    │   ├── chat/       # Chat screen + ViewModel
    │   ├── conversation/ # Conversation list
    │   ├── model/      # Model management
    │   └── settings/   # Settings (model + persona management)
    └── theme/          # Material 3 theme
```

## API Compatibility

This app works with any OpenAI-compatible chat completions API:

```
POST {baseUrl}/v1/chat/completions
Authorization: Bearer {apiKey}
Content-Type: application/json

{
  "model": "{modelName}",
  "messages": [...],
  "stream": true
}
```

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## License

This project is open source and available under the [MIT License](LICENSE).
