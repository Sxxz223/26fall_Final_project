package edu.sustech.xiangqi.model;

import edu.sustech.xiangqi.model.Pieces.AdvisorPiece;
import edu.sustech.xiangqi.model.Pieces.CannonPiece;
import edu.sustech.xiangqi.model.Pieces.ChariotPiece;
import edu.sustech.xiangqi.model.Pieces.ElephantPiece;
import edu.sustech.xiangqi.model.Pieces.GeneralPiece;
import edu.sustech.xiangqi.model.Pieces.HorsePiece;
import edu.sustech.xiangqi.model.Pieces.SoldierPiece;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

// 棋盘：保存棋子数据，并编排走子、悔棋、将军与胜负判定
public class Board {
    // 对局状态
    public enum GameState {
        PLAYING,
        RED_WIN,
        BLACK_WIN,
        DRAW
    }

    // 棋盘大小
    public static final int ROWS = 10;
    public static final int COLS = 9;

    // 悔棋所需的单步信息
    private static final class UndoEntry {
        final int fromRow;
        final int fromCol;
        final int toRow;
        final int toCol;
        final Piece moved;
        final Piece captured; // null 表示未吃子

        UndoEntry(int fromRow, int fromCol, int toRow, int toCol, Piece moved, Piece captured) {
            this.fromRow = fromRow;
            this.fromCol = fromCol;
            this.toRow = toRow;
            this.toCol = toCol;
            this.moved = moved;
            this.captured = captured;
        }
    }

    // 对局状态与结束原因（"绝杀"/"困毙"/"吃掉对方将帅"，进行中为 null）
    private GameState gameState = GameState.PLAYING;
    private String endReason = null;

    // 棋盘数据与回合
    private final Piece[][] pieces = new Piece[ROWS][COLS];
    private boolean redTurn = true; // true=红方行动

    // 走棋历史与悔棋栈
    private final List<MoveRecord> history = new ArrayList<>();
    private final Deque<UndoEntry> undoStack = new ArrayDeque<>();

    public Board() {
        initializePieces();
    }

    // 摆放初始棋子：红方在下（行 6~9），黑方在上（行 0~3）
    private void initializePieces() {
        // ===== 红方 =====
        pieces[9][0] = new ChariotPiece(true);
        pieces[9][1] = new HorsePiece(true);
        pieces[9][2] = new ElephantPiece(true);
        pieces[9][3] = new AdvisorPiece(true);
        pieces[9][4] = new GeneralPiece(true);
        pieces[9][5] = new AdvisorPiece(true);
        pieces[9][6] = new ElephantPiece(true);
        pieces[9][7] = new HorsePiece(true);
        pieces[9][8] = new ChariotPiece(true);

        pieces[7][1] = new CannonPiece(true);
        pieces[7][7] = new CannonPiece(true);

        pieces[6][0] = new SoldierPiece(true);
        pieces[6][2] = new SoldierPiece(true);
        pieces[6][4] = new SoldierPiece(true);
        pieces[6][6] = new SoldierPiece(true);
        pieces[6][8] = new SoldierPiece(true);

        // ===== 黑方 =====
        pieces[0][0] = new ChariotPiece(false);
        pieces[0][1] = new HorsePiece(false);
        pieces[0][2] = new ElephantPiece(false);
        pieces[0][3] = new AdvisorPiece(false);
        pieces[0][4] = new GeneralPiece(false);
        pieces[0][5] = new AdvisorPiece(false);
        pieces[0][6] = new ElephantPiece(false);
        pieces[0][7] = new HorsePiece(false);
        pieces[0][8] = new ChariotPiece(false);

        pieces[2][1] = new CannonPiece(false);
        pieces[2][7] = new CannonPiece(false);

        pieces[3][0] = new SoldierPiece(false);
        pieces[3][2] = new SoldierPiece(false);
        pieces[3][4] = new SoldierPiece(false);
        pieces[3][6] = new SoldierPiece(false);
        pieces[3][8] = new SoldierPiece(false);
    }

