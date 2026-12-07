package com.example.financeapp.ui.expenses

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.financeapp.R
import com.example.financeapp.data.Categories
import com.example.financeapp.data.PlannedExpense
import com.example.financeapp.databinding.DialogExpenseBinding
import com.example.financeapp.databinding.FragmentExpensesBinding
import com.example.financeapp.util.BindingListAdapter
import com.example.financeapp.util.Fmt
import com.example.financeapp.util.pickDate
import com.example.financeapp.util.requireAmount
import com.example.financeapp.util.requireText
import com.example.financeapp.util.setItems
import com.example.financeapp.util.showFormDialog
import com.example.financeapp.util.showUndoSnackbar

class ExpensesFragment : Fragment() {

    private val vm: ExpensesViewModel by viewModels()
    private var _binding: FragmentExpensesBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentExpensesBinding.inflate(inflater, container, false)
        binding.vm = vm
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = BindingListAdapter<PlannedExpense>(
            layoutId = R.layout.item_expense,
            onClick = { showEditor(it) },
            onDelete = { item ->
                vm.delete(item)
                showUndoSnackbar(binding.root, binding.fabAdd) { vm.save(item) }
            },
            onToggle = { vm.save(it.copy(paid = !it.paid)) },
            sameItem = { a, b -> a.id == b.id }
        )
        binding.list.adapter = adapter
        vm.expenses.observe(viewLifecycleOwner) { adapter.submitList(it) }
        binding.fabAdd.setOnClickListener { showEditor(null) }
    }

    private fun showEditor(item: PlannedExpense?) {
        val d = DialogExpenseBinding.inflate(layoutInflater)
        d.actCategory.setItems(Categories.expense, item?.category)
        var due = item?.dueDate ?: System.currentTimeMillis()
        d.etDate.setText(Fmt.date(due))
        d.etDate.setOnClickListener {
            pickDate(due) { due = it; d.etDate.setText(Fmt.date(it)) }
        }
        item?.let {
            d.etTitle.setText(it.title)
            d.etAmount.setText(Fmt.plain(it.amount))
        }
        showFormDialog(if (item == null) R.string.expense_new else R.string.expense_edit, d.root) {
            val title = d.tilTitle.requireText()
            val amount = d.tilAmount.requireAmount()
            val category = d.tilCategory.requireText()
            if (title == null || amount == null || category == null) return@showFormDialog false
            vm.save(
                PlannedExpense(
                    id = item?.id ?: 0, title = title, amount = amount,
                    category = category, dueDate = due, paid = item?.paid ?: false
                )
            )
            true
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
