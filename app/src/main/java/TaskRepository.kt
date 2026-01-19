import com.example.hehe.Task
import com.example.hehe.TaskDao

class TaskRepository(private val dao: TaskDao) {
    val allTasks = dao.getAllTasks()
    suspend fun insert(task: Task) = dao.insertTask(task)
    suspend fun delete(task: Task) = dao.deleteTask(task)
}