package com.example.rastreadorgastos

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.textfield.TextInputEditText

class WebFragment : Fragment() {

    private lateinit var webView: WebView
    private lateinit var etUrl: TextInputEditText
    private lateinit var btnCargarUrl: Button
    private lateinit var btnAtras: Button
    private lateinit var btnAdelante: Button

    private lateinit var btnBancolombia: Button
    private lateinit var btnDavivienda: Button
    private lateinit var btnNequi: Button
    private lateinit var btnDaviplata: Button
    private lateinit var btnInvestopedia: Button
    private lateinit var btnYahooFinance: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_web, container, false)

        webView = view.findViewById(R.id.webView)
        etUrl = view.findViewById(R.id.etUrl)
        btnCargarUrl = view.findViewById(R.id.btnCargarUrl)
        btnAtras = view.findViewById(R.id.btnAtras)
        btnAdelante = view.findViewById(R.id.btnAdelante)

        btnBancolombia = view.findViewById(R.id.btnBancolombia)
        btnDavivienda = view.findViewById(R.id.btnDavivienda)
        btnNequi = view.findViewById(R.id.btnNequi)
        btnDaviplata = view.findViewById(R.id.btnDaviplata)
        btnInvestopedia = view.findViewById(R.id.btnInvestopedia)
        btnYahooFinance = view.findViewById(R.id.btnYahooFinance)

        configurarWebView()
        configurarListeners()

        // Cargar página inicial
        cargarUrl("https://www.google.com")

        return view
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configurarWebView() {
        webView.webViewClient = WebViewClient()
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.loadWithOverviewMode = true
        webView.settings.useWideViewPort = true
        webView.settings.builtInZoomControls = true
        webView.settings.displayZoomControls = false
        webView.settings.setSupportZoom(true)
    }

    private fun configurarListeners() {
        btnCargarUrl.setOnClickListener {
            val url = etUrl.text.toString().trim()
            if (url.isNotEmpty()) {
                cargarUrl(url)
            } else {
                Toast.makeText(requireContext(), "Ingresa una URL", Toast.LENGTH_SHORT).show()
            }
        }

        btnAtras.setOnClickListener {
            if (webView.canGoBack()) {
                webView.goBack()
            } else {
                Toast.makeText(requireContext(), "No hay páginas anteriores", Toast.LENGTH_SHORT).show()
            }
        }

        btnAdelante.setOnClickListener {
            if (webView.canGoForward()) {
                webView.goForward()
            } else {
                Toast.makeText(requireContext(), "No hay páginas siguientes", Toast.LENGTH_SHORT).show()
            }
        }

        // Accesos rápidos a bancos y herramientas
        btnBancolombia.setOnClickListener {
            cargarUrl("https://www.bancolombia.com")
        }

        btnDavivienda.setOnClickListener {
            cargarUrl("https://www.davivienda.com")
        }

        btnNequi.setOnClickListener {
            cargarUrl("https://www.nequi.com.co")
        }

        btnDaviplata.setOnClickListener {
            cargarUrl("https://www.daviplata.com")
        }

        btnInvestopedia.setOnClickListener {
            cargarUrl("https://www.investopedia.com")
        }

        btnYahooFinance.setOnClickListener {
            cargarUrl("https://finance.yahoo.com")
        }
    }

    private fun cargarUrl(url: String) {
        var urlFinal = url

        // Agregar https:// si no tiene protocolo
        if (!urlFinal.startsWith("http://") && !urlFinal.startsWith("https://")) {
            urlFinal = "https://$urlFinal"
        }

        try {
            webView.loadUrl(urlFinal)
            etUrl.setText(urlFinal)
            Toast.makeText(requireContext(), "Cargando...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error al cargar la página", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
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