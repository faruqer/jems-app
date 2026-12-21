package com.example.lostitemreport

import android.app.DatePickerDialog
import android.app.Dialog
import android.os.Bundle
import android.widget.DatePicker
import androidx.fragment.app.DialogFragment
import java.util.Calendar

// The dialog is inside a DialogFragment so it stays open when the screen rotates
class DatePickerFragment : DialogFragment(), DatePickerDialog.OnDateSetListener {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val today = Calendar.getInstance()
        val dialog = DatePickerDialog(
            requireContext(),
            this,
            today.get(Calendar.YEAR),
            today.get(Calendar.MONTH),
            today.get(Calendar.DAY_OF_MONTH)
        )
        // An item cannot be lost in the future
        dialog.datePicker.maxDate = System.currentTimeMillis()
        return dialog
    }

    override fun onDateSet(view: DatePicker?, year: Int, month: Int, dayOfMonth: Int) {
        val picked = Calendar.getInstance()
        picked.set(year, month, dayOfMonth)
        (activity as MainActivity).onDatePicked(picked.timeInMillis)
    }
}
