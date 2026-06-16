# AI Chat App Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use compose:subagent (recommended) or compose:execute to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a Kotlin + Jetpack Compose Android app for managing AI chat sessions with OpenAI-compatible API support, local model connection management, and message persistence.

**Architecture:** MVVM + Clean Architecture with three layers: UI (Compose screens) → ViewModel → Repository → Data Sources (Room for local storage, Retrofit for API). Hilt for dependency injection, Coroutines + Flow for async.

**Tech Stack:** Kotlin, Jetpack Compose (Material 3), Room, Retrofit, OkHttp SSE, Hilt, Navigation Compose, Coil

---

## File Structure

```
D:\phoneApp\
├── build.gradle.kts                          # Root build file
├── settings.gradle.kts                       # Project settings
├── gradle.properties                         # Gradle properties
├── gradle/
│   └── libs.versions.toml                    # Version catalog
├── app/
│   ├── build.gradle.kts                      # App module build file
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/phoneapp/aichat/
│           ├── AiChatApp.kt                  # Application class
│           ├── MainActivity.kt               # Single activity
│           ├── di/
│           │   ├── AppModule.kt              # Hilt app-level bindings
│           │   └── DatabaseModule.kt         # Room + DAO providers
│           ├── data/
│           │   ├── local/
│           │   │   ├── entity/
│           │   │   │   ├── ModelConnectionEntity.kt
│           │   │   │   ├── ConversationEntity.kt
│           │   │   │   └── MessageEntity.kt
│           │   │   ├── dao/
│           │   │   │   ├── ModelConnectionDao.kt
│           │   │   │   ├── ConversationDao.kt
│           │   │   │   └── MessageDao.kt
│           │   │   └── AppDatabase.kt
│           │   ├── remote/
│           │   │   ├── ChatApiService.kt
│           │   │   ├── dto/
│           │   │   │   ├── ChatRequest.kt
│           │   │   │   └── ChatResponse.kt
│           │   │   └── SseStreamParser.kt
│           │   └── repository/
│           │       ├── ConversationRepositoryImpl.kt
│           │       ├── MessageRepositoryImpl.kt
│           │       └── ModelConnectionRepositoryImpl.kt
│           ├── domain/
│           │   └── repository/
│           │       ├── ConversationRepository.kt
│           │       ├── MessageRepository.kt
│           │       └── ModelConnectionRepository.kt
│           └── ui/
│               ├── theme/
│               │   ├── Color.kt
│               │   ├── Theme.kt
│               │   └── Type.kt
│               ├── navigation/
│               │   └── AppNavigation.kt
│               ├── screen/
│               │   ├── conversation/
│               │   │   ├── ConversationListScreen.kt
│               │   │   └── ConversationListViewModel.kt
│               │   ├── chat/
│               │   │   ├── ChatScreen.kt
│               │   │   └── ChatViewModel.kt
│               │   ├── model/
│               │   │   ├── ModelManageScreen.kt
│               │   │   ├── ModelEditScreen.kt
│               │   │   └── ModelManageViewModel.kt
│               │   └── settings/
│               │       └── SettingsScreen.kt
│               └── component/
│                   ├── MessageBubble.kt
│                   └── MarkdownText.kt
```

---

## Task 1: Project Scaffolding — Gradle, Manifest, Version Catalog

**Covers:** S5 (tech stack setup)

**Files:**
- Create: `D:\phoneApp\settings.gradle.kts`
- Create: `D:\phoneApp\build.gradle.kts`
- Create: `D:\phoneApp\gradle.properties`
- Create: `D:\phoneApp\gradle\libs.versions.toml`
- Create: `D:\phoneApp\app\build.gradle.kts`
- Create: `D:\phoneApp\app\src\main\AndroidManifest.xml`

- [ ] **Step 1: Create settings.gradle.kts**

```kotlin
// settings.gradle.kts
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolution {
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "AiChat"
include(":app")
```

- [ ] **Step 2: Create gradle.properties**

```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
android.nonTransitiveRClass=true
```

- [ ] **Step 3: Create version catalog at gradle/libs.versions.toml**

```toml
[versions]
agp = "8.5.0"
kotlin = "2.0.0"
coreKtx = "1.13.1"
lifecycleRuntime = "2.8.3"
activityCompose = "1.9.0"
composeBom = "2024.06.00"
navigation = "2.7.7"
room = "2.6.1"
hilt = "2.51.1"
hiltNavigationCompose = "1.2.0"
retrofit = "2.11.0"
okhttp = "4.12.0"
coroutines = "1.8.1"
coil = "2.7.0"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycleRuntime" }
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycleRuntime" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-material-icons-extended = { group = "androidx.compose.material", name = "material-icons-extended" }
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigation" }
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-android-compiler = { group = "com.google.dagger", name = "hilt-android-compiler", version.ref = "hilt" }
hilt-navigation-compose = { group = "androidx.hilt", name = "hilt-navigation-compose", version.ref = "hiltNavigationCompose" }
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
retrofit-converter-gson = { group = "com.squareup.retrofit2", name = "converter-gson", version.ref = "retrofit" }
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
okhttp-sse = { group = "com.squareup.okhttp3", name = "okhttp-sse", version.ref = "okhttp" }
okhttp-logging = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "okhttp" }
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "coroutines" }
coil-compose = { group = "io.coil-kt", name = "coil-compose", version.ref = "coil" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
ksp = { id = "com.google.devtools.ksp", version = "2.0.0-1.0.22" }
```

- [ ] **Step 4: Create root build.gradle.kts**

