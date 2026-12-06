package edu.sustech.xiangqi.view;

import edu.sustech.xiangqi.model.Board;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import javax.swing.*;

public final class ChessFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final BoardPanel boardPanel;
    private final JLabel statusLabel;
    private final JLabel timerLabel;
    private final JButton restartButton;
    private final JButton saveButton;
    private final JButton loadButton;
    private final JButton undoButton;

    public ChessFrame(Board board, String username) {
        // username 为 null 表示游客模式
        super(username == null ? "中国象棋 - 游客模式" : "中国象棋 - 用户：" + username);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        boardPanel = new BoardPanel(board);

        //顶部状态栏：当前玩家/计时 + 存读档按钮 + 重新开始
        statusLabel = new JLabel("当前玩家：红方");
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));

        //对局计时：每方 25 分钟，每步限时 1 分钟，每步 +5 秒
        timerLabel = new JLabel("红方 25:00    黑方 25:00");
        timerLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));

        //按最长文本固定标签宽度，避免将军/读秒/终局提示引起文本变长、棋盘偏移
        statusLabel.setText("对局结束：黑方获胜（吃掉对方将帅）");
        statusLabel.setPreferredSize(statusLabel.getPreferredSize());
        statusLabel.setText("当前玩家：红方");
        timerLabel.setText("▶ 红方 25:00    黑方 25:00（读秒）");
        timerLabel.setPreferredSize(timerLabel.getPreferredSize());
        timerLabel.setText("红方 25:00    黑方 25:00");

        saveButton = new JButton("保存对局");
        loadButton = new JButton("读取对局");
        undoButton = new JButton("悔棋");
        restartButton = new JButton("重新开始");
        for (JButton button : new JButton[]{saveButton, loadButton, undoButton, restartButton}) {
            button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        }

        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(239, 218, 179));
        statusBar.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        leftPanel.add(statusLabel);
        leftPanel.add(timerLabel);
        statusBar.add(leftPanel, BorderLayout.WEST);
        JPanel middleButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        middleButtons.setOpaque(false);
        middleButtons.add(saveButton);
        middleButtons.add(undoButton);
        middleButtons.add(loadButton);
        statusBar.add(middleButtons, BorderLayout.CENTER);
        statusBar.add(restartButton, BorderLayout.EAST);

        //实现窗口居中：GridBagLayout 是布局管理器
        JPanel container = new JPanel(new GridBagLayout());
        container.setBackground(new Color(239, 218, 179));
        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(statusBar, BorderLayout.NORTH);
        center.add(boardPanel, BorderLayout.CENTER);
        container.add(center);

        setContentPane(container);
        setSize(1000, 1000);
        setMinimumSize(new Dimension(750, 850));//限制窗口最小尺寸
        setLocationRelativeTo(null);
        //允许调整窗口大小
        setResizable(true);
    }

    public BoardPanel getBoardPanel() {
        return boardPanel;
    }

    public JLabel getStatusLabel() {
        return statusLabel;
    }

    public JLabel getTimerLabel() {
        return timerLabel;
    }

    public JButton getRestartButton() {
        return restartButton;
    }

    public JButton getSaveButton() {
        return saveButton;
    }

    public JButton getLoadButton() {
        return loadButton;
    }

    public JButton getUndoButton() {
        return undoButton;
    }
}
