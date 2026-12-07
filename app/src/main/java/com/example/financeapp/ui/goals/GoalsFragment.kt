package com.example.financeapp.ui.goals

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.financeapp.R
import com.example.financeapp.data.Goal
import com.example.financeapp.databinding.DialogGoalBinding
import com.example.financeapp.databinding.FragmentGoalsBinding
import com.example.financeapp.util.BindingListAdapter
import com.example.financeapp.util.Fmt
import com.example.financeapp.util.pickDate
import com.example.financeapp.util.requireAmount
import com.example.financeapp.util.requireText
import com.example.financeapp.util.showFormDialog
import com.example.financeapp.util.showUndoSnackbar

class GoalsFragment : Fragment() {

    private val vm: GoalsViewModel by viewModels()
    private var _binding: FragmentGoalsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentGoalsBinding.inflate(inflater, container, false)
        binding.vm = vm
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = BindingListAdapter<Goal>(
            layoutId = R.layout.item_goal,
            onClick = { showEditor(it) },
            onDelete = { item ->
                vm.delete(item)
                showUndoSnackbar(binding.root, binding.fabAdd) { vm.save(item) }
            },
            sameItem = { a, b -> a.id == b.id }
        )
        binding.list.adapter = adapter
        vm.goals.observe(viewLifecycleOwner) { adapter.submitList(it) }
        binding.fabAdd.setOnClickListener { showEditor(null) }
    }

    private fun showEditor(item: Goal?) {
        val d = DialogGoalBinding.inflate(layoutInflater)
        var deadline = item?.deadline ?: (System.currentTimeMillis() + 90L * 24 * 3600 * 1000)
        d.etDeadline.setText(Fmt.date(deadline))
        d.etDeadline.setOnClickListener {
            pickDate(deadline) { deadline = it; d.etDeadline.setText(Fmt.date(it)) }
        }
        item?.let {
            d.etTitle.setText(it.title)
            d.etTarget.setText(Fmt.plain(it.target))
            d.etSaved.setText(Fmt.plain(it.saved))
        }
        showFormDialog(if (item == null) R.string.goal_new else R.string.goal_edit, d.root) {
            val title = d.tilTitle.requireText()
            val target = d.tilTarget.requireAmount()
            val saved = d.tilSaved.requireAmount()
            if (title == null || target == null || saved == null) return@showFormDialog false
            vm.save(Goal(id = item?.id ?: 0, title = title, target = target, saved = saved, deadline = deadline))
            true
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
