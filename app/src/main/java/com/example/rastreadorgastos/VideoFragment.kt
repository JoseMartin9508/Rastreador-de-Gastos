package com.example.rastreadorgastos

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText

class VideoFragment : Fragment() {

    private lateinit var webView: WebView
    private lateinit var btnPlay: Button
    private lateinit var btnPause: Button
    private lateinit var btnStop: Button
    private lateinit var titulo: TextView
    private lateinit var urlInput: TextInputEditText
    private lateinit var cargarBtn: Button
    private lateinit var card1: MaterialCardView
    private lateinit var card2: MaterialCardView
    private lateinit var card3: MaterialCardView
    private lateinit var card4: MaterialCardView

    private var videoIdActual: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_video, container, false)

        webView = view.findViewById(R.id.webViewVideo)
        btnPlay = view.findViewById(R.id.btnPlay)
        btnPause = view.findViewById(R.id.btnPause)
        btnStop = view.findViewById(R.id.btnStop)
        titulo = view.findViewById(R.id.tvTituloVideo)
        urlInput = view.findViewById(R.id.etUrlYoutube)
        cargarBtn = view.findViewById(R.id.btnCargarYoutube)
        card1 = view.findViewById(R.id.cardTutorial1)
        card2 = view.findViewById(R.id.cardTutorial2)
        card3 = view.findViewById(R.id.cardTutorial3)
        card4 = view.findViewById(R.id.cardTutorial4)

        configurarWebView()
        configurarListeners()

        return view
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configurarWebView() {
        val settings: WebSettings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        settings.builtInZoomControls = false
        settings.displayZoomControls = false
        settings.setSupportZoom(false)
        settings.mediaPlaybackRequiresUserGesture = false

        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = WebViewClient()
    }

    private fun configurarListeners() {
        // Controles de reproducción
        btnPlay.setOnClickListener {
            if (videoIdActual != null) {
                webView.evaluateJavascript("document.querySelector('iframe').contentWindow.postMessage('{\"event\":\"command\",\"func\":\"playVideo\",\"args\":\"\"}', '*');", null)
                Toast.makeText(requireContext(), "Reproduciendo...", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Selecciona un tutorial primero", Toast.LENGTH_SHORT).show()
            }
        }

        btnPause.setOnClickListener {
            if (videoIdActual != null) {
                webView.evaluateJavascript("document.querySelector('iframe').contentWindow.postMessage('{\"event\":\"command\",\"func\":\"pauseVideo\",\"args\":\"\"}', '*');", null)
                Toast.makeText(requireContext(), "Pausado", Toast.LENGTH_SHORT).show()
            }
        }

        btnStop.setOnClickListener {
            if (videoIdActual != null) {
                webView.evaluateJavascript("document.querySelector('iframe').contentWindow.postMessage('{\"event\":\"command\",\"func\":\"stopVideo\",\"args\":\"\"}', '*');", null)
                Toast.makeText(requireContext(), "Detenido", Toast.LENGTH_SHORT).show()
            }
        }

        cargarBtn.setOnClickListener {
            val url = urlInput.text.toString().trim()

            if (url.isEmpty()) {
                Toast.makeText(requireContext(), "Ingresa una URL de YouTube", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!url.contains("youtube.com") && !url.contains("youtu.be")) {
                Toast.makeText(requireContext(), "Ingresa una URL válida de YouTube", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val videoId = extraerIdDeYoutube(url)
            if (videoId != null) {
                cargarVideo("Video personalizado", videoId)
                urlInput.text?.clear()
            } else {
                Toast.makeText(requireContext(), "No se pudo extraer el ID del video", Toast.LENGTH_SHORT).show()
            }
        }

        // Tutoriales con los nuevos links
        card1.setOnClickListener {
            cargarVideo("Tutorial 1: Presupuesto Personal", "f2O4Q-T12FI")
        }

        card2.setOnClickListener {
            cargarVideo("Tutorial 2: Consejos para Ahorrar", "1MEn0n9Hd-w")
        }

        card3.setOnClickListener {
            cargarVideo("Tutorial 3: Finanzas para Principiantes", "X38MGyuc0ds")
        }

        card4.setOnClickListener {
            cargarVideo("Tutorial 4: Metas Financieras", "tIl3UfEmPEw")
        }
    }

    private fun cargarVideo(tituloVideo: String, videoId: String) {
        videoIdActual = videoId
        titulo.text = tituloVideo

        val embedUrl = """
            <html>
            <body style="margin:0;padding:0;">
                <iframe 
                    width="100%" 
                    height="100%" 
                    src="https://www.youtube.com/embed/$videoId?enablejsapi=1" 
                    frameborder="0" 
                    allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture" 
                    allowfullscreen>
                </iframe>
            </body>
            </html>
        """.trimIndent()

        webView.loadData(embedUrl, "text/html", "utf-8")
        Toast.makeText(requireContext(), "Cargando video...", Toast.LENGTH_SHORT).show()
    }

    private fun extraerIdDeYoutube(url: String): String? {
        return try {
            when {
                url.contains("youtube.com/watch?v=") -> {
                    url.substringAfter("watch?v=").substringBefore("&")
                }
                url.contains("youtu.be/") -> {
                    url.substringAfter("youtu.be/").substringBefore("?")
                }
                url.contains("youtube.com/embed/") -> {
                    url.substringAfter("embed/").substringBefore("?")
                }
                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }

    override fun onPause() {
        super.onPause()
        webView.onPause()
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        webView.destroy()
    }
}