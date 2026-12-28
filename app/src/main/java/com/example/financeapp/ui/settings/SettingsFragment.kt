package com.example.financeapp.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.financeapp.R
import com.example.financeapp.databinding.FragmentSettingsBinding
import com.google.android.material.snackbar.Snackbar

class SettingsFragment : Fragment() {

    private val vm: SettingsViewModel by viewModels()
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val modeToButton = mapOf(
        AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM to R.id.btnThemeSystem,
        AppCompatDelegate.MODE_NIGHT_NO to R.id.btnThemeLight,
        AppCompatDelegate.MODE_NIGHT_YES to R.id.btnThemeDark
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.themeToggle.check(modeToButton[vm.themeMode.value] ?: R.id.btnThemeSystem)
        binding.themeToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            modeToButton.entries.firstOrNull { it.value == checkedId }?.let { vm.setThemeMode(it.key) }
        }

        binding.etRegion.setText(vm.region)
        vm.loading.observe(viewLifecycleOwner) { loading ->
            binding.regionProgress.visibility = if (loading) View.VISIBLE else View.GONE
            binding.btnSaveRegion.isEnabled = !loading
        }
        binding.btnSaveRegion.setOnClickListener {
            vm.saveRegion(binding.etRegion.text.toString()) { message ->
                if (_binding != null) Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
