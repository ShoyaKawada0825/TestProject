import java.sql.SQLException;
import java.util.List;

public class TaskManagementController {
	private final TaskRepository taskRepository;

	// Repositoryを受け取り、タスク操作の窓口を作る。
	public TaskManagementController(TaskRepository taskRepository) {
		this.taskRepository = taskRepository;
	}

	// 入力値を検証してDBにタスクを登録する。
	public void registerTask(String title) throws SQLException {
		String normalizedTitle = title == null ? "" : title.trim();
		if (normalizedTitle.isEmpty()) {
			throw new IllegalArgumentException("タスク名を入力してください。");
		}

		taskRepository.insertTask(normalizedTitle);
	}

	// DBから登録済みタスク一覧を取得する。
	public List<Task> loadTasks() throws SQLException {
		return taskRepository.findAllTasks();
	}

	// 指定したタスクを削除する。
	public void deleteTask(int id) throws SQLException {
		taskRepository.deleteTaskById(id);
	}
}
