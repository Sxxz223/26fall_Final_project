package edu.sustech.xiangqi.view;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

//登录成功后的开始界面：点击"开始对局"才进入游戏
public final class StartFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private static final Color GOLD = new Color(0xE6C88A);
    private static final Color GOLD_DIM = new Color(0xB99B5E);
    private static final Color SILVER = new Color(0xAEB9C4);
    private static final Color INK = new Color(0x14171B);

    private final JButton startButton;
    private final JButton exitButton;

    //金色分隔纹样：对称渐隐线 + 中心菱形
    private static final class OrnamentPanel extends JPanel {
        OrnamentPanel() {
            setPreferredSize(new Dimension(340, 26));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int centerY = getHeight() / 2;
            int centerX = getWidth() / 2;

            //左右渐隐金线
            g2.setPaint(new GradientPaint(0, centerY, new Color(185, 155, 94, 0),
                    centerX - 26, centerY, GOLD_DIM));
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawLine(0, centerY, centerX - 26, centerY);
            g2.setPaint(new GradientPaint(centerX + 26, centerY, GOLD_DIM,
                    getWidth(), centerY, new Color(185, 155, 94, 0)));
            g2.drawLine(centerX + 26, centerY, getWidth(), centerY);

            //中心菱形
            g2.setColor(GOLD);
            int s = 5;
            int[] xs = {centerX, centerX + s, centerX, centerX - s};
            int[] ys = {centerY - s, centerY, centerY + s, centerY};
            g2.fillPolygon(xs, ys, 4);
            g2.dispose();
        }
    }

    //扁平化菜单按钮：纯色底 + 悬停变色 + 加粗大号文字
    private static JButton buildButton(String text, int width, int height,
                                       Color background, Color foreground,
                                       Color hoverBackground,
                                       javax.swing.border.Border border, int fontSize) {
        JButton button = new JButton(text);
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, fontSize));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorderPainted(border != null);
        button.setBorder(border != null
                ? border
                : BorderFactory.createEmptyBorder());
        button.setPreferredSize(new Dimension(width, height));
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                button.setBackground(hoverBackground);
            }

            @Override
            public void mouseExited(MouseEvent event) {
                button.setBackground(background);
            }
        });
        return button;
    }

    public StartFrame(String username) {
        super("中国象棋 - 主菜单");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        //曜石黑渐变背景，与对局界面的奢品棋子呼应
        JPanel root = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setPaint(new GradientPaint(0, 0, new Color(0x1B1F26),
                        getWidth(), getHeight(), new Color(0x30363E)));
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.dispose();
            }
        };
        root.setPreferredSize(new Dimension(680, 540));

        JLabel title = new JLabel("中 国 象 棋");
        title.setFont(new Font(Font.SERIF, Font.BOLD, 52));
        title.setForeground(GOLD);

        JPanel ornament = new OrnamentPanel();

        JLabel subtitle = new JLabel(
                username == null ? "游 客 模 式" : "欢迎回来，" + username);
        subtitle.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
        subtitle.setForeground(SILVER);

        startButton = buildButton("开 始 对 局", 260, 58,
                GOLD, INK, new Color(0xF2D9A0), null, 22);
        exitButton = buildButton("退 出", 260, 46,
                new Color(0x22262C), GOLD, new Color(0x2E343C),
                BorderFactory.createLineBorder(GOLD_DIM, 1), 18);

        JLabel footer = new JLabel("SUSTECH · 26 Fall Final Project");
        footer.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        footer.setForeground(new Color(0x6E7883));

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.CENTER;

        constraints.insets = new Insets(120, 0, 0, 0);
        root.add(title, constraints);
        constraints.insets = new Insets(14, 0, 10, 0);
        root.add(ornament, constraints);
        constraints.insets = new Insets(0, 0, 52, 0);
        root.add(subtitle, constraints);
        constraints.insets = new Insets(0, 0, 22, 0);
        root.add(startButton, constraints);
        constraints.insets = new Insets(0, 0, 0, 0);
        root.add(exitButton, constraints);
        constraints.insets = new Insets(44, 0, 0, 0);
        root.add(footer, constraints);

        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
        setResizable(false);
        getRootPane().setDefaultButton(startButton); //回车键直接开始对局
    }

    public JButton getStartButton() {
        return startButton;
    }

    public JButton getExitButton() {
        return exitButton;
    }
}
