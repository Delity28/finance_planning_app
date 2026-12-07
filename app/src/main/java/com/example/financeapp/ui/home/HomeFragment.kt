package com.example.financeapp.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.financeapp.R
import com.example.financeapp.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private val vm: HomeViewModel by viewModels()
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        binding.vm = vm
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // Переходы описаны как action'ы в nav_graph.xml
        mapOf(
            binding.cardBalance to R.id.action_home_to_accounts,
            binding.cardIncome to R.id.action_home_to_income,
            binding.cardUnpaid to R.id.action_home_to_expenses,
            binding.cardBudget to R.id.action_home_to_budget,
            binding.cardNext to R.id.action_home_to_expenses,
            binding.cardGoal to R.id.action_home_to_goals,
            binding.btnConverter to R.id.action_home_to_converter,
            binding.btnAnalytics to R.id.action_home_to_analytics,
            binding.btnForecast to R.id.action_home_to_forecast,
            binding.btnAccounts to R.id.action_home_to_accounts
        ).forEach { (v, action) ->
            v.setOnClickListener { findNavController().navigate(action) }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
