package com.example.financeapp.ui.forecast

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.financeapp.R
import com.example.financeapp.databinding.FragmentForecastBinding
import com.example.financeapp.util.BindingListAdapter

class ForecastFragment : Fragment() {

    private val vm: ForecastViewModel by viewModels()
    private var _binding: FragmentForecastBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentForecastBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = BindingListAdapter<ForecastMonth>(
            layoutId = R.layout.item_forecast,
            onClick = {},
            sameItem = { a, b -> a.label == b.label }
        )
        binding.list.adapter = adapter
        vm.months.observe(viewLifecycleOwner) { adapter.submitList(it) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
