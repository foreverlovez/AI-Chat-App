package com.phoneapp.aichat.ui.component

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun MathBlock(latex: String, modifier: Modifier = Modifier) {
    val html = """
        <!DOCTYPE html>
        <html>
        <head>
            <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/katex@0.16.9/dist/katex.min.css">
            <script src="https://cdn.jsdelivr.net/npm/katex@0.16.9/dist/katex.min.js"></script>
            <style>
                body {
                    margin: 0;
                    padding: 8px;
                    background: transparent;
                    overflow: hidden;
                }
                #math {
                    font-size: 16px;
                    text-align: center;
                }
            </style>
        </head>
        <body>
            <div id="math"></div>
            <script>
                try {
                    katex.render("${latex.replace("\\", "\\\\").replace("\"", "\\\"")}", document.getElementById("math"), {
                        displayMode: true,
                        throwOnError: false,
                        output: 'html'
                    });
                } catch(e) {
                    document.getElementById("math").textContent = "${latex.replace("\\", "\\\\").replace("\"", "\\\"")}";
                }
            </script>
        </body>
        </html>
    """.trimIndent()

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                webViewClient = WebViewClient()
                settings.javaScriptEnabled = true
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                setBackgroundColor(0)
                loadDataWithBaseURL("https://cdn.jsdelivr.net/", html, "text/html", "UTF-8", null)
            }
        },
        modifier = modifier.fillMaxWidth().heightIn(min = 50.dp, max = 300.dp)
    )
}

@Composable
fun MathInline(latex: String, modifier: Modifier = Modifier) {
    val html = """
        <!DOCTYPE html>
        <html>
        <head>
            <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/katex@0.16.9/dist/katex.min.css">
            <script src="https://cdn.jsdelivr.net/npm/katex@0.16.9/dist/katex.min.js"></script>
            <style>
                body {
                    margin: 0;
                    padding: 2px 4px;
                    background: transparent;
                    display: inline-block;
                    overflow: hidden;
                }
                #math {
                    font-size: 15px;
                    display: inline;
                }
            </style>
        </head>
        <body>
            <span id="math"></span>
            <script>
                try {
                    katex.render("${latex.replace("\\", "\\\\").replace("\"", "\\\"")}", document.getElementById("math"), {
                        displayMode: false,
                        throwOnError: false,
                        output: 'html'
                    });
                } catch(e) {
                    document.getElementById("math").textContent = "${latex.replace("\\", "\\\\").replace("\"", "\\\"")}";
                }
            </script>
        </body>
        </html>
    """.trimIndent()

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                webViewClient = WebViewClient()
                settings.javaScriptEnabled = true
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                setBackgroundColor(0)
                loadDataWithBaseURL("https://cdn.jsdelivr.net/", html, "text/html", "UTF-8", null)
            }
        },
        modifier = modifier.heightIn(min = 20.dp, max = 50.dp)
    )
}
