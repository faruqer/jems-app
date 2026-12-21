package com.example.lostitemreport

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.lostitemreport.databinding.ActivitySummaryBinding

// Second activity: shows every value from the form
class SummaryActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySummaryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySummaryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        addSystemBarPadding(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.title_summary)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val report = LostReport.readFrom(intent)
        showReport(report)

        // A report opened from the list is already saved, so hide the buttons
        if (intent.getBooleanExtra("saved", false)) {
            binding.buttons.visibility = View.GONE
        }
        binding.btnEdit.setOnClickListener { finish() }
        binding.btnSave.setOnClickListener {
            binding.btnSave.isEnabled = false // a double tap must not save twice
            LostReport.items.add(report)
            Toast.makeText(this, R.string.msg_saved, Toast.LENGTH_SHORT).show()
            setResult(RESULT_OK)
            finish()
        }
    }

    private fun showReport(report: LostReport) {
        val nothing = getString(R.string.nothing)

        showPhoto(binding.ivPhoto, report.photoPath)
        binding.tvName.text = report.name
        binding.tvPhone.text = report.phone
        binding.tvType.text = resources.getStringArray(R.array.item_types)[report.type]
        binding.tvDescription.text = report.description.ifEmpty { nothing }
        binding.tvPlace.text = report.place
        binding.tvDate.text = formatDate(this, report.date)

        val contents = mutableListOf<String>()
        if (report.hasMoney) contents.add(getString(R.string.check_money))
        if (report.hasDocuments) contents.add(getString(R.string.check_documents))
        binding.tvContains.text = contents.joinToString(", ").ifEmpty { nothing }

        binding.tvContact.setText(
            if (report.contactBySms) R.string.contact_sms else R.string.contact_call
        )
        binding.tvReward.text =
            if (report.reward > 0) getString(R.string.reward_amount, report.reward) else nothing
    }

    // Back arrow in the toolbar
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
