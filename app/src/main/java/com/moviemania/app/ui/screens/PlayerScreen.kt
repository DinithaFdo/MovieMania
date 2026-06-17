package com.moviemania.app.ui.screens

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.os.Message
import android.view.KeyEvent
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.moviemania.app.util.Constants
import okhttp3.OkHttpClient
import okhttp3.Request

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PlayerScreen(
    url: String,
    refererUrl: String, 
    onBackPressed: () -> Unit
) {
    val context = LocalContext.current

    // State: FALSE = Playback (Arrows seek), TRUE = Menu (Arrows navigate UI)
    var isMenuMode by remember { mutableStateOf(false) }

    // Timing for Long-Press (Fast Forward)
    var lastKeyTime by remember { mutableStateOf(0L) }
    var lastKeyCode by remember { mutableStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        val focusRequester = remember { FocusRequester() }
        var lastLoadedUrl by remember { mutableStateOf<String?>(null) }

        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setBackgroundColor(AndroidColor.BLACK)

                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        databaseEnabled = true
                        mediaPlaybackRequiresUserGesture = false

                        javaScriptCanOpenWindowsAutomatically = true
                        setSupportMultipleWindows(true)

                        loadWithOverviewMode = true
                        useWideViewPort = true
                        builtInZoomControls = false
                        displayZoomControls = false
                        setSupportZoom(false)

                        // Crucial for allowing video streams to bypass mixed-content blocks
                        mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

                        // PC User Agent for cleaner Desktop Player UI
                        userAgentString = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                    }

                    val cookieManager = CookieManager.getInstance()
                    cookieManager.setAcceptCookie(true)
                    cookieManager.setAcceptThirdPartyCookies(this, true)

                    webChromeClient = object : WebChromeClient() {
                        // Block Ads/Popups
                        override fun onCreateWindow(view: WebView?, isDialog: Boolean, isUserGesture: Boolean, resultMsg: Message?): Boolean {
                            return false
                        }
                        override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean = true
                    }

                    // --- THE NETWORK INTERCEPTOR (Fixes "Media Not Available") ---
                    webViewClient = object : WebViewClient() {
                        
                        override fun shouldInterceptRequest(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): WebResourceResponse? {
                            if (request != null && request.url != null) {
                                val requestUrl = request.url.toString()
                                
                                // Intercept sub-requests targeting the streaming host APIs
                                if (requestUrl.contains("vidsrc") || requestUrl.contains("vidlink") || requestUrl.contains("vixsrc")) {
                                    try {
                                        val client = OkHttpClient.Builder()
                                            .followRedirects(true)
                                            .followSslRedirects(true)
                                            .build()

                                        // Capture existing headers and append our explicit Origin/Referer overrides
                                        val modifiedHeaders = request.requestHeaders?.toMutableMap() ?: mutableMapOf()
                                        modifiedHeaders["Referer"] = refererUrl
                                        modifiedHeaders["Origin"] = refererUrl

                                        val okHttpRequestBuilder = Request.Builder()
                                            .url(requestUrl)
                                            .method(request.method, null) // Pass GET/POST/HEAD dynamically

                                        for ((key, value) in modifiedHeaders) {
                                            okHttpRequestBuilder.addHeader(key, value)
                                        }

                                        // Execute network call synchronously (safe because this runs on a background thread)
                                        val response = client.newCall(okHttpRequestBuilder.build()).execute()
                                        val responseBody = response.body

                                        if (responseBody != null) {
                                            val contentType = response.header("Content-Type", "text/html")
                                            val mimeType = contentType?.substringBefore(";")?.trim() ?: "text/html"
                                            val encoding = if (contentType?.contains("charset=") == true) contentType.substringAfter("charset=").trim() else "UTF-8"

                                            return WebResourceResponse(
                                                mimeType,
                                                encoding,
                                                response.code,
                                                response.message.ifBlank { "OK" },
                                                response.headers.toMap(),
                                                responseBody.byteStream()
                                            )
                                        }
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                }
                            }
                            return super.shouldInterceptRequest(view, request)
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)

                            // Apply UI Cleaners and Custom Auto-play Logic
                            injectCleanerAndStyles(view)
                            injectPlayerLogic(view)
                        }
                    }

                    isFocusable = true
                    isFocusableInTouchMode = true
                    requestFocus()

                    // --- YOUR EXISTING D-PAD LOGIC (Unchanged) ---
                    setOnKeyListener { _, keyCode, event ->
                        if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false

                        fun eval(js: String) { try { evaluateJavascript(js, null) } catch (_: Throwable) {} }

                        when (keyCode) {
                            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                                if (isMenuMode) return@setOnKeyListener false
                                eval("""
                                    (function() {
                                        var overlay = document.querySelector('.plyr__control--overlaid, .vjs-big-play-button, .play-wrapper');
                                        if(overlay && overlay.offsetParent !== null) { overlay.click(); }
                                        else { 
                                            var v = document.querySelector('video');
                                            if(v) { v.paused ? v.play() : v.pause(); }
                                        }
                                    })();
                                """)
                                return@setOnKeyListener true
                            }
                            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT -> {
                                if (isMenuMode) return@setOnKeyListener false
                                val isRight = keyCode == KeyEvent.KEYCODE_DPAD_RIGHT
                                val currentTime = System.currentTimeMillis()
                                val isLongPress = (lastKeyCode == keyCode && (currentTime - lastKeyTime) < 200)
                                lastKeyTime = currentTime
                                lastKeyCode = keyCode
                                val seekAmount = if (isLongPress) 30 else 10
                                val direction = if (isRight) "+" else "-"
                                eval("var v=document.querySelector('video'); if(v) v.currentTime $direction= $seekAmount;")
                                return@setOnKeyListener true
                            }
                            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_MENU, KeyEvent.KEYCODE_SETTINGS -> {
                                if (isMenuMode) return@setOnKeyListener false
                                isMenuMode = true
                                Toast.makeText(context, "Settings Menu", Toast.LENGTH_SHORT).show()
                                eval("var s=document.querySelector('[data-plyr=\"settings\"], .jw-icon-settings'); if(s) s.click();")
                                return@setOnKeyListener true
                            }
                            KeyEvent.KEYCODE_DPAD_DOWN -> {
                                if (isMenuMode) return@setOnKeyListener false
                                isMenuMode = true
                                Toast.makeText(context, "Subtitle Menu", Toast.LENGTH_SHORT).show()
                                eval("var c=document.querySelector('[data-plyr=\"captions\"], .jw-icon-cc'); if(c) c.click();")
                                return@setOnKeyListener true
                            }
                            KeyEvent.KEYCODE_BACK -> {
                                if (isMenuMode) {
                                    isMenuMode = false
                                    Toast.makeText(context, "Playback Mode", Toast.LENGTH_SHORT).show()
                                    eval("""
                                        (function(){ 
                                            document.body.click();
                                            setTimeout(function(){ document.querySelector('video')?.focus(); }, 300);
                                        })();
                                    """)
                                    return@setOnKeyListener true
                                }
                                onBackPressed()
                                return@setOnKeyListener true
                            }
                            else -> false
                        }
                    }

                    // Initial Load: Pass custom headers to the parent frame
                    val initialHeaders = mapOf("Referer" to refererUrl, "Origin" to refererUrl)
                    lastLoadedUrl = url
                    loadUrl(url, initialHeaders)
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .focusRequester(focusRequester),
            update = { webView ->
                if (lastLoadedUrl != url) {
                    val initialHeaders = mapOf("Referer" to refererUrl, "Origin" to refererUrl)
                    lastLoadedUrl = url
                    webView.loadUrl(url, initialHeaders)
                }
            }
        )
        LaunchedEffect(Unit) { focusRequester.requestFocus() }
    }
}

