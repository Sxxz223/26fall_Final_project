package edu.sustech.xiangqi.controller;

import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.model.MoveRecord;
import edu.sustech.xiangqi.model.Piece;

// 界面文案拼装：当前玩家/被将军提示、上一步描述
public final class StatusText {
    // 红方记谱用中文数字，黑方记谱用阿拉伯数字
    private static final String[] CHINESE_NUMBERS = {"一", "二", "三", "四", "五", "六", "七", "八", "九"};

    private StatusText() {}

    // "当前玩家：红方（被将军！）" / "当前玩家：黑方"
    public static String currentPlayer(Board board) {
        String player = board.isRedTurn() ? "红方" : "黑方";
        return board.isCheck()
                ? "当前玩家：" + player + "（被将军！）"
                : "当前玩家：" + player;
    }

    // "上一步：无" 或按中国象棋记谱规则显示，如 "上一步：炮二平五"、"上一步：马8进7（吃掉车）"
    public static String lastMove(Board board) {
        if (board.getHistory().isEmpty()) {
            return "上一步：无";
        }
        MoveRecord last = board.getHistory().get(board.getHistory().size() - 1);
        String text = "上一步：" + notation(board, last);
        if (last.capturedName != null) {
            text += "（吃掉" + last.capturedName + "）";
        }
        return text;
    }

    // 一步棋转换成记谱：棋子名 + 起始纵线 + 进/退/平 + 步数或目标纵线
    private static String notation(Board board, MoveRecord last) {
        String distinct = disambiguation(board, last);
        String head = distinct == null
                ? last.pieceName + fileText(last.red, last.fromCol)
                : distinct + last.pieceName;
        // 横走记 "平" + 目标纵线
        if (last.fromRow == last.toRow) {
            return head + "平" + fileText(last.red, last.toCol);
        }
        boolean advance = last.red ? last.toRow < last.fromRow : last.toRow > last.fromRow;
        String direction = advance ? "进" : "退";
        // 马、相/象、仕/士斜走，记进退到目标纵线
        if (usesTargetFile(last.pieceName)) {
            return head + direction + fileText(last.red, last.toCol);
        }
        // 其余棋子直走，记进退步数
        return head + direction + numberText(last.red, Math.abs(last.toRow - last.fromRow));
    }

    // 同一纵线上有多枚同种同色棋子时，用 前/后（三枚用 前/中/后）代替起始纵线
    private static String disambiguation(Board board, MoveRecord last) {
        int[] rows = new int[Board.ROWS];
        int count = 0;
        for (int row = 0; row < Board.ROWS; row++) {
            // 竖直走子后目标格上是刚走的棋子，稍后再单独计入
            if (row == last.toRow && last.fromCol == last.toCol) {
                continue;
            }
            Piece piece = board.getPieceAt(row, last.fromCol);
            if (piece != null && piece.isRed() == last.red && piece.getName().equals(last.pieceName)) {
                rows[count] = row;
                count++;
            }
        }
        rows[count] = last.fromRow;
        count++;
        if (count < 2) {
            return null;
        }
        // 按 前 -> 后 排序：红方行号越小越靠前，黑方行号越大越靠前
        for (int i = 1; i < count; i++) {
            int key = rows[i];
            int j = i - 1;
            while (j >= 0 && (last.red ? rows[j] > key : rows[j] < key)) {
                rows[j + 1] = rows[j];
                j--;
            }
            rows[j + 1] = key;
        }
        int index = 0;
        while (rows[index] != last.fromRow) {
            index++;
        }
        if (count == 2) {
            return index == 0 ? "前" : "后";
        }
        if (count == 3) {
            return index == 0 ? "前" : (index == 1 ? "中" : "后");
        }
        // 四枚及以上只有兵/卒可能出现，按从前往后的序号记
        return numberText(last.red, index + 1);
    }

    // 马/相/象/仕/士的进退记目标纵线，其余棋子记步数
    private static boolean usesTargetFile(String pieceName) {
        return "马".equals(pieceName) || "相".equals(pieceName) || "象".equals(pieceName)
                || "仕".equals(pieceName) || "士".equals(pieceName);
    }

    // 纵线编号：红方从右向左为一~九，黑方从左向右为1~9
    private static String fileText(boolean red, int col) {
        return red ? CHINESE_NUMBERS[Board.COLS - 1 - col] : String.valueOf(col + 1);
    }

    private static String numberText(boolean red, int number) {
        return red ? CHINESE_NUMBERS[number - 1] : String.valueOf(number);
    }
}
