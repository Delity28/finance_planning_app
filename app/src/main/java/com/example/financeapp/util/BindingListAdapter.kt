package com.example.financeapp.util

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.financeapp.BR
import com.example.financeapp.R

private class ItemDiff<T : Any>(private val same: (T, T) -> Boolean) : DiffUtil.ItemCallback<T>() {
    override fun areItemsTheSame(oldItem: T, newItem: T) = same(oldItem, newItem)
    @SuppressLint("DiffUtilEquals")
    override fun areContentsTheSame(oldItem: T, newItem: T) = oldItem == newItem
}

/**
 * Универсальный адаптер для списков на Data Binding.
 * В item-разметке должна быть переменная `item`. Необязательные вью:
 *  - @id/btnDelete — кнопка удаления, @id/checkPaid — чекбокс «оплачено».
 */
class BindingListAdapter<T : Any>(
    @LayoutRes private val layoutId: Int,
    private val onClick: (T) -> Unit,
    private val onDelete: ((T) -> Unit)? = null,
    private val onToggle: ((T) -> Unit)? = null,
    sameItem: (T, T) -> Boolean
) : ListAdapter<T, BindingListAdapter.VH>(ItemDiff(sameItem)) {

    class VH(val binding: ViewDataBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(DataBindingUtil.inflate<ViewDataBinding>(LayoutInflater.from(parent.context), layoutId, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        holder.binding.setVariable(BR.item, item)
        holder.binding.executePendingBindings()

        val root = holder.binding.root
        root.setOnClickListener { onClick(item) }
        onDelete?.let { delete ->
            root.findViewById<View>(R.id.btnDelete)?.setOnClickListener { delete(item) }
        }
        onToggle?.let { toggle ->
            root.findViewById<View>(R.id.checkPaid)?.setOnClickListener { toggle(item) }
        }
    }
}
