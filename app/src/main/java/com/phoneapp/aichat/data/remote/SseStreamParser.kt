package com.phoneapp.aichat.data.remote

import com.google.gson.Gson
import com.phoneapp.aichat.data.remote.dto.ChatRequest
import com.phoneapp.aichat.data.remote.dto.ChatResponse
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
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

        val base = baseUrl.trimEnd('/')
        val url = if (base.endsWith("/v1")) "$base/chat/completions"
                  else "$base/v1/chat/completions"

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
