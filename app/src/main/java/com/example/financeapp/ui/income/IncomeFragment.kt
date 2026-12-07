package com.example.financeapp.ui.income

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.financeapp.R
import com.example.financeapp.data.IncomeSource
import com.example.financeapp.databinding.DialogIncomeBinding
import com.example.financeapp.databinding.FragmentIncomeBinding
import com.example.financeapp.util.BindingListAdapter
import com.example.financeapp.util.Fmt
import com.example.financeapp.util.requireAmount
import com.example.financeapp.util.requireText
import com.example.financeapp.util.showFormDialog
import com.example.financeapp.util.showUndoSnackbar

class IncomeFragment : Fragment() {

    private val vm: IncomeViewModel by viewModels()
    private var _binding: FragmentIncomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentIncomeBinding.inflate(inflater, container, false)
        binding.vm = vm
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = BindingListAdapter<IncomeSource>(
            layoutId = R.layout.item_income,
            onClick = { showEditor(it) },
            onDelete = { item ->
                vm.delete(item)
                showUndoSnackbar(binding.root, binding.fabAdd) { vm.save(item) }
            },
            sameItem = { a, b -> a.id == b.id }
        )
        binding.list.adapter = adapter
        vm.sources.observe(viewLifecycleOwner) { adapter.submitList(it) }
        binding.fabAdd.setOnClickListener { showEditor(null) }
    }

    private fun showEditor(item: IncomeSource?) {
        val d = DialogIncomeBinding.inflate(layoutInflater)
        item?.let {
            d.etName.setText(it.name)
            d.etAmount.setText(Fmt.plain(it.amount))
        }
        showFormDialog(if (item == null) R.string.income_new else R.string.income_edit, d.root) {
            val name = d.tilName.requireText()
            val amount = d.tilAmount.requireAmount()
            if (name == null || amount == null) return@showFormDialog false
            vm.save(IncomeSource(id = item?.id ?: 0, name = name, amount = amount))
            true
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
