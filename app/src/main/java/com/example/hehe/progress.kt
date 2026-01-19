package com.example.hehe

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class progress : AppCompatActivity() {

    private lateinit var progressBar: ProgressBar
    private lateinit var progressPercent: TextView
    private lateinit var barChart: BarChart
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var bottomNavigationView: BottomNavigationView

    private val gson = Gson()
    private val PREFS_NAME = "ToDoListPrefs"
    private val ALL_TASKS_KEY = "AllTasks"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_progress)

        bottomNavigationView = findViewById(R.id.bottomNavigationView)
        bottomNavigationView.selectedItemId = R.id.nav_progress

        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_todo -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    overridePendingTransition(0, 0)
                    true
                }

                R.id.nav_calendar -> {
                    startActivity(Intent(this, calendar::class.java))
                    overridePendingTransition(0, 0)
                    true
                }

                R.id.nav_progress -> true
                else -> false
            }
        }

        highlightActiveIcon()

        progressBar = findViewById(R.id.todayProgressBar)
        progressPercent = findViewById(R.id.progressPercent)
        barChart = findViewById(R.id.weeklyBarChart)
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        val allTasks = loadAllTasks()
        updateTodayProgress(allTasks)
        updateWeeklyChart(allTasks)
    }

    // --- Load all date-based tasks ---
    private fun loadAllTasks(): MutableMap<String, MutableList<Task>> {
        val json = sharedPreferences.getString(ALL_TASKS_KEY, null)
        return if (json != null) {
            val type = object : TypeToken<MutableMap<String, MutableList<Task>>>() {}.type
            gson.fromJson(json, type)
        } else mutableMapOf()
    }

    // --- Update today's progress bar ---
    private fun updateTodayProgress(allTasks: Map<String, MutableList<Task>>) {
        val todayDate = formatDate(System.currentTimeMillis())
        val todayTasks = allTasks[todayDate] ?: mutableListOf()

        val total = todayTasks.size
        val completed = todayTasks.count { it.isDone }

        progressBar.max = if (total == 0) 1 else total
        progressBar.progress = completed

        progressPercent.text = "Today: $completed / $total tasks done"
    }

    // --- Update weekly bar chart ---
    private fun updateWeeklyChart(allTasks: Map<String, MutableList<Task>>) {
        val entries = ArrayList<BarEntry>()
        val days = ArrayList<String>()

        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val shortDay = SimpleDateFormat("EEE", Locale.getDefault())

        val calendar = Calendar.getInstance()

        // last 7 days
        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateStr = sdf.format(calendar.time)

            val tasksForDay = allTasks[dateStr] ?: mutableListOf()
            val completed = tasksForDay.count { it.isDone }

            entries.add(BarEntry((6 - i).toFloat(), completed.toFloat()))
            days.add(shortDay.format(calendar.time))
        }

        val dataSet = BarDataSet(entries, "Tasks Completed")
        dataSet.color = getColor(R.color.darkyellow)
        dataSet.valueTextSize = 10f

        val barData = BarData(dataSet)
        barData.barWidth = 0.7f
        barChart.data = barData

        val xAxis = barChart.xAxis
        xAxis.valueFormatter = IndexAxisValueFormatter(days)
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.granularity = 1f
        xAxis.setDrawGridLines(false)
        xAxis.textSize = 10f

        barChart.axisLeft.axisMinimum = 0f
        barChart.axisRight.isEnabled = false
        barChart.description.isEnabled = false
        barChart.legend.isEnabled = false
        barChart.invalidate()
    }

    private fun formatDate(timeInMillis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return sdf.format(Date(timeInMillis))
    }

    override fun onResume() {
        super.onResume()
        highlightActiveIcon()

        // Reload data to stay synced
        val allTasks = loadAllTasks()
        updateTodayProgress(allTasks)
        updateWeeklyChart(allTasks)
    }

    // --- Highlight active icon in bottom nav ---
    private fun highlightActiveIcon() {
        val activeColor = getColor(R.color.darkyellow)
        val defaultColor = getColor(android.R.color.transparent)

        for (i in 0 until bottomNavigationView.menu.size()) {
            val item = bottomNavigationView.menu.getItem(i)
            val iconView = bottomNavigationView.findViewById<View>(item.itemId)
            if (item.isChecked) {
                iconView?.setBackgroundColor(activeColor)
            } else {
                iconView?.setBackgroundColor(defaultColor)
            }
        }
    }
}
