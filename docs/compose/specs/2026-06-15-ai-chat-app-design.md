# AI Chat Android App 设计文档

## [S1] 架构概览

采用 MVVM + Clean Architecture，分三层：

```
UI (Compose) → ViewModel → Repository → Data Source
                                      ├─ Room (本地存储)
                                      └─ Retrofit (API 调用)
```

- 依赖注入：Hilt
- 异步：Kotlin Coroutines + Flow

## [S2] 数据模型

### ModelConnection
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long (PK, auto) | 主键 |
| name | String | 连接名称，如"小米tokenplan" |
| baseUrl | String | API 基础地址 |
| apiKey | String | API 密钥 |
| modelName | String | 模型名称，如"gpt-4o" |
| createdAt | Long | 创建时间戳 |

### Conversation
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long (PK, auto) | 主键 |
| title | String | 会话标题 |
| modelConnectionId | Long (FK) | 关联的模型连接 |
| createdAt | Long | 创建时间戳 |
| updatedAt | Long | 更新时间戳 |

### Message
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long (PK, auto) | 主键 |
| conversationId | Long (FK) | 所属会话 |
| role | String | user / assistant / system |
| content | String | 消息内容 |
| timestamp | Long | 发送时间戳 |

## [S3] 页面结构

### 会话列表页
- 显示所有会话，按 updatedAt 降序
- 支持新建会话、左滑删除、长按重命名
- 点击进入聊天页

### 聊天页
- 流式输出 AI 响应
- Markdown 渲染 + 代码高亮
- 输入框在底部，支持多行
- 选择使用哪个已配置的模型

### 模型管理页
- 列表显示所有已配置的模型连接
- 支持新增、编辑、删除
- 表单：名称、Base URL、API Key、模型名称

### 设置页
- 清除所有数据
- 关于信息

## [S4] 导航结构

底部导航栏两个 Tab：
1. **会话** - 会话列表
2. **模型** - 模型管理

会话详情（聊天页）通过 Navigation Compose push 跳转，不显示底部导航。

## [S5] 技术选型

| 用途 | 库 |
|------|-----|
| UI | Jetpack Compose + Material 3 |
| 本地存储 | Room |
| 网络 | Retrofit + OkHttp |
| DI | Hilt |
| 导航 | Navigation Compose |
| 流式响应 | OkHttp SSE |
| JSON | Kotlinx Serialization / Gson |

## [S6] API 交互

使用 OpenAI Chat Completions 兼容格式：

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

流式响应通过 SSE (Server-Sent Events) 接收，逐 token 更新 UI。

## [S7] 项目结构

```
app/src/main/java/com/phoneapp/aichat/
├── di/                    # Hilt 模块
├── data/
│   ├── local/
│   │   ├── db/            # Room 数据库、DAO
│   │   └── entity/        # 数据实体
│   ├── remote/
│   │   ├── api/           # Retrofit API 接口
│   │   └── dto/           # 网络数据传输对象
│   └── repository/        # Repository 实现
├── domain/
│   ├── model/             # 领域模型
│   └── repository/        # Repository 接口
└── ui/
    ├── navigation/        # 导航配置
    ├── theme/             # Material 3 主题
    ├── screen/
    │   ├── conversation/  # 会话列表页
    │   ├── chat/          # 聊天页
    │   ├── model/         # 模型管理页
    │   └── settings/      # 设置页
    └── component/         # 通用 Compose 组件
```
