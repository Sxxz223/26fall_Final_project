package edu.sustech.xiangqi.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

//登录成功后的开始界面：点击"开始对局"才进入游戏
public final class StartFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final JButton startButton;
    private final JButton exitButton;

    public StartFrame(String username) {
        super("中国象棋 - 主菜单");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        //曜石黑渐变背景，与棋子的奢品风呼应
        JPanel root = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(0x1B1F26),
                        getWidth(), getHeight(), new Color(0x30363E)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };

        JLabel title = new JLabel("中 国 象 棋");
        title.setFont(new Font(Font.SERIF, Font.BOLD, 54));
        title.setForeground(new Color(0xE6C88A));

        // username 为 null 表示游客模式
        JLabel subtitle = new JLabel(
                username == null ? "游客模式" : "欢迎回来，" + username);
        subtitle.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
        subtitle.setForeground(new Color(0xAEB9C4));

        startButton = buildButton("开 始 对 局", 220, 54,
                new Color(0xE6C88A), new Color(0x14171B), null);
        exitButton = buildButton("退 出", 220, 44,
                new Color(0x22262C), new Color(0xAEB9C4),
                BorderFactory.createLineBorder(new Color(0x5A6470), 1));

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.CENTER;

        constraints.insets = new Insets(0, 0, 8, 0);
        root.add(title, constraints);
        constraints.insets = new Insets(0, 0, 56, 0);
        root.add(subtitle, constraints);
        constraints.insets = new Insets(0, 0, 24, 0);
        root.add(startButton, constraints);
        constraints.insets = new Insets(0, 0, 0, 0);
        root.add(exitButton, constraints);

        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
        setResizable(false);
    }

    public JButton getStartButton() {
        return startButton;
    }

    public JButton getExitButton() {
        return exitButton;
    }

    //扁平化菜单按钮：纯色底 + 去边框 + 加粗大号文字
    private static JButton buildButton(String text, int width, int height,
                                       Color background, Color foreground,
                                       javax.swing.border.Border border) {
        JButton button = new JButton(text);
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorderPainted(border != null);
        button.setBorder(border != null
                ? border
                : BorderFactory.createEmptyBorder());
        button.setPreferredSize(new Dimension(width, height));
        return button;
    }
}
