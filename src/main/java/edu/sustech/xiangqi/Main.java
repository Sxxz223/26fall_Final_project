package edu.sustech.xiangqi;

import edu.sustech.xiangqi.controller.ChessController;
import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.user.UserStore;
import edu.sustech.xiangqi.view.*;

import javax.swing.SwingUtilities;

// 程序入口：先登录（或游客模式），再显示开始界面，点击"开始对局"后进入游戏
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // 用户信息持久化到项目根目录的 users.txt
                UserStore store = new UserStore("users.txt");

                // 登录/注册成功后回调打开开始界面；username 为 null 表示游客模式
                new LoginFrame(store, Main::openStartScreen).setVisible(true);
            }
        });
    }

    //开始界面：点击"开始对局"进入游戏，"退出"直接关闭程序
    private static void openStartScreen(String username) {
        StartFrame startFrame = new StartFrame(username);
        startFrame.getStartButton().addActionListener(e -> {
            startFrame.dispose();
            openGame(username);
        });
        startFrame.getExitButton().addActionListener(e -> startFrame.dispose());
        startFrame.setVisible(true);
    }

    //创建棋盘并打开游戏窗口
    private static void openGame(String username) {
        Board board = new Board();
        ChessFrame frame = new ChessFrame(board, username);
        ChessController controller = new ChessController(board, frame.getBoardPanel(),
                frame.getStatusLabel(), frame.getTimerLabel(), frame.getLastMoveLabel(),
                frame.getPauseButton(), frame.getRestartButton(), frame.getGiveupButton(), frame.getDrawButton());

        frame.getBoardPanel().addMouseListener(controller);
        frame.getRestartButton().addActionListener(e -> controller.startOrRestartGame());
        frame.getPauseButton().addActionListener(e -> controller.togglePause());
        frame.getSaveButton().addActionListener(e -> controller.saveGame());
        frame.getLoadButton().addActionListener(e -> controller.loadGame());
        frame.getUndoButton().addActionListener(e -> controller.undoMove());
        frame.getGiveupButton().addActionListener(e -> controller.giveUp());
        frame.getDrawButton().addActionListener(e -> controller.offerDraw());
        frame.setVisible(true);
    }
}