```kotlin
// build.gradle.kts
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
}
```

- [ ] **Step 5: Create app/build.gradle.kts**

```kotlin
// app/build.gradle.kts
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.phoneapp.aichat"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.phoneapp.aichat"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
    ksp {
        arg("room.schemaLocation", "$projectDir/schemas")
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.sse)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.coil.compose)
    debugImplementation(libs.androidx.ui.tooling)
}
```

- [ ] **Step 6: Create AndroidManifest.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <uses-permission android:name="android.permission.INTERNET" />
    <application
        android:name=".AiChatApp"
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="AI Chat"
        android:supportsRtl="true"
        android:theme="@style/Theme.AiChat">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:theme="@style/Theme.AiChat">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

- [ ] **Step 7: Create app/src/main/res/values/themes.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.AiChat" parent="android:Theme.Material.Light.NoActionBar" />
</resources>
```

- [ ] **Step 8: Commit**

```bash
git init && git add -A && git commit -m "chore: scaffold Android project with Gradle, version catalog, and manifest"
```

---

## Task 2: Data Layer — Room Entities, DAOs, Database

**Covers:** S2 (data models)

**Files:**
- Create: `app/src/main/java/com/phoneapp/aichat/data/local/entity/ModelConnectionEntity.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/data/local/entity/ConversationEntity.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/data/local/entity/MessageEntity.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/data/local/dao/ModelConnectionDao.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/data/local/dao/ConversationDao.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/data/local/dao/MessageDao.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/data/local/AppDatabase.kt`

- [ ] **Step 1: Create ModelConnectionEntity**

```kotlin
package com.phoneapp.aichat.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "model_connections")
data class ModelConnectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val baseUrl: String,
    val apiKey: String,
    val modelName: String,
    val createdAt: Long = System.currentTimeMillis()
)
```

- [ ] **Step 2: Create ConversationEntity**

```kotlin
package com.phoneapp.aichat.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val modelConnectionId: Long,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
```

- [ ] **Step 3: Create MessageEntity**

```kotlin
package com.phoneapp.aichat.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val conversationId: Long,
    val role: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
```

- [ ] **Step 4: Create ModelConnectionDao**

```kotlin
package com.phoneapp.aichat.data.local.dao

import androidx.room.*
import com.phoneapp.aichat.data.local.entity.ModelConnectionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ModelConnectionDao {
    @Query("SELECT * FROM model_connections ORDER BY createdAt DESC")
    fun getAll(): Flow<List<ModelConnectionEntity>>

    @Query("SELECT * FROM model_connections WHERE id = :id")
    suspend fun getById(id: Long): ModelConnectionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ModelConnectionEntity): Long

    @Update
    suspend fun update(entity: ModelConnectionEntity)

    @Query("DELETE FROM model_connections WHERE id = :id")
    suspend fun deleteById(id: Long)
}
```

- [ ] **Step 5: Create ConversationDao**

```kotlin
package com.phoneapp.aichat.data.local.dao

import androidx.room.*
import com.phoneapp.aichat.data.local.entity.ConversationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ConversationDao {
    @Query("SELECT * FROM conversations ORDER BY updatedAt DESC")
    fun getAll(): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM conversations WHERE id = :id")
    suspend fun getById(id: Long): ConversationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ConversationEntity): Long

    @Query("UPDATE conversations SET title = :title, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateTitle(id: Long, title: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE conversations SET updatedAt = :updatedAt WHERE id = :id")
    suspend fun touch(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM conversations WHERE id = :id")
    suspend fun deleteById(id: Long)
}
```

- [ ] **Step 6: Create MessageDao**

```kotlin
package com.phoneapp.aichat.data.local.dao

import androidx.room.*
import com.phoneapp.aichat.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    fun getByConversationId(conversationId: Long): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: MessageEntity): Long

    @Query("DELETE FROM messages WHERE conversationId = :conversationId")
    suspend fun deleteByConversationId(conversationId: Long)

    @Query("DELETE FROM messages")
    suspend fun deleteAll()
}
```

- [ ] **Step 7: Create AppDatabase**

```kotlin
package com.phoneapp.aichat.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.phoneapp.aichat.data.local.dao.ConversationDao
import com.phoneapp.aichat.data.local.dao.MessageDao
import com.phoneapp.aichat.data.local.dao.ModelConnectionDao
import com.phoneapp.aichat.data.local.entity.ConversationEntity
import com.phoneapp.aichat.data.local.entity.MessageEntity
import com.phoneapp.aichat.data.local.entity.ModelConnectionEntity

@Database(
    entities = [ModelConnectionEntity::class, ConversationEntity::class, MessageEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun modelConnectionDao(): ModelConnectionDao
    abstract fun conversationDao(): ConversationDao
    abstract fun messageDao(): MessageDao
}
```

- [ ] **Step 8: Commit**

```bash
git add -A && git commit -m "feat: add Room entities, DAOs, and AppDatabase"
```

---

## Task 3: Network Layer — API, DTOs, SSE Streaming

**Covers:** S6 (API interaction)

**Files:**
- Create: `app/src/main/java/com/phoneapp/aichat/data/remote/dto/ChatRequest.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/data/remote/dto/ChatResponse.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/data/remote/ChatApiService.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/data/remote/SseStreamParser.kt`

- [ ] **Step 1: Create ChatRequest DTO**

```kotlin
package com.phoneapp.aichat.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val stream: Boolean = true
)

data class ChatMessage(
    val role: String,
    val content: String
)
```

- [ ] **Step 2: Create ChatResponse DTO**

```kotlin
package com.phoneapp.aichat.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ChatResponse(
    val id: String?,
    val choices: List<Choice>?
)

