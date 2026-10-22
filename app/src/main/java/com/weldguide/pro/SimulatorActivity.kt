package com.weldguide.pro

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import android.webkit.ValueCallback
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient

/**
 * Offline KCP2 / KSS training simulator.
 * This Activity loads only bundled assets; it has no connection to a real robot.
 */
class SimulatorActivity : Activity() {
    private var simulatorView: WebView? = null
    private var fileChooserCallback: ValueCallback<Array<Uri>>? = null
    private var pendingExportText: String? = null

    companion object {
        private const val FILE_PICKER_REQUEST = 4217
        private const val SAVE_FILE_REQUEST = 4218
    }

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE

        val webView = WebView(this)
        simulatorView = webView
        webView.setBackgroundColor(0xff171c22.toInt())

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
            allowContentAccess = true
            cacheMode = WebSettings.LOAD_DEFAULT
            mediaPlaybackRequiresUserGesture = true
        }
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val url = request?.url ?: return true
                // Keep the JavaScript bridge confined to the bundled offline simulator.
                return url.scheme != "file" || !url.path.orEmpty().startsWith("/android_asset/simulator/")
            }
        }
        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                this@SimulatorActivity.fileChooserCallback?.onReceiveValue(null)
                this@SimulatorActivity.fileChooserCallback = filePathCallback
                return try {
                    // .SRC files may not have a registered MIME type on Android.
                    val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "*/*"
                    }
                    startActivityForResult(intent, FILE_PICKER_REQUEST)
                    true
                } catch (_: Exception) {
                    this@SimulatorActivity.fileChooserCallback?.onReceiveValue(null)
                    this@SimulatorActivity.fileChooserCallback = null
                    false
                }
            }
        }
        webView.addJavascriptInterface(SimulatorBridge(), "WeldGuideAndroid")
        setContentView(webView)
        webView.loadUrl("file:///android_asset/simulator/index.html")
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == FILE_PICKER_REQUEST) {
            val callback = fileChooserCallback
            fileChooserCallback = null
            val uri = if (resultCode == RESULT_OK) data?.data else null
            callback?.onReceiveValue(if (uri != null) arrayOf(uri) else null)
        } else if (requestCode == SAVE_FILE_REQUEST) {
            val source = pendingExportText
            pendingExportText = null
            val uri = if (resultCode == RESULT_OK) data?.data else null
            if (source != null && uri != null) {
                try {
                    contentResolver.openOutputStream(uri, "wt")?.use {
                        it.write(source.toByteArray(Charsets.UTF_8))
                    } ?: throw IllegalStateException("Unable to open the selected destination")
                    Toast.makeText(this, "KRL-файл сохранён", Toast.LENGTH_LONG).show()
                } catch (_: Exception) {
                    Toast.makeText(this, "Не удалось сохранить KRL-файл", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private inner class SimulatorBridge {
        @JavascriptInterface
        fun exportSource(source: String) {
            runOnUiThread {
                if (source.length > 65536) {
                    Toast.makeText(this@SimulatorActivity, "Файл больше 64 КБ", Toast.LENGTH_LONG).show()
                    return@runOnUiThread
                }
                pendingExportText = source
                try {
                    val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TITLE, "TRAINER_TEST.SRC")
                    }
                    startActivityForResult(intent, SAVE_FILE_REQUEST)
                } catch (_: Exception) {
                    pendingExportText = null
                    Toast.makeText(this@SimulatorActivity, "Нет приложения для сохранения файла", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        val view = simulatorView
        if (view?.canGoBack() == true) {
            view.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        fileChooserCallback?.onReceiveValue(null)
        fileChooserCallback = null
        simulatorView?.apply {
            stopLoading()
            loadUrl("about:blank")
            clearHistory()
            removeAllViews()
            destroy()
        }
        simulatorView = null
        super.onDestroy()
    }
}
