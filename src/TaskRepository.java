import java.sql.SQLException;
import java.util.List;

public interface TaskRepository {
	// タスクを1件登録する。
	void insertTask(String title) throws SQLException;

	// 登録済みタスク一覧を取得する。
	List<Task> findAllTasks() throws SQLException;

	// タスクIDを指定して1件削除する。
	void deleteTaskById(int id) throws SQLException;
}
