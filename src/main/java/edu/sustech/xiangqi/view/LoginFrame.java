package edu.sustech.xiangqi.view;

import edu.sustech.xiangqi.user.UserStore;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

// 登录窗口：用户注册、登录和游客模式三种进入方式，成功后通过回调打开游戏
public final class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    public static boolean isGuest = false;
    public LoginFrame(UserStore store, Consumer<String> onSuccess) {
        super("中国象棋 - 登录");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTextField usernameField = new JTextField(16);
        JPasswordField passwordField = new JPasswordField(16);
        JLabel messageLabel = new JLabel(" ");
        messageLabel.setForeground(new Color(177, 43, 39));
        messageLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));

        JButton loginButton = new JButton("登录");
        JButton registerButton = new JButton("注册");
        JButton guestButton = new JButton("游客模式");

        // 登录：校验用户名密码
        Runnable loginAction = () -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            if (username.isEmpty() || password.isEmpty()) {
                showMessage(messageLabel, "用户名和密码不能为空");
                return;
            }
            if (store.login(username, password)) {
                dispose();
                onSuccess.accept(username);
            } else {
                showMessage(messageLabel, "用户名或密码错误");
            }
        };
        loginButton.addActionListener(e -> loginAction.run());

        // 注册：弹出新窗口创建账号，成功后直接进入游戏
        registerButton.addActionListener(e -> new RegisterDialog(this, store, username -> {
            dispose(); // 关闭登录窗口
            onSuccess.accept(username);
        }).setVisible(true));

        // 游客模式：无需注册直接进入
        guestButton.addActionListener(e -> {
            dispose();
            isGuest = true;
            onSuccess.accept(null);
        });

        // 密码框内按回车直接登录
        passwordField.addActionListener(e -> loginAction.run());

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(239, 218, 179));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(6, 6, 6, 6);
        constraints.fill = GridBagConstraints.HORIZONTAL;

        constraints.gridx = 0;
        constraints.gridy = 0;
        panel.add(new JLabel("用户名"), constraints);
        constraints.gridx = 1;
        panel.add(usernameField, constraints);
        constraints.gridx = 0;
        constraints.gridy = 1;
        panel.add(new JLabel("密码"), constraints);
        constraints.gridx = 1;
        panel.add(passwordField, constraints);
        constraints.gridx = 0;
        constraints.gridy = 2;
        constraints.gridwidth = 2;
        panel.add(messageLabel, constraints);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        buttonPanel.add(guestButton);
        constraints.gridy = 3;
        panel.add(buttonPanel, constraints);

        add(panel);
        setSize(420, 280);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void showMessage(JLabel messageLabel, String text) {
        messageLabel.setText(text);
    }
}