data class Choice(
    val delta: Delta?,
    val message: Delta?
)

data class Delta(
    val content: String?,
    val role: String?
)
```

- [ ] **Step 3: Create ChatApiService (Retrofit, non-streaming fallback)**

```kotlin
package com.phoneapp.aichat.data.remote

import com.phoneapp.aichat.data.remote.dto.ChatRequest
import com.phoneapp.aichat.data.remote.dto.ChatResponse
import retrofit2.http.*

interface ChatApiService {
    @POST("v1/chat/completions")
    suspend fun chatCompletions(
        @Header("Authorization") auth: String,
        @Body request: ChatRequest
    ): ChatResponse
}
```

- [ ] **Step 4: Create SseStreamParser (OkHttp SSE-based streaming)**

```kotlin
package com.phoneapp.aichat.data.remote

import com.google.gson.Gson
import com.phoneapp.aichat.data.remote.dto.ChatRequest
import com.phoneapp.aichat.data.remote.dto.ChatResponse
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.sse.EventSource
import okhttp3.sse.EventSourceListener
import okhttp3.sse.EventSources

class SseStreamParser(private val client: OkHttpClient) {

    private val gson = Gson()

    fun streamChat(
        baseUrl: String,
        apiKey: String,
        request: ChatRequest
    ): Flow<String> = callbackFlow {
        val json = gson.toJson(request.copy(stream = true))
        val body = json.toRequestBody("application/json".toMediaType())

        val url = if (baseUrl.endsWith("/")) "${baseUrl}v1/chat/completions"
                  else "${baseUrl}/v1/chat/completions"

        val httpRequest = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $apiKey")
            .header("Accept", "text/event-stream")
            .post(body)
            .build()

        val factory = EventSources.createFactory(client)

        val listener = object : EventSourceListener() {
            override fun onEvent(eventSource: EventSource, id: String?, type: String?, data: String) {
                if (data == "[DONE]") {
                    close()
                    return
                }
                try {
                    val response = gson.fromJson(data, ChatResponse::class.java)
                    val content = response.choices?.firstOrNull()?.delta?.content
                    if (content != null) {
                        trySend(content)
                    }
                } catch (_: Exception) {}
            }

            override fun onFailure(eventSource: EventSource, t: Throwable?, response: Response?) {
                close(t ?: Exception("SSE connection failed: ${response?.code}"))
            }

            override fun onClosed(eventSource: EventSource) {
                close()
            }
        }

        val eventSource = factory.newEventSource(httpRequest, listener)

        awaitClose {
            eventSource.cancel()
        }
    }
}
```

- [ ] **Step 5: Commit**

```bash
git add -A && git commit -m "feat: add network layer with Retrofit API and SSE streaming"
```

---

## Task 4: Repositories + Hilt DI

**Covers:** S1 (architecture), S5 (tech stack)

**Files:**
- Create: `app/src/main/java/com/phoneapp/aichat/domain/repository/ConversationRepository.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/domain/repository/MessageRepository.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/domain/repository/ModelConnectionRepository.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/data/repository/ConversationRepositoryImpl.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/data/repository/MessageRepositoryImpl.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/data/repository/ModelConnectionRepositoryImpl.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/di/DatabaseModule.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/di/AppModule.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/AiChatApp.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/MainActivity.kt`

- [ ] **Step 1: Create domain repository interfaces**

```kotlin
// domain/repository/ConversationRepository.kt
package com.phoneapp.aichat.domain.repository

import com.phoneapp.aichat.data.local.entity.ConversationEntity
import kotlinx.coroutines.flow.Flow

interface ConversationRepository {
    fun getAll(): Flow<List<ConversationEntity>>
    suspend fun getById(id: Long): ConversationEntity?
    suspend fun create(title: String, modelConnectionId: Long): Long
    suspend fun updateTitle(id: Long, title: String)
    suspend fun touch(id: Long)
    suspend fun delete(id: Long)
}
```

```kotlin
// domain/repository/MessageRepository.kt
package com.phoneapp.aichat.domain.repository

import com.phoneapp.aichat.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

interface MessageRepository {
    fun getByConversationId(conversationId: Long): Flow<List<MessageEntity>>
    suspend fun addMessage(conversationId: Long, role: String, content: String): Long
    suspend fun deleteByConversationId(conversationId: Long)
    suspend fun deleteAll()
}
```

```kotlin
// domain/repository/ModelConnectionRepository.kt
package com.phoneapp.aichat.domain.repository

import com.phoneapp.aichat.data.local.entity.ModelConnectionEntity
import kotlinx.coroutines.flow.Flow

interface ModelConnectionRepository {
    fun getAll(): Flow<List<ModelConnectionEntity>>
    suspend fun getById(id: Long): ModelConnectionEntity?
    suspend fun save(entity: ModelConnectionEntity): Long
    suspend fun update(entity: ModelConnectionEntity)
    suspend fun delete(id: Long)
}
```

- [ ] **Step 2: Create repository implementations**

```kotlin
// data/repository/ConversationRepositoryImpl.kt
package com.phoneapp.aichat.data.repository

