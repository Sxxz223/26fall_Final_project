package edu.sustech.xiangqi;

import edu.sustech.xiangqi.controller.ChessController;
import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.user.UserStore;
import edu.sustech.xiangqi.view.ChessFrame;
import edu.sustech.xiangqi.view.LoginFrame;

import javax.swing.SwingUtilities;

// 程序入口：先登录（或游客模式），成功后打开游戏窗口
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // 用户信息持久化到项目根目录的 users.txt
                UserStore store = new UserStore("users.txt");

                // 登录/注册成功后回调打开游戏；username 为 null 表示游客模式
                new LoginFrame(store, username -> {
                    Board board = new Board();
                    ChessFrame frame = new ChessFrame(board, username);
                    ChessController controller = new ChessController(
                            board, frame.getBoardPanel(), frame.getStatusLabel(), frame.getTimerLabel());

                    frame.getBoardPanel().addMouseListener(controller);
                    frame.getRestartButton().addActionListener(e -> controller.restartGame());
                    frame.getSaveButton().addActionListener(e -> controller.saveGame());
                    frame.getLoadButton().addActionListener(e -> controller.loadGame());
                    frame.getUndoButton().addActionListener(e -> controller.undoMove());
                    frame.setVisible(true);
                }).setVisible(true);
            }
        });
    }
}
