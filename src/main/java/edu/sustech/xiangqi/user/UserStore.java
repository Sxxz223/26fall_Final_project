package edu.sustech.xiangqi.user;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.LinkedHashMap;
import java.util.Map;

// 保存/读取用户信息：支持注册（防重复）、登录校验，数据写入 users.txt
public class UserStore {
    private final File file;
    // key: 用户名, value: 密码的 SHA-256 摘要
    private final Map<String, String> users = new LinkedHashMap<>();

    public UserStore(String path) {
        this.file = new File(path);
        load();
    }

    //启动时从文件读回已注册用户
    private void load() {
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                int separator = line.indexOf(':');
                if (separator <= 0 || separator == line.length() - 1) {
                    continue;
                }
                users.put(line.substring(0, separator), line.substring(separator + 1));
            }
        } catch (IOException e) {
            // 读取失败时按空用户表处理，不影响游客模式进入
        }
    }

    //注册成功后写回文件，下次启动仍可登录
    private void save() {
        try (Writer writer = new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8)) {
            for (Map.Entry<String, String> entry : users.entrySet()) {
                writer.write(entry.getKey() + ":" + entry.getValue() + "\n");
            }
        } catch (IOException e) {
            // 保存失败只影响下次启动，本次会话仍可继续使用
        }
    }

    /**
     * 注册新用户
     * @return 是否注册成功；用户名已存在或用户名/密码为空时返回 false（防重复注册）
     */
    public boolean register(String username, String password) {
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            return false;
        }
        if (users.containsKey(username)) {
            return false;
        }
        users.put(username, hash(password));
        save();
        return true;
    }

    /**
     * 登录校验
     * @return 用户名存在且密码正确时返回 true
     */
    public boolean login(String username, String password) {
        String stored = users.get(username);
        return stored != null && stored.equals(hash(password));
    }

    //密码只保存 SHA-256 摘要，避免明文落盘
    private static String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte b : bytes) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 不可用", e);
        }
    }
}
