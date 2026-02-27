import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MySqlTaskRepository implements TaskRepository {
	private static final String DEFAULT_DB_URL = "jdbc:mysql://localhost:3306/task_app?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Tokyo";
	private static final String DEFAULT_DB_USER = "root";
	private static final String DEFAULT_DB_PASSWORD = "";

	// タスクをDBへ登録する。
	@Override
	public void insertTask(String title) throws SQLException {
		String sql = "INSERT INTO tasks(title) VALUES (?)";

		try (Connection connection = createConnection();
			 PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setString(1, title);
			statement.executeUpdate();
		}
	}

	// 登録済みタスクを新しい順で取得する。
	@Override
	public List<Task> findAllTasks() throws SQLException {
		String sql = "SELECT id, title FROM tasks ORDER BY id ASC";
		List<Task> tasks = new ArrayList<>();

		try (Connection connection = createConnection();
			 PreparedStatement statement = connection.prepareStatement(sql);
			 ResultSet resultSet = statement.executeQuery()) {

			while (resultSet.next()) {
				int id = resultSet.getInt("id");
				String title = resultSet.getString("title");
				tasks.add(new Task(id, title));
			}
		}

		return tasks;
	}

	// タスクIDを指定して1件削除する。
	@Override
	public void deleteTaskById(int id) throws SQLException {
		String sql = "DELETE FROM tasks WHERE id = ?";

		try (Connection connection = createConnection();
			 PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setInt(1, id);
			statement.executeUpdate();
		}
	}

	// MySQL接続を作成する（環境変数があれば優先）。
	private Connection createConnection() throws SQLException {
		String dbUrl = getEnvOrDefault("TASK_DB_URL", DEFAULT_DB_URL);
		String dbUser = getEnvOrDefault("TASK_DB_USER", DEFAULT_DB_USER);
		String dbPassword = getEnvOrDefault("TASK_DB_PASSWORD", DEFAULT_DB_PASSWORD);
		return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
	}

	// 環境変数の値を取得し、未設定ならデフォルト値を返す。
	private String getEnvOrDefault(String key, String defaultValue) {
		String value = System.getenv(key);
		if (value == null || value.isBlank()) {
			return defaultValue;
		}
		return value;
	}
}