    // 重新开始：清空棋盘、重新摆棋，回到红方先行
    public void reset() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                pieces[row][col] = null;
            }
        }
        initializePieces();
        redTurn = true;
        history.clear();
        undoStack.clear();
        gameState = GameState.PLAYING;
        endReason = null;
    }

    // ===== 对局状态查询 =====

    public GameState getGameState() {
        return gameState;
    }

    public String getEndReason() {
        return endReason;
    }

    // 重置对局状态为进行中（读档恢复时使用）
    public void resetGameState() {
        gameState = GameState.PLAYING;
        endReason = null;
    }

    // ===== 棋盘查询 =====

    public boolean isRedTurn() {
        return redTurn;
    }

    public boolean isInside(int row, int col) {
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;
    }

    public Piece getPieceAt(int row, int col) {
        if (!isInside(row, col)) {
            return null;
        }
        return pieces[row][col];
    }

    // 查找指定一方将/帅的位置，返回 [row, col]，找不到返回 null
    public int[] findGeneral(boolean isRed) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                Piece piece = pieces[row][col];
                if (piece instanceof GeneralPiece && piece.isRed() == isRed) {
                    return new int[]{row, col};
                }
            }
        }
        return null;
    }

    // 当前行动方是否正被将军
    public boolean isCheck() {
        return CheckDetector.isInCheck(this, redTurn);
    }

    // ===== 走子 =====

    public MoveResult tryMove(int fromRow, int fromCol, int toRow, int toCol) {
        // 走子前预检：越界/同点/无子/回合/己方占用/局部走法
        Piece piece = MoveValidator.resolveMove(this, fromRow, fromCol, toRow, toCol);
        if (piece == null) {
            return MoveResult.ILLEGAL;
        }

        Piece target = getPieceAt(toRow, toCol);

        // 吃掉对方将/帅：对局结束，走子方获胜（不再切换回合）
        if (target instanceof GeneralPiece) {
            pieces[fromRow][fromCol] = null;
            pieces[toRow][toCol] = piece;
            undoStack.push(new UndoEntry(fromRow, fromCol, toRow, toCol, piece, target));
            history.add(new MoveRecord(fromRow, fromCol, toRow, toCol,
                    piece.isRed(), piece.getName(), target.getName()));
            gameState = piece.isRed() ? GameState.RED_WIN : GameState.BLACK_WIN;
            endReason = "吃掉对方将帅";
            return MoveResult.SUCCESS;
        }

        // 试走一步，检查走后己方将/帅是否安全（不能送将）
        Piece captured = getPieceAt(toRow, toCol);
        pieces[fromRow][fromCol] = null;
        pieces[toRow][toCol] = piece;

        if (CheckDetector.isInCheck(this, piece.isRed())) {
            pieces[fromRow][fromCol] = piece;
            pieces[toRow][toCol] = captured;
            return MoveResult.SELF_CHECK;
        }

        // 记录历史与悔棋信息
        undoStack.push(new UndoEntry(fromRow, fromCol, toRow, toCol, piece, captured));
        history.add(new MoveRecord(fromRow, fromCol, toRow, toCol,
                piece.isRed(), piece.getName(),
                captured == null ? null : captured.getName()));

        // 仅成功移动后切换回合
        redTurn = !redTurn;

        // 绝杀/困毙判断：新行动方无任何合法走法即告负
        if (!CheckmateDetector.hasAnyLegalMove(this)) {
            gameState = redTurn ? GameState.BLACK_WIN : GameState.RED_WIN;
            endReason = CheckDetector.isInCheck(this, redTurn) ? "绝杀" : "困毙";
        }

        return MoveResult.SUCCESS;
    }

    // ===== 悔棋 =====

    public boolean undoMove() {
        if (undoStack.isEmpty()) {
            return false;
        }
        UndoEntry entry = undoStack.pop();
        pieces[entry.toRow][entry.toCol] = entry.captured;
        pieces[entry.fromRow][entry.fromCol] = entry.moved;
        history.remove(history.size() - 1);
        redTurn = entry.moved.isRed();
        gameState = GameState.PLAYING;
        endReason = null;
        return true;
    }

    // ===== 历史与读档恢复 =====

    public List<MoveRecord> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public void clearHistory() {
        history.clear();
    }

    // 读档恢复走棋历史，并重建悔棋信息
    public void restoreHistory(List<MoveRecord> records) {
        history.clear();
        undoStack.clear();
        for (MoveRecord record : records) {
            history.add(record);
            undoStack.push(new UndoEntry(record.fromRow, record.fromCol, record.toRow, record.toCol,
                    PieceFactory.createByName(record.red, record.pieceName),
                    record.capturedName == null
                            ? null
                            : PieceFactory.createByName(!record.red, record.capturedName)));
        }
    }

    public void clearPieces() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                pieces[row][col] = null;
            }
        }
    }

    // 在指定交叉点放置棋子（读档恢复时使用）
    public void setPieceAt(int row, int col, Piece piece) {
        if (!isInside(row, col)) {
            throw new IllegalArgumentException("棋子位置越界: " + row + "," + col);
        }
        pieces[row][col] = piece;
    }

    // 设置当前回合（读档恢复时使用）
    public void setTurn(boolean redTurn) {
        this.redTurn = redTurn;
    }
}
