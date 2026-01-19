package com.example.hehe

import android.app.Dialog
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNavigationView: BottomNavigationView
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TaskAdapter
    private lateinit var taskList: MutableList<Task>
    private lateinit var sharedPreferences: SharedPreferences
    private val gson = Gson()
    private val PREFS_NAME = "ToDoListPrefs"
    private val ALL_TASKS_KEY = "AllTasks"

    private lateinit var todayDate: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // --- SharedPreferences ---
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        // --- Today's Date ---
        todayDate = formatDate(System.currentTimeMillis())

        // --- Bottom Navigation ---
        bottomNavigationView = findViewById(R.id.bottomNavigationView)
        bottomNavigationView.selectedItemId = R.id.nav_todo

        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_todo -> true
                R.id.nav_calendar -> {
                    startActivity(Intent(this, calendar::class.java))
                    overridePendingTransition(0, 0)
                    true
                }
                R.id.nav_progress -> {
                    startActivity(Intent(this, progress::class.java))
                    overridePendingTransition(0, 0)
                    true
                }
                else -> false
            }
        }

        highlightActiveIcon()

        // --- Display Current Date ---
        val dateText = findViewById<TextView>(R.id.dateText)
        val dateFormat = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault())
        dateText.text = dateFormat.format(Date())

        // --- RecyclerView Setup ---
        recyclerView = findViewById(R.id.todoRecyclerView)
        taskList = loadTasksForDate(todayDate)

        adapter = TaskAdapter(taskList) { position ->
            deleteTask(position)
        }

        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        // --- Add Task Button ---
        val addButton = findViewById<FloatingActionButton>(R.id.addTaskButton)
        addButton.setOnClickListener { showAddTaskDialog() }
    }

    // --- Show Add Task Dialog ---
    private fun showAddTaskDialog() {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_add_task)

        val taskInput = dialog.findViewById<EditText>(R.id.taskInput)
        val addTaskBtn = dialog.findViewById<Button>(R.id.addTaskBtn)

        addTaskBtn.setOnClickListener {
            val newTaskText = taskInput.text.toString().trim()
            if (newTaskText.isNotEmpty()) {
                val newTask = Task(title = newTaskText, isDone = false)
                taskList.add(newTask)
                adapter.notifyItemInserted(taskList.size - 1)
                saveTasksForDate(todayDate, taskList)
                dialog.dismiss()
            } else {
                Toast.makeText(this, "Enter something first", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    // --- Delete Task ---
    private fun deleteTask(position: Int) {
        taskList.removeAt(position)
        adapter.notifyItemRemoved(position)
        saveTasksForDate(todayDate, taskList)
        Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show()
    }

    // --- Save Tasks for a Specific Date ---
    private fun saveTasksForDate(date: String, list: MutableList<Task>) {
        val allTasks = loadAllTasks()
        allTasks[date] = list
        val json = gson.toJson(allTasks)
        sharedPreferences.edit().putString(ALL_TASKS_KEY, json).apply()
    }

    // --- Load Tasks for a Specific Date ---
    private fun loadTasksForDate(date: String): MutableList<Task> {
        val allTasks = loadAllTasks()
        return allTasks[date]?.toMutableList() ?: mutableListOf()
    }

    // --- Load All Tasks ---
    private fun loadAllTasks(): MutableMap<String, MutableList<Task>> {
        val json = sharedPreferences.getString(ALL_TASKS_KEY, null)
        return if (json != null) {
            val type = object : TypeToken<MutableMap<String, MutableList<Task>>>() {}.type
            gson.fromJson(json, type)
        } else mutableMapOf()
    }

    // --- Format Date ---
    private fun formatDate(timeInMillis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return sdf.format(Date(timeInMillis))
    }

    // --- Lifecycle Methods ---
    override fun onPause() {
        super.onPause()
        saveTasksForDate(todayDate, taskList)
    }

    override fun onResume() {
        super.onResume()
        highlightActiveIcon()

        val currentDate = formatDate(System.currentTimeMillis())
        if (currentDate != todayDate) {
            // If date has changed, load tasks for the new day
            todayDate = currentDate
            taskList.clear()
            taskList.addAll(loadTasksForDate(todayDate))
            adapter.notifyDataSetChanged()

            val dateText = findViewById<TextView>(R.id.dateText)
            val dateFormat = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault())
            dateText.text = dateFormat.format(Date())
        }
    }

    // --- Highlight Bottom Nav Icon ---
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
