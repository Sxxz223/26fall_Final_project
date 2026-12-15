package edu.sustech.xiangqi.view;

import edu.sustech.xiangqi.model.Board;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public final class ChessFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final BoardPanel boardPanel;
    private final JLabel statusLabel;
    private final JLabel timerLabel;
    private final JLabel lastMoveLabel;
    private final JButton restartButton;
    private final JButton pauseButton;
    private final JButton saveButton;
    private final JButton loadButton;
    private final JButton undoButton;
    private final JButton giveupButton;
    private final JButton drawButton;

    //1px 圆角描边
    private static final class RoundedBorder extends AbstractBorder {
        private static final long serialVersionUID = 1L;

        private final Color color;

        RoundedBorder(Color color) {
            this.color = color;
        }

        @Override
        public void paintBorder(java.awt.Component c, Graphics g,
                                int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x + 1, y + 1, width - 3, height - 3, 18, 18);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(java.awt.Component c) {
            return new Insets(2, 2, 2, 2);
        }
    }

    //统一按键
    private static final class StyledButton extends JButton {
        private static final long serialVersionUID = 1L;

        private final Color top;
        private final Color bottom;
        private final Color hoverTop;
        private final Color hoverBottom;
        private final Color ring;
        private final Color pressedColor;

        StyledButton(String text, Color top, Color bottom,
                     Color hoverTop, Color hoverBottom, Color ring, Color foreground) {
            super(text);
            this.top = top;
            this.bottom = bottom;
            this.hoverTop = hoverTop;
            this.hoverBottom = hoverBottom;
            this.ring = ring;
            this.pressedColor = bottom.darker();
            setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
            setForeground(foreground);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new CompoundBorder(
                    new RoundedBorder(ring), new EmptyBorder(7, 20, 7, 20)));
        }

    
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            boolean hover = getModel().isRollover() && isEnabled();
            boolean pressed = getModel().isPressed() && isEnabled();
            g2.setPaint(pressed
                    ? pressedColor
                    : new GradientPaint(0, 0, hover ? hoverTop : top,
                    0, getHeight(), hover ? hoverBottom : bottom));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    //按键样式：主按钮（开始对局）和次按钮（其他功能）
    private static JButton styledButton(String text, boolean primary) {
        Color top = primary ? new Color(0xEFD49A) : new Color(0x343B44);
        Color bottom = primary ? new Color(0xD2AE72) : new Color(0x23282F);
        Color hoverTop = primary ? new Color(0xF7E1B0) : new Color(0x3E4650);
        Color hoverBottom = primary ? new Color(0xDBB97E) : new Color(0x2A3038);
        Color ring = primary ? new Color(0x8F7639) : new Color(0xA08A54);
        Color foreground = primary ? new Color(0x14171B) : new Color(0xE6C88A);
        return new StyledButton(text, top, bottom, hoverTop, hoverBottom, ring, foreground);
    }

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
        timerLabel.setText("▶ 红方 25:00    黑方 25:00　步时 1:00（读秒）");
        timerLabel.setPreferredSize(timerLabel.getPreferredSize());
        timerLabel.setText("红方 25:00    黑方 25:00");

        saveButton = styledButton("保存对局", false);
        loadButton = styledButton("读取对局", false);
        undoButton = styledButton("悔棋", false);
        pauseButton = styledButton("暂停", false);
        restartButton = styledButton("开始对局", true);
        giveupButton = styledButton("认输", false);
        drawButton = styledButton("求和", false);

        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(239, 218, 179));
        statusBar.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        leftPanel.add(statusLabel);
        leftPanel.add(timerLabel);
        leftPanel.add(lastMoveLabel = new JLabel("上一步：-"));
        statusBar.add(leftPanel, BorderLayout.WEST);
        JPanel middleButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        middleButtons.setOpaque(false);
        middleButtons.add(saveButton);
        middleButtons.add(pauseButton);
        middleButtons.add(undoButton);
        middleButtons.add(loadButton);
        middleButtons.add(giveupButton);
        middleButtons.add(drawButton);
        statusBar.add(middleButtons, BorderLayout.CENTER);
        statusBar.add(restartButton, BorderLayout.EAST);

        //实现窗口居中：GridBagLayout 是布局管理器
        JPanel container = new JPanel(new GridBagLayout()) {
            private final Image bg = new ImageIcon("aseets/game.gif").getImage();
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
            }
        };
        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(statusBar, BorderLayout.NORTH);
        center.add(boardPanel, BorderLayout.CENTER);
        container.add(center);

        setContentPane(container);
        setSize(1500, 1500);
        setMinimumSize(new Dimension(1000, 1000));//限制窗口最小尺寸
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

    public JButton getPauseButton() {
        return pauseButton;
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

    public JButton getGiveupButton() {
        return giveupButton;
    }

    public JButton getDrawButton() {
        return drawButton;
    }

    public JLabel getLastMoveLabel() {
        return lastMoveLabel;
    }
}
