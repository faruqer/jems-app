package com.example.lostitemreport

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.ContextMenu
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.PopupMenu
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.example.lostitemreport.databinding.ActivityMainBinding

const val PICK_PHOTO_REQUEST = 1
const val REWARD_STEP = 100 // Birr for each step of the SeekBar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var date: Long = 0 // 0 means no date was picked yet
    private var photoPath: String? = null

    // NEW WAY to pick a photo: Activity Result API.
    // The result comes straight to this callback, with no request code to check.
    private val photoLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) setPhoto(uri)
    }

    // SummaryActivity returns RESULT_OK when the report was saved
    private val summaryLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            clearForm()
            startActivity(Intent(this, ReportListActivity::class.java))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        addSystemBarPadding(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.app_name)

        val types = resources.getStringArray(R.array.item_types)
        val typeAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, types)
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spType.adapter = typeAdapter

        // Form fields with an id save their own state. The date and the photo
        // are variables, so we saved them ourselves in onSaveInstanceState.
        if (savedInstanceState != null) {
            date = savedInstanceState.getLong("date")
            photoPath = savedInstanceState.getString("photoPath")
        }
        if (date != 0L) binding.tvDate.text = formatDate(this, date)
        showPhoto(binding.ivPhoto, photoPath)

        binding.btnDate.setOnClickListener {
            DatePickerFragment().show(supportFragmentManager, "datePicker")
        }
        binding.btnPlaces.setOnClickListener { showPlacesMenu(it) }
        binding.btnPhotoOld.setOnClickListener { pickPhotoOldWay() }
        binding.btnPhotoNew.setOnClickListener { photoLauncher.launch("image/*") }
        registerForContextMenu(binding.ivPhoto)

        binding.swReward.setOnCheckedChangeListener { _, _ -> showReward() }
        binding.sbReward.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                showReward()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
        showReward()

        binding.btnSubmit.setOnClickListener { submit() }
    }

    // ---------- Lifecycle: keep data after rotation or a language change ----------

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong("date", date)
        outState.putString("photoPath", photoPath)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        // The Switch and SeekBar have their old values back now
        showReward()
    }

    // ---------- Photo ----------

    // OLD WAY to pick a photo: startActivityForResult (deprecated).
    // Every result arrives in onActivityResult and is matched by request code.
    @Suppress("DEPRECATION")
    private fun pickPhotoOldWay() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "image/*"
        startActivityForResult(intent, PICK_PHOTO_REQUEST)
    }

    @Deprecated("Kept to demonstrate the old way")
    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_PHOTO_REQUEST && resultCode == RESULT_OK) {
            val uri = data?.data
            if (uri != null) setPhoto(uri)
        }
    }

    private fun setPhoto(uri: Uri) {
        val path = copyPhoto(this, uri)
        if (path == null) {
            Toast.makeText(this, R.string.error_photo, Toast.LENGTH_SHORT).show()
            return
        }
        photoPath = path
        showPhoto(binding.ivPhoto, photoPath)
    }

    // ---------- Date and reward ----------

    // Called by DatePickerFragment
    fun onDatePicked(newDate: Long) {
        date = newDate
        binding.tvDate.text = formatDate(this, date)
    }

    private fun getReward(): Int {
        return if (binding.swReward.isChecked) binding.sbReward.progress * REWARD_STEP else 0
    }

    private fun showReward() {
        binding.sbReward.isEnabled = binding.swReward.isChecked
        binding.tvReward.text = getString(R.string.reward_amount, getReward())
    }

    // ---------- Options menu ----------

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.options, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.english -> {
                setLanguage("en")
                true
            }
            R.id.amharic -> {
                setLanguage("am")
                true
            }
            R.id.reports -> {
                startActivity(Intent(this, ReportListActivity::class.java))
                true
            }
            R.id.clear -> {
                clearForm()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    // Android recreates the activity with the strings of the chosen language
    private fun setLanguage(code: String) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(code))
    }

    // ---------- Floating context menu (long-press the photo) ----------

    override fun onCreateContextMenu(
        menu: ContextMenu,
        v: View,
        menuInfo: ContextMenu.ContextMenuInfo?
    ) {
        super.onCreateContextMenu(menu, v, menuInfo)
        menuInflater.inflate(R.menu.photo_context, menu)
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.changePhoto -> {
                photoLauncher.launch("image/*")
                true
            }
            R.id.removePhoto -> {
                if (photoPath == null) {
                    Toast.makeText(this, R.string.msg_no_photo, Toast.LENGTH_SHORT).show()
                }
                photoPath = null
                showPhoto(binding.ivPhoto, null)
                true
            }
            else -> super.onContextItemSelected(item)
        }
    }

    // ---------- Popup menu (common places) ----------

    private fun showPlacesMenu(button: View) {
        val popup = PopupMenu(this, button)
        popup.menuInflater.inflate(R.menu.places_popup, popup.menu)
        popup.setOnMenuItemClickListener { item ->
            binding.etPlace.setText(item.title)
            binding.etPlace.error = null
            true
        }
        popup.show()
    }

    // ---------- Submit and clear ----------

    private fun isFilled(field: EditText): Boolean {
        if (field.text.isBlank()) {
            field.error = getString(R.string.error_required)
            field.requestFocus()
            return false
        }
        return true
    }

    private fun submit() {
        if (!isFilled(binding.etName)) return
        if (!isFilled(binding.etPhone)) return
        if (!isFilled(binding.etPlace)) return
        if (date == 0L) {
            Toast.makeText(this, R.string.error_date, Toast.LENGTH_SHORT).show()
            return
        }

        val report = LostReport(
            name = binding.etName.text.toString().trim(),
            phone = binding.etPhone.text.toString().trim(),
            type = binding.spType.selectedItemPosition,
            description = binding.etDescription.text.toString().trim(),
            place = binding.etPlace.text.toString().trim(),
            date = date,
            hasMoney = binding.cbMoney.isChecked,
            hasDocuments = binding.cbDocuments.isChecked,
            contactBySms = binding.rbSms.isChecked,
            reward = getReward(),
            photoPath = photoPath
        )
        val intent = Intent(this, SummaryActivity::class.java)
        report.putInto(intent)
        summaryLauncher.launch(intent)
    }

    private fun clearForm() {
        val fields = listOf(
            binding.etName, binding.etPhone, binding.etDescription, binding.etPlace
        )
        for (field in fields) {
            field.setText("")
            field.error = null
        }
        binding.spType.setSelection(0)
        binding.cbMoney.isChecked = false
        binding.cbDocuments.isChecked = false
        binding.rbCall.isChecked = true
        binding.swReward.isChecked = false
        binding.sbReward.progress = 0
        date = 0
        binding.tvDate.setText(R.string.date_not_set)
        photoPath = null
        showPhoto(binding.ivPhoto, null)
    }
}
