package com.example.metroroyale

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        hideSystemBars()

        webView = findViewById(R.id.gameWebView)
        with(webView.settings) {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            allowFileAccess = true
            mediaPlaybackRequiresUserGesture = false
            cacheMode = WebSettings.LOAD_DEFAULT
        }

        webView.addJavascriptInterface(RaidBridge(this), "AndroidRaid")
        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()
        webView.loadUrl("file:///android_asset/index.html")
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemBars()
        }
    }

    private fun hideSystemBars() {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            )
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        }
    }

    private inner class RaidBridge(private val context: Context) {
        private val prefs = context.getSharedPreferences("betametro_stats", Context.MODE_PRIVATE)

        @JavascriptInterface
        fun onRaidFinished(jsonPayload: String) {
            val obj = JSONObject(jsonPayload)
            val outcome = obj.optString("outcome", "NONE")
            val loot = obj.optInt("extractedLoot", 0)
            val kills = obj.optInt("kills", 0)
            val hpLeft = obj.optInt("hpLeft", 0)

            val totalStash = prefs.getInt("stash_loot", 0) + loot.coerceAtLeast(0)
            prefs.edit()
                .putString("last_outcome", outcome)
                .putInt("last_loot", loot)
                .putInt("last_kills", kills)
                .putInt("last_hp", hpLeft)
                .putInt("stash_loot", totalStash)
                .apply()
        }

        @JavascriptInterface
        fun getStashLoot(): Int = prefs.getInt("stash_loot", 0)
    }
}
