package com.example.lostitemreport

import android.content.Intent

// One submitted form. The item type is saved as a position, not as text,
// so it can be shown in whichever language is active.
class LostReport(
    val name: String,
    val phone: String,
    val type: Int,
    val description: String,
    val place: String,
    val date: Long,
    val hasMoney: Boolean,
    val hasDocuments: Boolean,
    val contactBySms: Boolean,
    val reward: Int,
    val photoPath: String?
) {
    // Put every value in the intent so the second activity can read it
    fun putInto(intent: Intent) {
        intent.putExtra("name", name)
        intent.putExtra("phone", phone)
        intent.putExtra("type", type)
        intent.putExtra("description", description)
        intent.putExtra("place", place)
        intent.putExtra("date", date)
        intent.putExtra("hasMoney", hasMoney)
        intent.putExtra("hasDocuments", hasDocuments)
        intent.putExtra("contactBySms", contactBySms)
        intent.putExtra("reward", reward)
        intent.putExtra("photoPath", photoPath)
    }

    companion object {
        // Saved reports. They are kept in memory only while the app is running.
        val items = mutableListOf<LostReport>()

        fun readFrom(intent: Intent): LostReport {
            return LostReport(
                name = intent.getStringExtra("name") ?: "",
                phone = intent.getStringExtra("phone") ?: "",
                type = intent.getIntExtra("type", 0),
                description = intent.getStringExtra("description") ?: "",
                place = intent.getStringExtra("place") ?: "",
                date = intent.getLongExtra("date", 0),
                hasMoney = intent.getBooleanExtra("hasMoney", false),
                hasDocuments = intent.getBooleanExtra("hasDocuments", false),
                contactBySms = intent.getBooleanExtra("contactBySms", false),
                reward = intent.getIntExtra("reward", 0),
                photoPath = intent.getStringExtra("photoPath")
            )
        }
    }
}
