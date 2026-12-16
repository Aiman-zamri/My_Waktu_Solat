package com.example.mywaktusolat.ui.settings

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mywaktusolat.R
import com.example.mywaktusolat.databinding.FragmentSettingsBinding
import com.example.mywaktusolat.ui.main.MainViewModel

/**
 * SettingsFragment provides Malaysian zone selection search list and notification preference toggle.
 */
class SettingsFragment : Fragment() {

    // ViewBinding backing property
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    // ViewModels scoped to Activity
    private val settingsViewModel: SettingsViewModel by activityViewModels()
    private val mainViewModel: MainViewModel by activityViewModels()

    // RecyclerView Adapter for zones list
    private lateinit var adapter: ZoneAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeViewModel()
        setupListeners()
    }

    /**
     * Initializes Zone RecyclerView and handles zone selection callbacks.
     */
    private fun setupRecyclerView() {
        adapter = ZoneAdapter { zone ->
            // Save selected zone to SharedPreferences
            settingsViewModel.selectZone(zone)
            // Reload home screen timetable with newly selected zone
            mainViewModel.loadData()
            Toast.makeText(
                requireContext(),
                getString(R.string.zone_updated, zone.jakimCode),
                Toast.LENGTH_SHORT
            ).show()
        }
        binding.rvZones.layoutManager = LinearLayoutManager(requireContext())
        binding.rvZones.adapter = adapter
    }

    /**
     * Observes filtered zone list, selected zone code, and notification toggle state.
     */
    private fun observeViewModel() {
        settingsViewModel.filteredZones.observe(viewLifecycleOwner) { zones ->
            adapter.submitList(zones)
        }

        settingsViewModel.selectedZoneCode.observe(viewLifecycleOwner) { code ->
            adapter.setSelectedZoneCode(code)
        }

        settingsViewModel.reminderEnabled.observe(viewLifecycleOwner) { enabled ->
            binding.switchReminder.isChecked = enabled
        }

        settingsViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBarZones.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        settingsViewModel.errorMessage.observe(viewLifecycleOwner) { msg ->
            if (!msg.isNullOrEmpty()) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * Attaches TextWatcher to search bar and ChangeListener to Notification Switch.
     */
    private fun setupListeners() {
        binding.switchReminder.setOnCheckedChangeListener { _, isChecked ->
            settingsViewModel.setReminderEnabled(isChecked)
        }

        binding.etSearchZone.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                settingsViewModel.filterZones(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
