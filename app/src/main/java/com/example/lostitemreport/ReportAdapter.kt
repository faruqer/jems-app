package com.example.lostitemreport

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import com.example.lostitemreport.databinding.ItemReportBinding

// Turns each LostReport into one row of the ListView
class ReportAdapter(context: Context, private val reports: List<LostReport>) :
    ArrayAdapter<LostReport>(context, 0, reports) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        // Reuse an old row if there is one, otherwise create a new row
        val binding = if (convertView != null) {
            ItemReportBinding.bind(convertView)
        } else {
            ItemReportBinding.inflate(LayoutInflater.from(context), parent, false)
        }

        val report = reports[position]
        binding.tvType.text = context.resources.getStringArray(R.array.item_types)[report.type]
        binding.tvPlace.text = report.place
        binding.tvDate.text = formatDate(context, report.date)
        showPhoto(binding.ivPhoto, report.photoPath)
        return binding.root
    }
}
