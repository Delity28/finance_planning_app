package com.example.financeapp.ui.converter

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import com.example.financeapp.R
import com.example.financeapp.databinding.FragmentConverterBinding
import com.example.financeapp.util.setItems
import com.google.android.material.snackbar.Snackbar

class ConverterFragment : Fragment() {

    private val vm: ConverterViewModel by viewModels()
    private var _binding: FragmentConverterBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentConverterBinding.inflate(inflater, container, false)
        binding.vm = vm
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.actFrom.setItems(vm.currencies)
        binding.actTo.setItems(vm.currencies)
        binding.actFrom.setOnItemClickListener { _, _, pos, _ -> vm.from.value = vm.currencies[pos] }
        binding.actTo.setOnItemClickListener { _, _, pos, _ -> vm.to.value = vm.currencies[pos] }

        // Выпадающие списки синхронизируем вручную (setText(..., false) — без всплывающего фильтра)
        vm.from.observe(viewLifecycleOwner) { binding.actFrom.setText(it, false) }
        vm.to.observe(viewLifecycleOwner) { binding.actTo.setText(it, false) }

        // Кнопка «Обновить курсы» в Action Bar только на этом экране
        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.converter_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                if (menuItem.itemId != R.id.action_refresh_rates) return false
                vm.refreshRates { ok ->
                    if (!ok && _binding != null) {
                        Snackbar.make(binding.root, R.string.converter_refresh_stub, Snackbar.LENGTH_SHORT).show()
                    }
                }
                return true
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