import com.phoneapp.aichat.data.local.dao.ConversationDao
import com.phoneapp.aichat.data.local.entity.ConversationEntity
import com.phoneapp.aichat.domain.repository.ConversationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ConversationRepositoryImpl @Inject constructor(
    private val dao: ConversationDao
) : ConversationRepository {
    override fun getAll(): Flow<List<ConversationEntity>> = dao.getAll()
    override suspend fun getById(id: Long): ConversationEntity? = dao.getById(id)
    override suspend fun create(title: String, modelConnectionId: Long): Long =
        dao.insert(ConversationEntity(title = title, modelConnectionId = modelConnectionId))
    override suspend fun updateTitle(id: Long, title: String) = dao.updateTitle(id, title)
    override suspend fun touch(id: Long) = dao.touch(id)
    override suspend fun delete(id: Long) = dao.deleteById(id)
}
```

```kotlin
// data/repository/MessageRepositoryImpl.kt
package com.phoneapp.aichat.data.repository

import com.phoneapp.aichat.data.local.dao.MessageDao
import com.phoneapp.aichat.data.local.entity.MessageEntity
import com.phoneapp.aichat.domain.repository.MessageRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class MessageRepositoryImpl @Inject constructor(
    private val dao: MessageDao
) : MessageRepository {
    override fun getByConversationId(conversationId: Long): Flow<List<MessageEntity>> =
        dao.getByConversationId(conversationId)
    override suspend fun addMessage(conversationId: Long, role: String, content: String): Long =
        dao.insert(MessageEntity(conversationId = conversationId, role = role, content = content))
    override suspend fun deleteByConversationId(conversationId: Long) =
        dao.deleteByConversationId(conversationId)
    override suspend fun deleteAll() = dao.deleteAll()
}
```

```kotlin
// data/repository/ModelConnectionRepositoryImpl.kt
package com.phoneapp.aichat.data.repository

import com.phoneapp.aichat.data.local.dao.ModelConnectionDao
import com.phoneapp.aichat.data.local.entity.ModelConnectionEntity
import com.phoneapp.aichat.domain.repository.ModelConnectionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ModelConnectionRepositoryImpl @Inject constructor(
    private val dao: ModelConnectionDao
) : ModelConnectionRepository {
    override fun getAll(): Flow<List<ModelConnectionEntity>> = dao.getAll()
    override suspend fun getById(id: Long): ModelConnectionEntity? = dao.getById(id)
    override suspend fun save(entity: ModelConnectionEntity): Long = dao.insert(entity)
    override suspend fun update(entity: ModelConnectionEntity) = dao.update(entity)
    override suspend fun delete(id: Long) = dao.deleteById(id)
}
```

- [ ] **Step 3: Create DatabaseModule**

```kotlin
// di/DatabaseModule.kt
package com.phoneapp.aichat.di

import android.content.Context
import androidx.room.Room
import com.phoneapp.aichat.data.local.AppDatabase
import com.phoneapp.aichat.data.local.dao.ConversationDao
import com.phoneapp.aichat.data.local.dao.MessageDao
import com.phoneapp.aichat.data.local.dao.ModelConnectionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "aichat.db").build()

    @Provides fun provideModelConnectionDao(db: AppDatabase): ModelConnectionDao = db.modelConnectionDao()
    @Provides fun provideConversationDao(db: AppDatabase): ConversationDao = db.conversationDao()
    @Provides fun provideMessageDao(db: AppDatabase): MessageDao = db.messageDao()
}
```

- [ ] **Step 4: Create AppModule**

```kotlin
// di/AppModule.kt
package com.phoneapp.aichat.di

import com.phoneapp.aichat.data.local.dao.ConversationDao
import com.phoneapp.aichat.data.local.dao.MessageDao
import com.phoneapp.aichat.data.local.dao.ModelConnectionDao
import com.phoneapp.aichat.data.remote.SseStreamParser
import com.phoneapp.aichat.data.repository.ConversationRepositoryImpl
import com.phoneapp.aichat.data.repository.MessageRepositoryImpl
import com.phoneapp.aichat.data.repository.ModelConnectionRepositoryImpl
import com.phoneapp.aichat.domain.repository.ConversationRepository
import com.phoneapp.aichat.domain.repository.MessageRepository
import com.phoneapp.aichat.domain.repository.ModelConnectionRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

    @Provides
    @Singleton
    fun provideSseStreamParser(client: OkHttpClient): SseStreamParser = SseStreamParser(client)

    @Provides
    @Singleton
    fun provideConversationRepository(dao: ConversationDao): ConversationRepository =
        ConversationRepositoryImpl(dao)

    @Provides
    @Singleton
    fun provideMessageRepository(dao: MessageDao): MessageRepository =
        MessageRepositoryImpl(dao)

    @Provides
    @Singleton
    fun provideModelConnectionRepository(dao: ModelConnectionDao): ModelConnectionRepository =
        ModelConnectionRepositoryImpl(dao)
}
```

- [ ] **Step 5: Create AiChatApp and MainActivity**

```kotlin
// AiChatApp.kt
package com.phoneapp.aichat

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class AiChatApp : Application()
```

```kotlin
// MainActivity.kt
package com.phoneapp.aichat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.phoneapp.aichat.ui.navigation.AppNavigation
import com.phoneapp.aichat.ui.theme.AiChatTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AiChatTheme {
                AppNavigation()
            }
        }
    }
}
```

- [ ] **Step 6: Commit**

```bash
git add -A && git commit -m "feat: add repositories, Hilt DI modules, and app entry points"
```

---

## Task 5: Theme, Navigation, Common Components

**Covers:** S3 (page structure), S4 (navigation)

**Files:**
- Create: `app/src/main/java/com/phoneapp/aichat/ui/theme/Color.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/ui/theme/Theme.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/ui/theme/Type.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/ui/navigation/AppNavigation.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/ui/component/MessageBubble.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/ui/component/MarkdownText.kt`

- [ ] **Step 1: Create Color.kt**

```kotlin
package com.phoneapp.aichat.ui.theme

