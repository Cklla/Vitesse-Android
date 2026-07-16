package com.openclassrooms.vitesse

import android.os.Bundle
import android.provider.Settings.Global.getString
import androidx.appcompat.app.AppCompatActivity
import com.openclassrooms.vitesse.databinding.ActivityAboutBinding

class AboutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAboutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // inflate() lit le XML et construit les vues et la classe de binding
        binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // On affiche le numéro de version réel, lu depuis BuildConfig
        binding.tvVersion.text = getString(R.string.about_version, BuildConfig.VERSION_NAME)
    }
}