// --- HELPER 1: VISUALS (Hide icons & Add Red Border) ---
private fun injectCleanerAndStyles(view: WebView?) {
    val js = """
        (function() {
            var style = document.createElement('style');
            style.innerHTML = `
                /* HIDE UNWANTED ICONS */
                .plyr__volume, .vjs-volume-panel, .jw-icon-volume, 
                .plyr__controls__item[data-plyr="pip"],          
                .plyr__controls__item[data-plyr="fullscreen"],   
                .vjs-fullscreen-control, .jw-icon-fullscreen,    
                .icon-info, .info-button, [class*="info"],       
                a[href*="imdb"], a[href*="tmdb"]                 
                { display: none !important; }

                /* RED BORDER FOCUS (Netflix Style) */
                :focus { 
                    outline: 4px solid #E50914 !important; 
                    background: rgba(229, 9, 20, 0.3) !important;
                    border-radius: 4px !important;
                    box-shadow: 0 0 10px rgba(0,0,0,0.8) !important;
                }
                
                button, [role="button"] { cursor: pointer !important; }
            `;
            document.head.appendChild(style);
        })();
    """
    view?.evaluateJavascript(js, null)
}

// --- HELPER 2: LOGIC (Auto-Play, Subtitles, Focus Fix) ---
private fun injectPlayerLogic(view: WebView?) {
    val js = """
        (function() {
            setInterval(function() {
                var active = document.activeElement;
                var player = document.querySelector('.plyr, .vjs-tech, video');
                if (player && (active === document.body || !active)) {
                    player.focus();
                }
            }, 2000);

            var setupPlayer = function() {
                var v = document.querySelector('video');
                if(!v) return;

                if(v.paused) {
                    var playBtn = document.querySelector('.plyr__control--overlaid, .vjs-big-play-button');
                    if(playBtn) playBtn.click();
                    else v.play().catch(e => console.log(e));
                }

                var subBtn = document.querySelector('[data-plyr="captions"] + .plyr__menu [role="button"]');
                if(subBtn) subBtn.click();

                var qualityMenu = document.querySelector('[data-plyr="settings"] + .plyr__menu');
                if(qualityMenu) {
                    var autoBtn = Array.from(qualityMenu.querySelectorAll('button')).find(b => b.textContent.includes("Auto"));
                    if(autoBtn) autoBtn.click();
                }
            };

            var checks = 0;
            var interval = setInterval(function() {
                setupPlayer();
                checks++;
                if(checks > 20) clearInterval(interval); 
            }, 500);
        })();
    """
    view?.evaluateJavascript(js, null)
}