import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)
val Purple40 = Color(0xFF6650A4)
val PurpleGrey40 = Color(0xFF625B71)
val Pink40 = Color(0xFF7D5260)

val UserBubbleColor = Color(0xFF4A90D9)
val AssistantBubbleColor = Color(0xFFF0F0F0)
```

- [ ] **Step 2: Create Type.kt**

```kotlin
package com.phoneapp.aichat.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Typography = Typography(
    bodyLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp),
    labelSmall = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp)
)
```

- [ ] **Step 3: Create Theme.kt**

```kotlin
package com.phoneapp.aichat.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(primary = Purple80, secondary = PurpleGrey80, tertiary = Pink80)
private val LightColorScheme = lightColorScheme(primary = Purple40, secondary = PurpleGrey40, tertiary = Pink40)

@Composable
fun AiChatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
```

- [ ] **Step 4: Create AppNavigation**

```kotlin
package com.phoneapp.aichat.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.phoneapp.aichat.ui.screen.chat.ChatScreen
import com.phoneapp.aichat.ui.screen.conversation.ConversationListScreen
import com.phoneapp.aichat.ui.screen.model.ModelEditScreen
import com.phoneapp.aichat.ui.screen.model.ModelManageScreen
import com.phoneapp.aichat.ui.screen.settings.SettingsScreen

sealed class Screen(val route: String, val title: String, val icon: ImageVector?) {
    data object ConversationList : Screen("conversations", "会话", Icons.Default.Chat)
    data object ModelManage : Screen("models", "模型", Icons.Default.Settings)
    data object Chat : Screen("chat/{conversationId}/{modelConnectionId}", null, null) {
        fun createRoute(conversationId: Long, modelConnectionId: Long) = "chat/$conversationId/$modelConnectionId"
    }
    data object ModelEdit : Screen("model_edit/{modelId}", null, null) {
        fun createRoute(modelId: Long = -1L) = "model_edit/$modelId"
    }
    data object Settings : Screen("settings", null, null)
}

