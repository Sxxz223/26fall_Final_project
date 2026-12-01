package edu.sustech.xiangqi.view;

import edu.sustech.xiangqi.user.UserStore;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;

// 注册窗口：从登录窗口弹出，填写用户名和密码（需二次确认）创建新用户
public final class RegisterDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    public RegisterDialog(JFrame owner, UserStore store, Consumer<String> onSuccess) {
        super(owner, "注册新用户", true); // true: 模态，注册期间锁定登录窗口
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTextField usernameField = new JTextField(16);
        JPasswordField passwordField = new JPasswordField(16);
        JPasswordField confirmField = new JPasswordField(16);
        JLabel messageLabel = new JLabel(" ");
        messageLabel.setForeground(new Color(177, 43, 39));
        messageLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));

        JButton registerButton = new JButton("注册并进入游戏");
        JButton backButton = new JButton("返回");

        // 注册：校验非空与两次密码一致，用户名重复时提示（防重复注册）
        registerButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirm = new String(confirmField.getPassword());
            if (username.isEmpty() || password.isEmpty()) {
                showMessage(messageLabel, "用户名和密码不能为空");
                return;
            }
            if (!password.equals(confirm)) {
                showMessage(messageLabel, "两次输入的密码不一致");
                return;
            }
            if (store.register(username, password)) {
                dispose();
                onSuccess.accept(username);
            } else {
                showMessage(messageLabel, "该用户名已被注册，请换一个");
            }
        });

        // 返回登录窗口
        backButton.addActionListener(e -> dispose());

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
        panel.add(new JLabel("确认密码"), constraints);
        constraints.gridx = 1;
        panel.add(confirmField, constraints);
        constraints.gridx = 0;
        constraints.gridy = 3;
        constraints.gridwidth = 2;
        panel.add(messageLabel, constraints);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);
        constraints.gridy = 4;
        panel.add(buttonPanel, constraints);

        add(panel);
        setSize(420, 360);
        setLocationRelativeTo(owner);
        setResizable(false);
    }

    private void showMessage(JLabel messageLabel, String text) {
        messageLabel.setText(text);
    }
}