@Composable
fun MoviePlayerScreen(
    tmdbId: String,
    onBackPressed: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val app = context.applicationContext as com.moviemania.app.MovieManiaApplication
    val subtitleLang by app.userPreferences.subtitleLanguage.collectAsState(initial = Constants.SubtitleLanguage.ENGLISH.code)
    
    val vidsrcBaseUrl = app.vidsrcConfigRepository.currentBaseUrl.value
    val url = Constants.getMoviePlayerUrl(tmdbId, subtitleLang, vidsrcBaseUrl)
    val refererUrl = Constants.getVidsrcRefererUrl(vidsrcBaseUrl)
    
    PlayerScreen(url = url, refererUrl = refererUrl, onBackPressed = onBackPressed)
}

@Composable
fun TvPlayerScreen(
    tmdbId: String,
    season: Int,
    episode: Int,
    onBackPressed: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val app = context.applicationContext as com.moviemania.app.MovieManiaApplication
    val subtitleLang by app.userPreferences.subtitleLanguage.collectAsState(initial = Constants.SubtitleLanguage.ENGLISH.code)
    
    val vidsrcBaseUrl = app.vidsrcConfigRepository.currentBaseUrl.value
    val url = Constants.getTvPlayerUrl(tmdbId, season, episode, subtitleLang, vidsrcBaseUrl)
    val refererUrl = Constants.getVidsrcRefererUrl(vidsrcBaseUrl)
    
    PlayerScreen(url = url, refererUrl = refererUrl, onBackPressed = onBackPressed)
}