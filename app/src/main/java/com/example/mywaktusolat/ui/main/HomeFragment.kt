package com.example.mywaktusolat.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mywaktusolat.R
import com.example.mywaktusolat.databinding.FragmentHomeBinding
import com.example.mywaktusolat.utils.TimeUtils

/**
 * HomeFragment displays prayer times, live countdown timer, and zone/date details.
 * Uses ViewBinding and shares MainViewModel with MainActivity.
 */
class HomeFragment : Fragment() {

    // ViewBinding backing property (cleared in onDestroyView)
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    // Shared ViewModel scoped to Activity lifecycle
    private val viewModel: MainViewModel by activityViewModels()

    // RecyclerView Adapter for prayer times list
    private lateinit var adapter: PrayerAdapter

    /**
     * Inflates XML layout via ViewBinding.
     */
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Called after View hierarchy is created. Sets up RecyclerView, observers, and click listeners.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeViewModel()
        setupListeners()
    }

    /**
     * Initializes RecyclerView with LinearLayoutManager and PrayerAdapter.
     */
    private fun setupRecyclerView() {
        adapter = PrayerAdapter()
        binding.rvPrayerTimes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPrayerTimes.adapter = adapter
    }

    /**
     * Observes LiveData streams emitted by MainViewModel to update UI elements reactively.
     */
    private fun observeViewModel() {
        // Observe zone code, state, and area name
        viewModel.zoneCode.observe(viewLifecycleOwner) { code ->
            val name = viewModel.zoneName.value ?: ""
            val state = viewModel.zoneState.value ?: ""
            binding.tvZoneCode.text = "$code - $state"
            binding.tvZoneArea.text = name
        }

        // Observe Gregorian formatted date
        viewModel.gregorianDateText.observe(viewLifecycleOwner) { dateStr ->
            binding.tvGregorianDate.text = dateStr
        }

        // Observe Hijri date string
        viewModel.hijriDateText.observe(viewLifecycleOwner) { hijriStr ->
            binding.tvHijriDate.text = hijriStr
        }

        // Observe next prayer target info
        viewModel.nextPrayerInfo.observe(viewLifecycleOwner) { nextInfo ->
            if (nextInfo != null) {
                binding.tvNextPrayerName.text = nextInfo.nameMalay
                val timeStr = TimeUtils.formatTime(nextInfo.targetTimestamp)
                binding.tvNextPrayerTime.text = "Target: $timeStr"
            }
        }

        // Observe live countdown string (updated every second)
        viewModel.countdownText.observe(viewLifecycleOwner) { countdownStr ->
            binding.tvCountdownTimer.text = countdownStr
        }

        // Observe formatted list of prayer display items
        viewModel.prayerList.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
        }

        // Observe loading indicator visibility
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        // Observe offline mode banner visibility
        viewModel.isOffline.observe(viewLifecycleOwner) { isOffline ->
            binding.cardOfflineBanner.visibility = if (isOffline) View.VISIBLE else View.GONE
        }

        // Observe error messages
        viewModel.errorMessage.observe(viewLifecycleOwner) { errorMsg ->
            if (!errorMsg.isNullOrEmpty()) {
                Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_LONG).show()
            }
        }
    }

    /**
     * Sets up click event listeners for Change Zone, Retry, and Share buttons.
     */
    private fun setupListeners() {
        // Change Zone button switches Bottom Navigation to Settings tab
        binding.btnChangeZone.setOnClickListener {
            (activity as? MainActivity)?.navigateToTab(R.id.nav_settings)
        }

        // Retry button reloads prayer times on network error
        binding.btnRetry.setOnClickListener {
            viewModel.loadData()
        }

        // Share button triggers implicit Intent to share today's prayer times
        binding.btnShareToday.setOnClickListener {
            sharePrayerTimes()
        }
    }

    /**
     * Fires an implicit Intent (ACTION_SEND) to share today's prayer timetable via external apps.
     */
    private fun sharePrayerTimes() {
        val zone = binding.tvZoneCode.text.toString()
        val date = binding.tvGregorianDate.text.toString()
        val prayers = viewModel.prayerList.value ?: emptyList()

        if (prayers.isEmpty()) return

        val sb = StringBuilder()
        sb.append("Waktu Solat Hari Ini ($date)\n")
        sb.append("Zon: $zone\n\n")

        for (item in prayers) {
            sb.append("${item.nameMalay}: ${item.formattedTime}\n")
        }

        sb.append("\nDapatkan waktu solat menerusi aplikasi My Waktu Solat.")

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Waktu Solat - $zone")
            putExtra(Intent.EXTRA_TEXT, sb.toString())
        }

        startActivity(Intent.createChooser(shareIntent, "Kongsi Waktu Solat"))
    }

    /**
     * Cleans up ViewBinding reference when Fragment view is destroyed to prevent memory leaks.
     */
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