val bottomNavItems = listOf(Screen.ConversationList, Screen.ModelManage)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = currentDestination?.hierarchy?.any { dest ->
        bottomNavItems.any { it.route == dest.route }
    } == true

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon!!, contentDescription = screen.title) },
                            label = { Text(screen.title!!) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(navController = navController, startDestination = Screen.ConversationList.route, modifier = Modifier.padding(innerPadding)) {
            composable(Screen.ConversationList.route) {
                ConversationListScreen(
                    onConversationClick = { conv -> navController.navigate(Screen.Chat.createRoute(conv.id, conv.modelConnectionId)) },
                    onSettingsClick = { navController.navigate(Screen.Settings.route) }
                )
            }
            composable(Screen.ModelManage.route) {
                ModelManageScreen(
                    onEditModel = { modelId -> navController.navigate(Screen.ModelEdit.createRoute(modelId)) },
                    onAddModel = { navController.navigate(Screen.ModelEdit.createRoute()) }
                )
            }
            composable(
                route = Screen.Chat.route,
                arguments = listOf(
                    navArgument("conversationId") { type = NavType.LongType },
                    navArgument("modelConnectionId") { type = NavType.LongType }
                )
            ) {
                ChatScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = Screen.ModelEdit.route,
                arguments = listOf(navArgument("modelId") { type = NavType.LongType; defaultValue = -1L })
            ) {
                ModelEditScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.Settings.route) {
                SettingsScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
```

- [ ] **Step 5: Create MessageBubble component**

```kotlin
package com.phoneapp.aichat.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.phoneapp.aichat.ui.theme.AssistantBubbleColor
import com.phoneapp.aichat.ui.theme.UserBubbleColor

@Composable
fun MessageBubble(role: String, content: String, modifier: Modifier = Modifier) {
    val isUser = role == "user"
    val bubbleColor = if (isUser) UserBubbleColor else AssistantBubbleColor
    val textColor = if (isUser) Color.White else Color.Black
    val alignment = if (isUser) Arrangement.End else Arrangement.Start

    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = alignment
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(bubbleColor)
                .padding(12.dp)
        ) {
            Text(text = content, color = textColor, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
```

- [ ] **Step 6: Create MarkdownText component (basic implementation)**

```kotlin
package com.phoneapp.aichat.ui.component

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MarkdownText(text: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        val parts = text.split("```")
        parts.forEachIndexed { index, part ->
            if (index % 2 == 0) {
                if (part.isNotBlank()) {
                    Text(text = part.trim(), style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF1E1E1E)
                ) {
                    Text(
                        text = part.trim(),
                        modifier = Modifier.padding(12.dp).horizontalScroll(rememberScrollState()),
                        color = Color(0xFFD4D4D4),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
```

- [ ] **Step 7: Commit**

```bash
git add -A && git commit -m "feat: add Material 3 theme, navigation, and common UI components"
```

---

## Task 6: Conversation List Screen

**Covers:** S3 (page structure)

**Files:**
- Create: `app/src/main/java/com/phoneapp/aichat/ui/screen/conversation/ConversationListViewModel.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/ui/screen/conversation/ConversationListScreen.kt`

- [ ] **Step 1: Create ConversationListViewModel**

```kotlin
package com.phoneapp.aichat.ui.screen.conversation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phoneapp.aichat.data.local.entity.ConversationEntity
import com.phoneapp.aichat.data.local.entity.ModelConnectionEntity
import com.phoneapp.aichat.domain.repository.ConversationRepository
import com.phoneapp.aichat.domain.repository.ModelConnectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConversationListViewModel @Inject constructor(
    private val conversationRepository: ConversationRepository,
    private val modelConnectionRepository: ModelConnectionRepository
) : ViewModel() {

    val conversations: StateFlow<List<ConversationEntity>> =
        conversationRepository.getAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val models: StateFlow<List<ModelConnectionEntity>> =
        modelConnectionRepository.getAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun createConversation(title: String, modelConnectionId: Long, onCreated: (Long) -> Unit) {
        viewModelScope.launch {
            val id = conversationRepository.create(title, modelConnectionId)
            onCreated(id)
        }
    }

    fun deleteConversation(id: Long) {
        viewModelScope.launch { conversationRepository.delete(id) }
    }

    fun renameConversation(id: Long, newTitle: String) {
        viewModelScope.launch { conversationRepository.updateTitle(id, newTitle) }
    }
}
```

- [ ] **Step 2: Create ConversationListScreen**

```kotlin
package com.phoneapp.aichat.ui.screen.conversation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phoneapp.aichat.data.local.entity.ConversationEntity
import com.phoneapp.aichat.data.local.entity.ModelConnectionEntity
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationListScreen(
    onConversationClick: (ConversationEntity) -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: ConversationListViewModel = hiltViewModel()
) {
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val models by viewModel.models.collectAsStateWithLifecycle()
    var showNewDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf<ConversationEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("会话") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showNewDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "新建会话")
            }
        }
    ) { padding ->
        if (conversations.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("暂无会话，点击右下角新建", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding)) {
                items(conversations, key = { it.id }) { conversation ->
                    ConversationItem(
                        conversation = conversation,
                        models = models,
                        onClick = { onConversationClick(conversation) },
                        onDelete = { viewModel.deleteConversation(conversation.id) },
                        onRename = { showRenameDialog = conversation }
                    )
                }
            }
        }
    }

    if (showNewDialog) {
        NewConversationDialog(
            models = models,
            onDismiss = { showNewDialog = false },
            onCreate = { title, modelId ->
                viewModel.createConversation(title, modelId) { /* navigation handled by caller */ }
                showNewDialog = false
            }
        )
    }

    showRenameDialog?.let { conv ->
        RenameDialog(
            currentTitle = conv.title,
            onDismiss = { showRenameDialog = null },
            onConfirm = { newTitle ->
                viewModel.renameConversation(conv.id, newTitle)
                showRenameDialog = null
            }
        )
    }
}

@Composable
private fun ConversationItem(
    conversation: ConversationEntity,
    models: List<ModelConnectionEntity>,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onRename: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val modelName = models.find { it.id == conversation.modelConnectionId }?.name ?: "未知模型"
    val dateFormat = remember { SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()) }

    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        headlineContent = {
            Text(conversation.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        supportingContent = {
            Text(modelName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(dateFormat.format(Date(conversation.updatedAt)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "更多")
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(text = { Text("重命名") }, onClick = { showMenu = false; onRename() })
                        DropdownMenuItem(text = { Text("删除") }, onClick = { showMenu = false; onDelete() })
                    }
                }
            }
        }
    )
}

@Composable
private fun NewConversationDialog(
    models: List<ModelConnectionEntity>,
    onDismiss: () -> Unit,
    onCreate: (String, Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedModel by remember { mutableStateOf(models.firstOrNull()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("新建会话") },
        text = {
            Column {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("会话标题") }, singleLine = true)
                Spacer(modifier = Modifier.height(8.dp))
                if (models.isNotEmpty()) {
                    Text("选择模型:", style = MaterialTheme.typography.labelMedium)
                    models.forEach { model ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { selectedModel = model }.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selectedModel?.id == model.id, onClick = { selectedModel = model })
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(model.name)
                        }
                    }
                } else {
                    Text("请先在「模型」页面添加模型连接", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (title.isNotBlank() && selectedModel != null) onCreate(title, selectedModel!!.id) },
                enabled = title.isNotBlank() && selectedModel != null
            ) { Text("创建") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
private fun RenameDialog(currentTitle: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var title by remember { mutableStateOf(currentTitle) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("重命名") },
        text = { OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("新标题") }, singleLine = true) },
        confirmButton = { TextButton(onClick = { if (title.isNotBlank()) onConfirm(title) }) { Text("确定") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}
```

- [ ] **Step 3: Commit**

```bash
git add -A && git commit -m "feat: add conversation list screen with create, rename, delete"
```

---

## Task 7: Chat Screen with Streaming

**Covers:** S3 (page structure), S6 (API interaction)

**Files:**
- Create: `app/src/main/java/com/phoneapp/aichat/ui/screen/chat/ChatViewModel.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/ui/screen/chat/ChatScreen.kt`

- [ ] **Step 1: Create ChatViewModel**

```kotlin
package com.phoneapp.aichat.ui.screen.chat

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phoneapp.aichat.data.local.entity.MessageEntity
import com.phoneapp.aichat.data.local.entity.ModelConnectionEntity
import com.phoneapp.aichat.data.remote.SseStreamParser
import com.phoneapp.aichat.data.remote.dto.ChatMessage
import com.phoneapp.aichat.data.remote.dto.ChatRequest
import com.phoneapp.aichat.domain.repository.ConversationRepository
import com.phoneapp.aichat.domain.repository.MessageRepository
import com.phoneapp.aichat.domain.repository.ModelConnectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val messageRepository: MessageRepository,
    private val conversationRepository: ConversationRepository,
    private val modelConnectionRepository: ModelConnectionRepository,
    private val sseStreamParser: SseStreamParser
) : ViewModel() {

    private val conversationId: Long = savedStateHandle["conversationId"]!!
    private val modelConnectionId: Long = savedStateHandle["modelConnectionId"]!!

    val messages: StateFlow<List<MessageEntity>> =
        messageRepository.getByConversationId(conversationId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _modelConnection = MutableStateFlow<ModelConnectionEntity?>(null)
    val modelConnection: StateFlow<ModelConnectionEntity?> = _modelConnection.asStateFlow()

    private val _isStreaming = MutableStateFlow(false)
    val isStreaming: StateFlow<Boolean> = _isStreaming.asStateFlow()

    private val _streamingContent = MutableStateFlow("")
    val streamingContent: StateFlow<String> = _streamingContent.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        viewModelScope.launch {
            _modelConnection.value = modelConnectionRepository.getById(modelConnectionId)
        }
    }

    fun sendMessage(content: String) {
        val conn = _modelConnection.value ?: return
        viewModelScope.launch {
            _error.value = null
            messageRepository.addMessage(conversationId, "user", content)
            conversationRepository.touch(conversationId)

            val history = messages.value.map { ChatMessage(role = it.role, content = it.content) } +
                ChatMessage(role = "user", content = content)

            val request = ChatRequest(model = conn.modelName, messages = history, stream = true)

            _isStreaming.value = true
            _streamingContent.value = ""

            try {
                val fullContent = StringBuilder()
                sseStreamParser.streamChat(conn.baseUrl, conn.apiKey, request).collect { chunk ->
                    fullContent.append(chunk)
                    _streamingContent.value = fullContent.toString()
                }
                if (fullContent.isNotEmpty()) {
                    messageRepository.addMessage(conversationId, "assistant", fullContent.toString())
                    conversationRepository.touch(conversationId)
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "请求失败"
                if (_streamingContent.value.isNotEmpty()) {
                    messageRepository.addMessage(conversationId, "assistant", _streamingContent.value)
                }
            } finally {
                _isStreaming.value = false
                _streamingContent.value = ""
            }
        }
    }

    fun clearError() { _error.value = null }
}
```

- [ ] **Step 2: Create ChatScreen**

```kotlin
package com.phoneapp.aichat.ui.screen.chat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phoneapp.aichat.ui.component.MarkdownText
import com.phoneapp.aichat.ui.component.MessageBubble
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    onBack: () -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val modelConnection by viewModel.modelConnection.collectAsStateWithLifecycle()
    val isStreaming by viewModel.isStreaming.collectAsStateWithLifecycle()
    val streamingContent by viewModel.streamingContent.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(messages.size, streamingContent) {
        if (messages.isNotEmpty() || streamingContent.isNotEmpty()) {
            listState.animateScrollToItem((messages.size + if (streamingContent.isNotEmpty()) 1 else 0) - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(modelConnection?.name ?: "聊天") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(messages, key = { it.id }) { message ->
                    if (message.role == "user") {
                        MessageBubble(role = "user", content = message.content)
                    } else {
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
                            Box(modifier = Modifier.widthIn(max = 300.dp)) {
                                MarkdownText(text = message.content)
                            }
                        }
                    }
                }

                if (isStreaming && streamingContent.isNotEmpty()) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
                            Box(modifier = Modifier.widthIn(max = 300.dp)) {
                                MarkdownText(text = streamingContent)
                            }
                        }
                    }
                }
            }

            error?.let { errorMsg ->
                Text(
                    text = errorMsg,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("输入消息...") },
                    maxLines = 4,
                    enabled = !isStreaming
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            viewModel.sendMessage(inputText.trim())
                            inputText = ""
                        }
                    },
                    enabled = inputText.isNotBlank() && !isStreaming
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "发送")
                }
            }
        }
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add -A && git commit -m "feat: add chat screen with SSE streaming and markdown rendering"
```

---

## Task 8: Model Management Screens

**Covers:** S3 (page structure)

**Files:**
- Create: `app/src/main/java/com/phoneapp/aichat/ui/screen/model/ModelManageViewModel.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/ui/screen/model/ModelManageScreen.kt`
- Create: `app/src/main/java/com/phoneapp/aichat/ui/screen/model/ModelEditScreen.kt`

- [ ] **Step 1: Create ModelManageViewModel**

```kotlin
package com.phoneapp.aichat.ui.screen.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phoneapp.aichat.data.local.entity.ModelConnectionEntity
import com.phoneapp.aichat.domain.repository.ModelConnectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ModelManageViewModel @Inject constructor(
    private val repository: ModelConnectionRepository
) : ViewModel() {

    val models: StateFlow<List<ModelConnectionEntity>> =
        repository.getAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _editingModel = MutableStateFlow<ModelConnectionEntity?>(null)
    val editingModel: StateFlow<ModelConnectionEntity?> = _editingModel.asStateFlow()

    fun loadModel(id: Long) {
        viewModelScope.launch {
            _editingModel.value = if (id == -1L) null else repository.getById(id)
        }
    }

    fun saveModel(name: String, baseUrl: String, apiKey: String, modelName: String, existingId: Long?, onDone: () -> Unit) {
        viewModelScope.launch {
            if (existingId != null && existingId != -1L) {
                repository.update(ModelConnectionEntity(id = existingId, name = name, baseUrl = baseUrl.trimEnd('/'), apiKey = apiKey, modelName = modelName))
            } else {
                repository.save(ModelConnectionEntity(name = name, baseUrl = baseUrl.trimEnd('/'), apiKey = apiKey, modelName = modelName))
            }
            onDone()
        }
    }

    fun deleteModel(id: Long) {
        viewModelScope.launch { repository.delete(id) }
    }
}
```

- [ ] **Step 2: Create ModelManageScreen**

```kotlin
package com.phoneapp.aichat.ui.screen.model

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phoneapp.aichat.data.local.entity.ModelConnectionEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModelManageScreen(
    onEditModel: (Long) -> Unit,
    onAddModel: () -> Unit,
    viewModel: ModelManageViewModel = hiltViewModel()
) {
    val models by viewModel.models.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf<ModelConnectionEntity?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("模型管理") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddModel) {
                Icon(Icons.Default.Add, contentDescription = "添加模型")
            }
        }
    ) { padding ->
        if (models.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("暂无模型连接，点击右下角添加", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding)) {
                items(models, key = { it.id }) { model ->
                    ListItem(
                        modifier = Modifier.clickable { onEditModel(model.id) },
                        headlineContent = { Text(model.name) },
                        supportingContent = {
                            Column {
                                Text(model.modelName, style = MaterialTheme.typography.bodySmall)
                                Text(model.baseUrl, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        },
                        trailingContent = {
                            IconButton(onClick = { showDeleteDialog = model }) {
                                Icon(Icons.Default.Delete, contentDescription = "删除", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    )
                }
            }
        }
    }

    showDeleteDialog?.let { model ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("删除模型") },
            text = { Text("确定删除「${model.name}」？") },
            confirmButton = { TextButton(onClick = { viewModel.deleteModel(model.id); showDeleteDialog = null }) { Text("删除") } },
            dismissButton = { TextButton(onClick = { showDeleteDialog = null }) { Text("取消") } }
        )
    }
}
```

- [ ] **Step 3: Create ModelEditScreen**

```kotlin
package com.phoneapp.aichat.ui.screen.model

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModelEditScreen(
    onBack: () -> Unit,
    viewModel: ModelManageViewModel = hiltViewModel()
) {
    val editingModel by viewModel.editingModel.collectAsStateWithLifecycle()

    var name by remember { mutableStateOf("") }
    var baseUrl by remember { mutableStateOf("") }
    var apiKey by remember { mutableStateOf("") }
    var modelName by remember { mutableStateOf("") }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(editingModel) {
        if (!initialized) {
            editingModel?.let {
                name = it.name
                baseUrl = it.baseUrl
                apiKey = it.apiKey
                modelName = it.modelName
            }
            initialized = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (editingModel != null) "编辑模型" else "添加模型") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("连接名称") },
                placeholder = { Text("如：小米tokenplan") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = baseUrl,
                onValueChange = { baseUrl = it },
                label = { Text("Base URL") },
                placeholder = { Text("https://api.example.com") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it },
                label = { Text("API Key") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = modelName,
                onValueChange = { modelName = it },
                label = { Text("模型名称") },
                placeholder = { Text("如：gpt-4o") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = {
                    viewModel.saveModel(name, baseUrl, apiKey, modelName, editingModel?.id, onBack)
                },
                enabled = name.isNotBlank() && baseUrl.isNotBlank() && apiKey.isNotBlank() && modelName.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("保存")
            }
        }
    }
}
```

- [ ] **Step 4: Commit**

```bash
git add -A && git commit -m "feat: add model management screens with CRUD operations"
```

---

## Task 9: Settings Screen + Final Polish

**Covers:** S3 (page structure)

**Files:**
- Create: `app/src/main/java/com/phoneapp/aichat/ui/screen/settings/SettingsScreen.kt`

- [ ] **Step 1: Create SettingsScreen**

```kotlin
package com.phoneapp.aichat.ui.screen.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phoneapp.aichat.domain.repository.MessageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val messageRepository: MessageRepository
) : ViewModel() {
    fun clearAllMessages(onDone: () -> Unit) {
        viewModelScope.launch {
            messageRepository.deleteAll()
            onDone()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    var showClearDialog by remember { mutableStateOf(false) }
    var cleared by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设置") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            ListItem(
                headlineContent = { Text("清除所有聊天记录") },
                supportingContent = { Text("删除所有会话中的消息") },
                trailingContent = {
                    IconButton(onClick = { showClearDialog = true }) {
                        Icon(Icons.Default.DeleteForever, contentDescription = "清除", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
            HorizontalDivider()
            ListItem(
                headlineContent = { Text("关于") },
                supportingContent = { Text("AI Chat v1.0") }
            )
            if (cleared) {
                Text("已清除", color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(16.dp))
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("清除所有聊天记录") },
            text = { Text("此操作不可撤销，确定继续？") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearAllMessages { cleared = true }
                    showClearDialog = false
                }) { Text("清除") }
            },
            dismissButton = { TextButton(onClick = { showClearDialog = false }) { Text("取消") } }
        )
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add -A && git commit -m "feat: add settings screen with clear data option"
```

---

## Task 10: Build Verification

**Covers:** All (integration verification)

- [ ] **Step 1: Verify project builds**

Run: `./gradlew assembleDebug` (or `gradlew.bat assembleDebug` on Windows)
Expected: BUILD SUCCESSFUL

- [ ] **Step 2: Fix any compilation errors if found**

Review error output and fix issues in source files.

- [ ] **Step 3: Final commit if fixes needed**

```bash
git add -A && git commit -m "fix: resolve build issues"
```
