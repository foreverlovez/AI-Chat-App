<p align="center">
  <a href="README.md">English</a> | <strong>中文</strong>
</p>

# AI Chat App

一款现代化的 Android AI 聊天应用，使用 Kotlin 和 Jetpack Compose 构建。支持 OpenAI 兼容 API、流式响应、Markdown 渲染、多模型管理和 AI 角色系统。

## 功能特性

- **流式对话** — 通过 SSE 实时逐字显示 AI 回复
- **完整 Markdown 支持** — 标题、粗体、斜体、删除线、代码块（带语言标签）、表格、列表、任务列表、引用、链接、数学公式（KaTeX）、脚注
- **多模型管理** — 添加、编辑、删除多个 API 连接（Base URL + API Key + 模型名称）
- **AI 角色系统** — 内置预设角色（翻译专家、代码助手、文案写手、学习导师）+ 自定义角色创建
- **图片发送** — 从相册或拍照发送图片，支持 AI 视觉分析（base64 编码）
- **会话管理** — 创建、重命名、删除会话；`/newchat` 命令重置上下文
- **本地持久化** — 所有数据通过 Room 数据库存储在本地
- **Material 3 设计** — 动态主题色、沉浸式 UI

## 技术栈

| 组件 | 技术 |
|------|------|
| 语言 | Kotlin |
| UI | Jetpack Compose + Material 3 |
| 架构 | MVVM + Clean Architecture |
| 数据库 | Room |
| 网络 | Retrofit + OkHttp SSE |
| 依赖注入 | Hilt |
| 导航 | Navigation Compose |
| Markdown | org.jetbrains:markdown |
| 数学公式 | KaTeX（WebView） |
| 图片加载 | Coil |

## 截图

> 敬请期待

## 快速开始

### 环境要求

- Android Studio Ladybug 或更高版本
- Android SDK 26+（minSdk）
- 一个 OpenAI 兼容的 API 端点

### 安装步骤

1. 克隆仓库：
   ```bash
   git clone https://github.com/foreverlovez/AI-Chat-App.git
   ```

2. 用 Android Studio 打开项目，同步 Gradle。

3. 在设备或模拟器上运行。

4. 进入 **设置**（会话列表页右上角齿轮图标）→ **模型管理** → 添加你的 API 连接：
   - **名称**：给连接起个名字
   - **Base URL**：API 地址（如 `https://api.example.com/v1`）
   - **API Key**：你的 API 密钥
   - **模型名称**：要使用的模型（如 `gpt-4o`）

## 项目结构

```
app/src/main/java/com/phoneapp/aichat/
├── data/
│   ├── local/          # Room 实体、DAO、数据库
│   ├── remote/         # Retrofit API、SSE 流式解析、DTO
│   └── repository/     # 仓库实现
├── domain/
│   └── repository/     # 仓库接口
├── di/                 # Hilt 依赖注入模块
├── service/            # ChatService（流式逻辑）
└── ui/
    ├── component/      # MarkdownText、MessageBubble、MathBlock
    ├── navigation/     # 导航图
    ├── screen/
    │   ├── chat/       # 聊天页 + ViewModel
    │   ├── conversation/ # 会话列表
    │   ├── model/      # 模型管理
    │   └── settings/   # 设置（模型 + 角色管理）
    └── theme/          # Material 3 主题
```

## API 兼容性

本应用兼容所有 OpenAI 兼容的 Chat Completions API：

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

## 参与贡献

欢迎提交 Pull Request！

## 开源协议

本项目基于 [MIT License](LICENSE) 开源。
