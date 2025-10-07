package com.example.rastreadorgastos

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

class MenuFragment : Fragment() {

    interface OnMenuItemSelectedListener {
        fun onMenuItemSelected(menuOption: String)
    }

    private var listener: OnMenuItemSelectedListener? = null
    private var selectedMenuItem: View? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnMenuItemSelectedListener) {
            listener = context
        } else {
            throw RuntimeException("$context debe implementar OnMenuItemSelectedListener")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_menu, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val menuPerfil = view.findViewById<LinearLayout>(R.id.menu_perfil)
        val menuFotos = view.findViewById<LinearLayout>(R.id.menu_fotos)
        val menuVideo = view.findViewById<LinearLayout>(R.id.menu_video)
        val menuWeb = view.findViewById<LinearLayout>(R.id.menu_web)
        val menuBotones = view.findViewById<LinearLayout>(R.id.menu_botones)

        menuPerfil.setOnClickListener { selectMenuItem(it, "perfil") }
        menuFotos.setOnClickListener { selectMenuItem(it, "fotos") }
        menuVideo.setOnClickListener { selectMenuItem(it, "video") }
        menuWeb.setOnClickListener { selectMenuItem(it, "web") }
        menuBotones.setOnClickListener { selectMenuItem(it, "botones") }
    }

    private fun selectMenuItem(view: View, option: String) {
        selectedMenuItem?.setBackgroundColor(
            ContextCompat.getColor(requireContext(), android.R.color.transparent)
        )

        view.setBackgroundColor(
            ContextCompat.getColor(requireContext(), R.color.menu_selected)
        )
        selectedMenuItem = view

        listener?.onMenuItemSelected(option)
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }
}