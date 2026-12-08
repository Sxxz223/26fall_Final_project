package edu.sustech.xiangqi.controller;

import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.save.GameStore;
import edu.sustech.xiangqi.view.BoardPanel;
import edu.sustech.xiangqi.view.LoginFrame;
import java.io.File;
import java.io.IOException;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

// 存读档的界面交互：游客校验、文件选择、调用 GameStore、结果弹窗
public final class GamePersistenceUI {
    private GamePersistenceUI() {}

    public static void saveGame(Board board, BoardPanel parent) {
        // 游客模式无法保存对局
        if (LoginFrame.isGuest == true) {
            JOptionPane.showMessageDialog(parent,
                    "游客模式无法保存对局，请注册或登录后再尝试", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("保存对局");
        chooser.setFileFilter(new FileNameExtensionFilter("象棋存档 (*.txt)", "txt"));
        chooser.setSelectedFile(new File("xiangqi-save.txt"));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = ensureTxtExtension(chooser.getSelectedFile());
        try {
            new GameStore().save(board, file);
            JOptionPane.showMessageDialog(parent,
                    "对局已保存到：\n" + file.getAbsolutePath(),
                    "保存成功", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(parent,
                    "保存失败：" + e.getMessage(), "保存出错", JOptionPane.ERROR_MESSAGE);
        }
    }

    // afterLoad：读档成功后、弹出"读取成功"之前，回调控制器刷新选中/文字/将军特效
    public static void loadGame(Board board, BoardPanel parent, Runnable afterLoad) {
        // 游客模式下无法读取对局
        if (LoginFrame.isGuest == true) {
            JOptionPane.showMessageDialog(parent,
                    "游客模式无法读取对局，请注册或登录后再尝试", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("读取对局");
        chooser.setFileFilter(new FileNameExtensionFilter("象棋存档 (*.txt)", "txt"));
        if (chooser.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        try {
            new GameStore().load(board, file);
            afterLoad.run();
            JOptionPane.showMessageDialog(parent,
                    "对局已读取：" + file.getName(), "读取成功", JOptionPane.INFORMATION_MESSAGE);
        } catch (GameStore.SaveFormatException e) {
            JOptionPane.showMessageDialog(parent,
                    e.getMessage(), "存档无效", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(parent,
                    "读取失败：" + e.getMessage(), "读取出错", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 保存时补全 .txt 扩展名
    private static File ensureTxtExtension(File file) {
        if (file.getName().toLowerCase().endsWith(".txt")) {
            return file;
        }
        return new File(file.getParentFile(), file.getName() + ".txt");
    }
}
