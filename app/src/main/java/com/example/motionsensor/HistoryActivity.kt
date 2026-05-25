package com.example.motionsensor

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HistoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        val recyclerView    = findViewById<RecyclerView>(R.id.recyclerView)
        val tvEmpty         = findViewById<TextView>(R.id.tvEmpty)
        val btnBack         = findViewById<Button>(R.id.btnBack)
        val btnClearHistory = findViewById<Button>(R.id.btnClearHistory)

        recyclerView.layoutManager = LinearLayoutManager(this)

        loadHistory(recyclerView, tvEmpty)

        btnBack.setOnClickListener { finish() }

        btnClearHistory.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Clear history")
                .setMessage("Delete all alarm records?")
                .setPositiveButton("Yes") { _, _ ->
                    AlarmStorage.deleteAll(applicationContext)
                    loadHistory(recyclerView, tvEmpty)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun loadHistory(recyclerView: RecyclerView, tvEmpty: TextView) {
        val events = AlarmStorage.getAll(applicationContext)
        if (events.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            tvEmpty.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
            recyclerView.adapter = AlarmAdapter(events)
        }
    }
}