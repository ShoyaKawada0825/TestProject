import javax.swing.SwingUtilities;

public class Main {
	// アプリを起動し、タスク管理画面を表示する。
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			TaskRepository repository = new MySqlTaskRepository();
			TaskManagementController controller = new TaskManagementController(repository);
			TaskManagementFrame frame = new TaskManagementFrame(controller);
			frame.showWindow();
		});
	}
}
