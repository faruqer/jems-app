package com.example.lostitemreport

import android.content.Intent
import android.os.Bundle
import android.view.ActionMode
import android.view.Menu
import android.view.MenuItem
import android.widget.AbsListView
import android.widget.ListView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.lostitemreport.databinding.ActivityReportListBinding

class ReportListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReportListBinding
    private lateinit var adapter: ReportAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityReportListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        addSystemBarPadding(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.title_reports)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        adapter = ReportAdapter(this, LostReport.items)
        binding.lvReports.adapter = adapter
        binding.lvReports.emptyView = binding.tvEmpty

        // Tap a row to open it in the second activity
        binding.lvReports.setOnItemClickListener { _, _, position, _ ->
            val intent = Intent(this, SummaryActivity::class.java)
            LostReport.items[position].putInto(intent)
            intent.putExtra("saved", true)
            startActivity(intent)
        }

        setUpContextualActionBar()
    }

    // BONUS: long-press a row to select reports and delete them together
    private fun setUpContextualActionBar() {
        val list = binding.lvReports
        list.choiceMode = ListView.CHOICE_MODE_MULTIPLE_MODAL
        list.setMultiChoiceModeListener(object : AbsListView.MultiChoiceModeListener {

            override fun onCreateActionMode(mode: ActionMode, menu: Menu): Boolean {
                mode.menuInflater.inflate(R.menu.list_action, menu)
                return true
            }

            override fun onPrepareActionMode(mode: ActionMode, menu: Menu): Boolean {
                return false
            }

            override fun onItemCheckedStateChanged(
                mode: ActionMode, position: Int, id: Long, checked: Boolean
            ) {
                mode.title = getString(R.string.selected_count, list.checkedItemCount)
            }

            override fun onActionItemClicked(mode: ActionMode, item: MenuItem): Boolean {
                if (item.itemId != R.id.delete) return false
                // Go from last to first so the positions stay correct while deleting
                for (position in LostReport.items.indices.reversed()) {
                    if (list.isItemChecked(position)) LostReport.items.removeAt(position)
                }
                adapter.notifyDataSetChanged()
                mode.finish()
                return true
            }

            override fun onDestroyActionMode(mode: ActionMode) {}
        })
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
