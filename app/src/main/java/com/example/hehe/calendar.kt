package com.example.hehe

import android.app.Dialog
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class calendar : AppCompatActivity() {

    private lateinit var bottomNavigationView: BottomNavigationView
    private lateinit var calendarView: CalendarView
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TaskAdapter
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var addTaskBtn: Button
    private lateinit var tasksList: MutableList<Task>

    private val gson = Gson()
    private val PREFS_NAME = "ToDoListPrefs"   // same as MainActivity for syncing
    private val TASK_LIST_KEY = "AllTasks"

    private var selectedDate: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar)

        // --- Shared Preferences ---
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        // --- Bottom Navigation ---
        bottomNavigationView = findViewById(R.id.bottomNavigationView)
        bottomNavigationView.selectedItemId = R.id.nav_calendar

        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_todo -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    overridePendingTransition(0, 0)
                    true
                }

                R.id.nav_calendar -> true

                R.id.nav_progress -> {
                    startActivity(Intent(this, progress::class.java))
                    overridePendingTransition(0, 0)
                    true
                }

                else -> false
            }
        }

        highlightActiveIcon()

        // --- Initialize views ---
        calendarView = findViewById(R.id.calendarView)
        recyclerView = findViewById(R.id.todoRecyclerView) // reuse same ID from layout
        addTaskBtn = findViewById(R.id.addFutureTaskBtn)

        // --- Setup date ---
        val today = Calendar.getInstance()
        selectedDate = formatDate(today.timeInMillis)

        tasksList = loadTasksForDate(selectedDate)
        setupRecyclerView()

        // --- When a date is selected ---
        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val selectedCalendar = Calendar.getInstance()
            selectedCalendar.set(year, month, dayOfMonth, 0, 0, 0)
            selectedDate = formatDate(selectedCalendar.timeInMillis)
            tasksList.clear()
            tasksList.addAll(loadTasksForDate(selectedDate))
            adapter.notifyDataSetChanged()
        }

        // --- Add Task for selected date ---
        addTaskBtn.setOnClickListener {
            showAddTaskDialog(selectedDate)
        }
    }

    // --- Add Task Dialog ---
    private fun showAddTaskDialog(date: String) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_add_task)

        val taskInput = dialog.findViewById<EditText>(R.id.taskInput)
        val addTaskBtn = dialog.findViewById<Button>(R.id.addTaskBtn)
        addTaskBtn.text = "Add Task for $date"

        addTaskBtn.setOnClickListener {
            val newTaskText = taskInput.text.toString().trim()

            if (newTaskText.isNotEmpty()) {
                val newTask = Task(title = newTaskText, isDone = false)
                tasksList.add(newTask)
                adapter.notifyItemInserted(tasksList.size - 1)
                saveTasksForDate(date, tasksList)
                dialog.dismiss()
            } else {
                Toast.makeText(this, "Enter something first", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    // --- RecyclerView setup ---
    private fun setupRecyclerView() {
        adapter = TaskAdapter(tasksList) { position ->
            deleteTask(position)
        }
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)
    }

    // --- Delete Task ---
    private fun deleteTask(position: Int) {
        tasksList.removeAt(position)
        adapter.notifyItemRemoved(position)
        saveTasksForDate(selectedDate, tasksList)
    }

    // --- Save tasks for a specific date ---
    private fun saveTasksForDate(date: String, list: MutableList<Task>) {
        val allTasks = loadAllTasks()
        allTasks[date] = list
        val json = gson.toJson(allTasks)
        sharedPreferences.edit().putString(TASK_LIST_KEY, json).apply()
    }

    // --- Load tasks for a specific date ---
    private fun loadTasksForDate(date: String): MutableList<Task> {
        val allTasks = loadAllTasks()
        return allTasks[date]?.toMutableList() ?: mutableListOf()
    }

    // --- Load all tasks ---
    private fun loadAllTasks(): MutableMap<String, MutableList<Task>> {
        val json = sharedPreferences.getString(TASK_LIST_KEY, null)
        return if (json != null) {
            val type = object : TypeToken<MutableMap<String, MutableList<Task>>>() {}.type
            gson.fromJson(json, type)
        } else mutableMapOf()
    }

    // --- Format date as dd/MM/yyyy ---
    private fun formatDate(timeInMillis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return sdf.format(Date(timeInMillis))
    }

    // --- Highlight bottom nav ---
    override fun onResume() {
        super.onResume()
        highlightActiveIcon()
    }

    private fun highlightActiveIcon() {
        val activeColor = getColor(R.color.darkyellow)
        val defaultColor = getColor(android.R.color.transparent)

        for (i in 0 until bottomNavigationView.menu.size()) {
            val item = bottomNavigationView.menu.getItem(i)
            val iconView = bottomNavigationView.findViewById<android.view.View>(item.itemId)
            if (item.isChecked) {
                iconView?.setBackgroundColor(activeColor)
            } else {
                iconView?.setBackgroundColor(defaultColor)
            }
        }
    }
}
