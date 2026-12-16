package com.example.mywaktusolat.ui.about

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.mywaktusolat.databinding.FragmentAboutBinding

/**
 * AboutFragment displays app overview, version info, data source credits to JAKIM and Waktu Solat API,
 * and provides buttons to open the API website or share the app via implicit Intents.
 */
class AboutFragment : Fragment() {

    private var _binding: FragmentAboutBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAboutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
    }

    /**
     * Configures click listeners for external URL browser intent and app share intent.
     */
    private fun setupListeners() {
        // Implicit Intent ACTION_VIEW opens https://api.waktusolat.app/ in default web browser
        binding.btnVisitApi.setOnClickListener {
            val url = "https://api.waktusolat.app/"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        }

        // Implicit Intent ACTION_SEND shares app info link with external apps
        binding.btnShareApp.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "My Waktu Solat App")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Semak waktu solat harian dan tetapkan peringatan solat dengan My Waktu Solat! Layari: https://api.waktusolat.app/"
                )
            }
            startActivity(Intent.createChooser(shareIntent, "Kongsi Aplikasi"))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
