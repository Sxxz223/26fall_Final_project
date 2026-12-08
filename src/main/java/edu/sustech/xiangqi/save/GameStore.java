package edu.sustech.xiangqi.save;

import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.model.Piece;
import edu.sustech.xiangqi.view.LoginFrame;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

// 存档/读档：文本格式保存棋盘、当前回合与走棋历史，带完整格式校验与异常处理
public class GameStore {
    private static final String HEADER = "#XQSAVE1";
    private static final String EMPTY = "--";

    //存档格式异常：message 面向用户展示
    public static class SaveFormatException extends Exception {
        private static final long serialVersionUID = 1L;

        public SaveFormatException(String message) {
            super(message);
        }
    }

    //保存对局：棋盘 + 回合 + 走棋历史写入文本文件
    public void save(Board board, File file) throws IOException {
        try (Writer writer = new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8)) {
            writer.write(HEADER + "\n");
            writer.write("Name" + LoginFrame.userName + "\n");
            writer.write("TURN " + (board.isRedTurn() ? "R" : "B") + "\n");
            
            for (int row = 0; row < Board.ROWS; row++) {
                StringBuilder line = new StringBuilder("ROW");
                for (int col = 0; col < Board.COLS; col++) {
                    line.append(' ');
                    Piece piece = board.getPieceAt(row, col);
                    if (piece == null) {
                        line.append(EMPTY);
                    } else {
                        line.append(piece.isRed() ? "R" : "B").append(piece.getName());
                    }
                }
                writer.write(line + "\n");
            }

            writer.write("HISTORY " + board.getHistory().size() + "\n");
            for (Board.MoveRecord record : board.getHistory()) {
                writer.write(record.fromRow + "," + record.fromCol + ","
                        + record.toRow + "," + record.toCol + ","
                        + (record.red ? "1" : "0") + ","
                        + record.pieceName + ","
                        + (record.capturedName == null ? EMPTY : record.capturedName) + "\n");
            }
        }
    }

    //读取对局：全部校验通过后才写入棋盘，避免损坏存档破坏当前局面
    public void load(Board board, File file) throws IOException, SaveFormatException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {

            // 表头校验
            if (!HEADER.equals(reader.readLine())) {
                throw new SaveFormatException("不是有效的象棋存档文件");
            }
            //用户名校验
            String nameLine = requireLine(reader).trim();
            if (!nameLine.equals("Name" + LoginFrame.userName )) {
                throw new SaveFormatException("用户名不一致");
            }
            // 回合校验
            String[] turnTokens = requireLine(reader).trim().split("\\s+");
            if (turnTokens.length != 2 || !turnTokens[0].equals("TURN")
                    || !(turnTokens[1].equals("R") || turnTokens[1].equals("B"))) {
                throw new SaveFormatException("存档回合数据损坏");
            }
            boolean redTurn = turnTokens[1].equals("R");

            // 棋盘校验：10 行 × 9 列，棋子编码合法
            Piece[][] restored = new Piece[Board.ROWS][Board.COLS];
            int redCount = 0;
            int blackCount = 0;
            int redGenerals = 0;
            int blackGenerals = 0;
            for (int row = 0; row < Board.ROWS; row++) {
                String[] tokens = requireLine(reader).trim().split("\\s+");
                if (tokens.length != Board.COLS + 1 || !tokens[0].equals("ROW")) {
                    throw new SaveFormatException("存档棋盘第 " + (row + 1) + " 行损坏");
                }
                for (int col = 0; col < Board.COLS; col++) {
                    String token = tokens[col + 1];
                    if (token.equals(EMPTY)) {
                        continue;
                    }
                    if (token.length() < 2) {
                        throw new SaveFormatException("存档棋子编码无效: " + token);
                    }
                    boolean red = token.charAt(0) == 'R';
                    String name = token.substring(1);
                    if (!isValidName(red, name)) {
                        throw new SaveFormatException("存档棋子编码无效: " + token);
                    }
                    if (name.equals("帅") || name.equals("将")) {
                        if (red) {
                            redGenerals++;
                        } else {
                            blackGenerals++;
                        }
                    } else if (red) {
                        redCount++;
                    } else {
                        blackCount++;
                    }
                    restored[row][col] = createPiece(red, name);
                }
            }
            // 每方将/帅必须恰好一枚，棋子数量不超过 16
            if (redGenerals != 1 || blackGenerals != 1) {
                throw new SaveFormatException("存档中双方将/帅数量异常");
            }
            if (redCount > 15 || blackCount > 15) {
                throw new SaveFormatException("存档中棋子数量异常");
            }

            // 走棋历史校验
            String[] historyTokens = requireLine(reader).trim().split("\\s+");
            if (historyTokens.length != 2 || !historyTokens[0].equals("HISTORY")) {
                throw new SaveFormatException("存档历史区头损坏");
            }
            int historySize = parseIntOrThrow(historyTokens[1], "走棋历史条数损坏");
            if (historySize < 0) {
                throw new SaveFormatException("走棋历史条数损坏");
            }
            List<Board.MoveRecord> records = new ArrayList<>();
            for (int i = 0; i < historySize; i++) {
                String[] fields = requireLine(reader).trim().split(",");
                if (fields.length != 7) {
                    throw new SaveFormatException("第 " + (i + 1) + " 条走棋历史损坏");
                }
                int fromRow = parseIntOrThrow(fields[0], "走棋历史坐标损坏");
                int fromCol = parseIntOrThrow(fields[1], "走棋历史坐标损坏");
                int toRow = parseIntOrThrow(fields[2], "走棋历史坐标损坏");
                int toCol = parseIntOrThrow(fields[3], "走棋历史坐标损坏");
                if (!board.isInside(fromRow, fromCol) || !board.isInside(toRow, toCol)) {
                    throw new SaveFormatException("走棋历史坐标越界");
                }
                if (!fields[4].equals("0") && !fields[4].equals("1")) {
                    throw new SaveFormatException("走棋历史走子方损坏");
                }
                boolean red = fields[4].equals("1");
                if (!isValidName(red, fields[5])) {
                    throw new SaveFormatException("走棋历史棋子名损坏");
                }
                String capturedName = null;
                if (!fields[6].equals(EMPTY)) {
                    if (!isValidName(!red, fields[6])) {
                        throw new SaveFormatException("走棋历史被吃棋子名损坏");
                    }
                    capturedName = fields[6];
                }
                records.add(new Board.MoveRecord(
                        fromRow, fromCol, toRow, toCol, red, fields[5], capturedName));
            }

            // 全部校验通过，写入棋盘
            board.clearPieces();
            for (int row = 0; row < Board.ROWS; row++) {
                for (int col = 0; col < Board.COLS; col++) {
                    if (restored[row][col] != null) {
                        board.setPieceAt(row, col, restored[row][col]);
                    }
                }
            }
            board.restoreHistory(records);
            board.setTurn(redTurn);
            board.resetGameState();
        }
    }

    //读取必须存在的下一行
    private String requireLine(BufferedReader reader) throws IOException, SaveFormatException {
        String line = reader.readLine();
        if (line == null) {
            throw new SaveFormatException("存档文件内容不完整");
        }
        return line;
    }

    private int parseIntOrThrow(String text, String message) throws SaveFormatException {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new SaveFormatException(message);
        }
    }

    //棋子名与颜色匹配校验：马/车/炮双方共用，其余名称区分红黑
    private boolean isValidName(boolean red, String name) {
        if (name.equals("马") || name.equals("车") || name.equals("炮")) {
            return true;
        }
        if (name.equals("帅") || name.equals("仕") || name.equals("相") || name.equals("兵")) {
            return red;
        }
        if (name.equals("将") || name.equals("士") || name.equals("象") || name.equals("卒")) {
            return !red;
        }
        return false;
    }

    private Piece createPiece(boolean red, String name) {
        return Board.createPieceByName(red, name); // 映射统一放在模型层
    }
}
