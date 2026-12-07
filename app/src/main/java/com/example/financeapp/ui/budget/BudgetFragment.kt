package com.example.financeapp.ui.budget

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.financeapp.R
import com.example.financeapp.data.Budget
import com.example.financeapp.data.BudgetItem
import com.example.financeapp.data.Categories
import com.example.financeapp.databinding.DialogBudgetBinding
import com.example.financeapp.databinding.FragmentBudgetBinding
import com.example.financeapp.util.BindingListAdapter
import com.example.financeapp.util.Fmt
import com.example.financeapp.util.requireAmount
import com.example.financeapp.util.requireText
import com.example.financeapp.util.setItems
import com.example.financeapp.util.showFormDialog
import com.example.financeapp.util.showUndoSnackbar

class BudgetFragment : Fragment() {

    private val vm: BudgetViewModel by viewModels()
    private var _binding: FragmentBudgetBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBudgetBinding.inflate(inflater, container, false)
        binding.vm = vm
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = BindingListAdapter<BudgetItem>(
            layoutId = R.layout.item_budget,
            onClick = { showEditor(it.budget) },
            onDelete = { item ->
                vm.delete(item.budget)
                showUndoSnackbar(binding.root, binding.fabAdd) { vm.save(item.budget) }
            },
            sameItem = { a, b -> a.budget.id == b.budget.id }
        )
        binding.list.adapter = adapter
        vm.items.observe(viewLifecycleOwner) { adapter.submitList(it) }
        binding.fabAdd.setOnClickListener { showEditor(null) }
    }

    private fun showEditor(item: Budget?) {
        val d = DialogBudgetBinding.inflate(layoutInflater)
        d.actCategory.setItems(Categories.expense, item?.category)
        item?.let { d.etLimit.setText(Fmt.plain(it.limitAmount)) }
        showFormDialog(if (item == null) R.string.budget_new else R.string.budget_edit, d.root) {
            val category = d.tilCategory.requireText()
            val limit = d.tilLimit.requireAmount()
            if (category == null || limit == null) return@showFormDialog false
            vm.save(Budget(id = item?.id ?: 0, category = category, limitAmount = limit))
            true
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
