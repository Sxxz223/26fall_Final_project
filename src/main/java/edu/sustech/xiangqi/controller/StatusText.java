package edu.sustech.xiangqi.controller;

import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.model.MoveRecord;

// 界面文案拼装：当前玩家/被将军提示、上一步描述
public final class StatusText {
    private StatusText() {}

    // "当前玩家：红方（被将军！）" / "当前玩家：黑方"
    public static String currentPlayer(Board board) {
        String player = board.isRedTurn() ? "红方" : "黑方";
        return board.isCheck()
                ? "当前玩家：" + player + "（被将军！）"
                : "当前玩家：" + player;
    }

    // "上一步：无" 或 "上一步：马 B1 -> C3（吃掉车）"
    public static String lastMove(Board board) {
        if (board.getHistory().isEmpty()) {
            return "上一步：无";
        }
        MoveRecord last = board.getHistory().get(board.getHistory().size() - 1);
        String text = String.format("上一步：%s %c%d -> %c%d",
                last.pieceName,
                'A' + last.fromCol, Board.ROWS - last.fromRow,
                'A' + last.toCol, Board.ROWS - last.toRow);
        if (last.capturedName != null) {
            text += String.format("（吃掉%s）", last.capturedName);
        }
        return text;
    }
}
