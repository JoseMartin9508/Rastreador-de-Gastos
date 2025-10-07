package com.example.rastreadorgastos

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment

class MainActivity : AppCompatActivity(), MenuFragment.OnMenuItemSelectedListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_menu_container, MenuFragment())
                .commit()

            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_content_container, WelcomeFragment())
                .commit()
        }
    }

    override fun onMenuItemSelected(menuOption: String) {
        val fragment: Fragment = when (menuOption) {
            "perfil" -> PerfilFragment()
            "fotos" -> FotosFragment()
            "video" -> VideoFragment()
            "web" -> WebFragment()
            "botones" -> BotonesFragment()
            else -> WelcomeFragment()
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_content_container, fragment)
            .commit()
    }
}