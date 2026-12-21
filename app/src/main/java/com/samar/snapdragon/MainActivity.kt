package com.samar.snapdragon

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {
    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            webViewClient = WebViewClient()
            addJavascriptInterface(AndroidBridge(this@MainActivity), "AndroidBridge")
            loadUrl("file:///android_asset/index.html")
        }
        setContentView(webView)
    }

    class AndroidBridge(private val context: Context) {
        @JavascriptInterface
        fun cleanBackgroundApps(): Int {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val packages = am.runningAppProcesses ?: return 0
            var count = 0
            for (info in packages) {
                if (info.processName != context.packageName) {
                    try {
                        am.killBackgroundProcesses(info.processName)
                        count++
                    } catch (_: Exception) {}
                }
            }
            return count
        }
    }
}
