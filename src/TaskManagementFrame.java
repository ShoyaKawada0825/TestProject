import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class TaskManagementFrame extends JFrame {
	private static final String WINDOW_TITLE = "タスク管理画面";
	private static final String GUIDE_TEXT = "管理するタスクを入力して下さい";

	private final TaskManagementController controller;
	private final JTextField taskInputField;
	private final JPanel taskListPanel;

	// Controllerを受け取り、画面初期化と初回データ読み込みを行う。
	public TaskManagementFrame(TaskManagementController controller) {
		this.controller = controller;
		this.taskInputField = new JTextField();
		this.taskListPanel = new JPanel();

		initializeFrame();
		initializeComponents();
		refreshTaskList();
	}

	// ウィンドウを表示する。
	public void showWindow() {
		setVisible(true);
	}

	// フレーム基本設定（サイズ、レイアウト、余白）を行う。
	private void initializeFrame() {
		setTitle(WINDOW_TITLE);
		setSize(420, 420);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout(10, 10));
		((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
	}

	// ガイド文、入力欄、登録ボタン、一覧表示を配置する。
	private void initializeComponents() {
		JLabel guideLabel = new JLabel(GUIDE_TEXT, SwingConstants.LEFT);
		guideLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
		add(guideLabel, BorderLayout.NORTH);

		JPanel centerPanel = new JPanel(new BorderLayout(10, 14));

		JPanel inputPanel = new JPanel(new BorderLayout(8, 8));
		taskInputField.setFont(new Font("SansSerif", Font.PLAIN, 14));
		taskInputField.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(new Color(190, 190, 190)),
			BorderFactory.createEmptyBorder(8, 10, 8, 10)
		));
		inputPanel.add(taskInputField, BorderLayout.NORTH);

		JButton registerButton = createRoundedButton("登録する", new Color(0, 150, 136));
		registerButton.addActionListener(event -> registerTaskAndRefresh());
		JPanel buttonWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		buttonWrapper.add(registerButton);
		inputPanel.add(buttonWrapper, BorderLayout.CENTER);

		centerPanel.add(inputPanel, BorderLayout.NORTH);

		taskListPanel.setLayout(new BoxLayout(taskListPanel, BoxLayout.Y_AXIS));
		taskListPanel.setBackground(Color.WHITE);
		JScrollPane listScrollPane = new JScrollPane(taskListPanel);
		listScrollPane.setPreferredSize(new Dimension(360, 220));

		JPanel listPanel = new JPanel(new BorderLayout(6, 6));
		JLabel listLabel = new JLabel("登録済みタスク", SwingConstants.LEFT);
		listLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
		listPanel.add(listLabel, BorderLayout.NORTH);
		listPanel.add(listScrollPane, BorderLayout.CENTER);
		centerPanel.add(listPanel, BorderLayout.CENTER);

		add(centerPanel, BorderLayout.CENTER);
	}

	// 入力値を登録し、登録結果を一覧へ反映する。
	private void registerTaskAndRefresh() {
		try {
			controller.registerTask(taskInputField.getText());
			taskInputField.setText("");
			refreshTaskList();
		} catch (IllegalArgumentException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "入力エラー", JOptionPane.WARNING_MESSAGE);
		} catch (SQLException ex) {
			showDbError("DB登録に失敗しました", ex);
		}
	}

	// DBから一覧を読み込み、各タスク行を再描画する。
	private void refreshTaskList() {
		try {
			List<Task> tasks = controller.loadTasks();
			taskListPanel.removeAll();

			for (int index = 0; index < tasks.size(); index++) {
				Task task = tasks.get(index);
				taskListPanel.add(createTaskRow(task, index + 1));
				taskListPanel.add(Box.createVerticalStrut(8));
			}

			taskListPanel.revalidate();
			taskListPanel.repaint();
		} catch (SQLException ex) {
			showDbError("DB参照に失敗しました", ex);
		}
	}

	// タスク表示ラベルと削除ボタンを持つ1行を生成する。
	private JPanel createTaskRow(Task task, int displayNumber) {
		JPanel rowPanel = new JPanel(new BorderLayout(8, 0));
		rowPanel.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(new Color(220, 220, 220)),
			BorderFactory.createEmptyBorder(8, 10, 8, 10)
		));
		rowPanel.setBackground(Color.WHITE);
		rowPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
		rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

		JLabel titleLabel = new JLabel(displayNumber + ": " + task.getTitle());
		titleLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
		rowPanel.add(titleLabel, BorderLayout.CENTER);

		JButton deleteButton = createRoundedButton("削除", new Color(220, 53, 69));
		deleteButton.setFont(new Font("SansSerif", Font.BOLD, 12));
		deleteButton.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
		deleteButton.addActionListener(event -> deleteTaskAndRefresh(task));
		rowPanel.add(deleteButton, BorderLayout.EAST);

		return rowPanel;
	}

	// 選択されたタスクを削除して一覧を更新する。
	private void deleteTaskAndRefresh(Task task) {
		int result = JOptionPane.showConfirmDialog(
			this,
			"「" + task.getTitle() + "」を削除しますか？",
			"削除確認",
			JOptionPane.YES_NO_OPTION
		);
		if (result != JOptionPane.YES_OPTION) {
			return;
		}

		try {
			controller.deleteTask(task.getId());
			refreshTaskList();
		} catch (SQLException ex) {
			showDbError("DB削除に失敗しました", ex);
		}
	}

	// DBエラー内容をダイアログに表示する。
	private void showDbError(String title, SQLException ex) {
		String message = title + "\n" + ex.getClass().getSimpleName() + ": " + ex.getMessage();
		JOptionPane.showMessageDialog(this, message, "DBエラー", JOptionPane.ERROR_MESSAGE);
	}

	// 丸みのある見た目のボタンを作成する。
	private JButton createRoundedButton(String text, Color backgroundColor) {
		JButton button = new JButton(text) {
			// ボタン背景を角丸で描画し、押下時は色を少し濃くする。
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

				Color fillColor = getModel().isArmed() ? backgroundColor.darker() : backgroundColor;
				g2.setColor(fillColor);
				g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
				g2.setColor(backgroundColor.darker());
				g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
				g2.dispose();

				super.paintComponent(g);
			}
		};

		button.setFont(new Font("SansSerif", Font.BOLD, 14));
		button.setForeground(Color.WHITE);
		button.setContentAreaFilled(false);
		button.setFocusPainted(false);
		button.setOpaque(false);
		button.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
		button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		return button;
	}
}
