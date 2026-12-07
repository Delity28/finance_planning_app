package com.example.financeapp.ui.accounts

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.financeapp.R
import com.example.financeapp.data.Account
import com.example.financeapp.data.CurrencyRates
import com.example.financeapp.databinding.DialogAccountBinding
import com.example.financeapp.databinding.FragmentAccountsBinding
import com.example.financeapp.util.BindingListAdapter
import com.example.financeapp.util.Fmt
import com.example.financeapp.util.requireAmount
import com.example.financeapp.util.requireText
import com.example.financeapp.util.setItems
import com.example.financeapp.util.showFormDialog
import com.example.financeapp.util.showUndoSnackbar

class AccountsFragment : Fragment() {

    private val vm: AccountsViewModel by viewModels()
    private var _binding: FragmentAccountsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAccountsBinding.inflate(inflater, container, false)
        binding.vm = vm
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = BindingListAdapter<Account>(
            layoutId = R.layout.item_account,
            onClick = { showEditor(it) },
            onDelete = { item ->
                vm.delete(item)
                showUndoSnackbar(binding.root, binding.fabAdd) { vm.save(item) }
            },
            sameItem = { a, b -> a.id == b.id }
        )
        binding.list.adapter = adapter
        vm.accounts.observe(viewLifecycleOwner) { adapter.submitList(it) }
        binding.fabAdd.setOnClickListener { showEditor(null) }
    }

    private fun showEditor(item: Account?) {
        val d = DialogAccountBinding.inflate(layoutInflater)
        d.actCurrency.setItems(CurrencyRates.supported, item?.currency ?: CurrencyRates.BASE)
        item?.let {
            d.etName.setText(it.name)
            d.etBalance.setText(Fmt.plain(it.balance))
            d.switchSavings.isChecked = it.savings
        }
        showFormDialog(if (item == null) R.string.account_new else R.string.account_edit, d.root) {
            val name = d.tilName.requireText()
            val balance = d.tilBalance.requireAmount()
            val currency = d.tilCurrency.requireText()
            if (name == null || balance == null || currency == null) return@showFormDialog false
            vm.save(
                Account(
                    id = item?.id ?: 0, name = name, balance = balance,
                    currency = currency, savings = d.switchSavings.isChecked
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
