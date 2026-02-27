public class Task {
	private final int id;
	private final String title;

	// タスク情報を保持するモデルを生成する。
	public Task(int id, String title) {
		this.id = id;
		this.title = title;
	}

	// タスクIDを返す。
	public int getId() {
		return id;
	}

	// タスクタイトルを返す。
	public String getTitle() {
		return title;
	}
}
