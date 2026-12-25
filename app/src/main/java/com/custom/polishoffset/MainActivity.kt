package com.custom.polishoffset

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.InputDevice
import android.view.MotionEvent
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.TextView
import kotlin.math.roundToInt

class MainActivity : Activity() {
    private var webView: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            val wv = WebView(this).apply {
                setBackgroundColor(Color.BLACK)
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    allowFileAccess = true
                    cacheMode = WebSettings.LOAD_NO_CACHE
                }
                webViewClient = WebViewClient()
                loadUrl("file:///android_asset/index.html")
            }
            webView = wv
            setContentView(wv)
            wv.isFocusable = true
            wv.isFocusableInTouchMode = true
            wv.requestFocus()
        } catch (e: Exception) {
            val tv = TextView(this).apply {
                text = "啟動錯誤: ${e.message}"
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.BLACK)
                setPadding(40, 40, 40, 40)
            }
            setContentView(tv)
        }
    }

    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_SCROLL &&
            event.isFromSource(InputDevice.SOURCE_ROTARY_ENCODER)
        ) {
            val delta = -event.getAxisValue(MotionEvent.AXIS_SCROLL)
            val steps = delta.roundToInt()
            if (steps != 0) {
                webView?.evaluateJavascript("if(typeof addValue==='function'){addValue($steps);}", null)
            }
            return true
        }
        return super.onGenericMotionEvent(event)
    }
}
