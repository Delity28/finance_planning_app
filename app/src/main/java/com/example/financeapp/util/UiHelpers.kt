package com.example.financeapp.util

import android.content.DialogInterface
import android.view.View
import android.widget.ArrayAdapter
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import com.example.financeapp.R
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputLayout

/** Возвращает текст поля или null (и показывает ошибку), если он пустой. */
fun TextInputLayout.requireText(): String? {
    val text = editText?.text?.toString()?.trim().orEmpty()
    error = if (text.isEmpty()) context.getString(R.string.required) else null
    return text.ifEmpty { null }
}

/** Возвращает число из поля или null (и показывает ошибку). */
fun TextInputLayout.requireAmount(): Double? {
    val text = requireText() ?: return null
    val value = text.replace(',', '.').toDoubleOrNull()
    if (value == null || value < 0) {
        error = context.getString(R.string.invalid_number)
        return null
    }
    return value
}

fun MaterialAutoCompleteTextView.setItems(items: List<String>, selected: String? = null) {
    setAdapter(ArrayAdapter(context, android.R.layout.simple_list_item_1, items))
    if (selected != null) setText(selected, false)
}

fun Fragment.pickDate(initial: Long, onPicked: (Long) -> Unit) {
    val picker = MaterialDatePicker.Builder.datePicker().setSelection(initial).build()
    picker.addOnPositiveButtonClickListener { onPicked(it) }
    picker.show(childFragmentManager, "date_picker")
}

/** Диалог с формой. [onSave] возвращает true, если данные валидны и диалог можно закрыть. */
fun Fragment.showFormDialog(@StringRes title: Int, content: View, onSave: () -> Boolean) {
    val dialog = MaterialAlertDialogBuilder(requireContext())
        .setTitle(title)
        .setView(content)
        .setPositiveButton(R.string.save, null)
        .setNegativeButton(R.string.cancel, null)
        .create()
    dialog.setOnShowListener {
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            if (onSave()) dialog.dismiss()
        }
    }
    dialog.show()
}

fun showUndoSnackbar(root: View, anchor: View?, onUndo: () -> Unit) {
    Snackbar.make(root, R.string.deleted, Snackbar.LENGTH_LONG)
        .setAnchorView(anchor)
        .setAction(R.string.undo) { onUndo() }
        .show()
}
