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

// 保存棋盘数据，并统一检查和执行移动

public class Board {
    //对局状态
    public enum GameState {
        PLAYING,
        RED_WIN,
        BLACK_WIN,
        DRAW
    }
    private GameState gameState = GameState.PLAYING;

    //对局结束原因（"绝杀"/"困毙"/"吃掉对方将帅"），进行中为 null
    private String endReason = null;

    public GameState getGameState() {
        return gameState;
    }

    public String getEndReason() {
        return endReason;
    }

    //重置对局状态为进行中（读档恢复时使用）
    public void resetGameState() {
        gameState = GameState.PLAYING;
        endReason = null;
    }

    // 定义棋盘大小
    public static final int ROWS = 10;
    public static final int COLS = 9;
    private boolean turn = true;//判断回合

    // 存储棋子位置
    private final Piece[][] pieces = new Piece[ROWS][COLS];

    // 走棋历史（随存档一并保存/恢复）
    private final List<MoveRecord> history = new ArrayList<>();

    // 悔棋栈：与走棋历史一一对应，保存恢复局面所需的棋子对象
    private final Deque<UndoEntry> undoStack = new ArrayDeque<>();
    
    //构造方法
    public Board() {
        initializePieces();
    }
    
    //摆放棋子的位置
    private void initializePieces() {
    // ===== 红方 =====

    // 底线：车马相仕帅仕相马车
    pieces[9][0] = new ChariotPiece(true);
    pieces[9][1] = new HorsePiece(true);
    pieces[9][2] = new ElephantPiece(true);
    pieces[9][3] = new AdvisorPiece(true);
    pieces[9][4] = new GeneralPiece(true);
    pieces[9][5] = new AdvisorPiece(true);
    pieces[9][6] = new ElephantPiece(true);
    pieces[9][7] = new HorsePiece(true);
    pieces[9][8] = new ChariotPiece(true);

    // 炮
    pieces[7][1] = new CannonPiece(true);
    pieces[7][7] = new CannonPiece(true);

    // 兵
    pieces[6][0] = new SoldierPiece(true);
    pieces[6][2] = new SoldierPiece(true);
    pieces[6][4] = new SoldierPiece(true);
    pieces[6][6] = new SoldierPiece(true);
    pieces[6][8] = new SoldierPiece(true);

    // ===== 黑方 =====

    // 底线：车马象士将士象马车
    pieces[0][0] = new ChariotPiece(false);
    pieces[0][1] = new HorsePiece(false);
    pieces[0][2] = new ElephantPiece(false);
    pieces[0][3] = new AdvisorPiece(false);
    pieces[0][4] = new GeneralPiece(false);
    pieces[0][5] = new AdvisorPiece(false);
    pieces[0][6] = new ElephantPiece(false);
    pieces[0][7] = new HorsePiece(false);
    pieces[0][8] = new ChariotPiece(false);

    // 砲
    pieces[2][1] = new CannonPiece(false);
    pieces[2][7] = new CannonPiece(false);

    // 卒
    pieces[3][0] = new SoldierPiece(false);
    pieces[3][2] = new SoldierPiece(false);
    pieces[3][4] = new SoldierPiece(false);
    pieces[3][6] = new SoldierPiece(false);
    pieces[3][8] = new SoldierPiece(false);
}

    //重新开始游戏：清空棋盘、重新摆放棋子，并回到红方先行
    public void reset() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                pieces[row][col] = null;
            }
        }
        initializePieces();
        turn = true;
        history.clear();
        undoStack.clear();
        gameState = GameState.PLAYING;
        endReason = null;
    }

    //当前是否轮到红方行动
    public boolean isRedTurn() {
        return turn;
    }

    //判断棋子是否出界
    public boolean isInside(int row, int col) {
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;
    }

    //获取传入坐标对应的棋子实例
    public Piece getPieceAt(int row, int col) {
        if (!isInside(row, col)) {
            return null;
        }
        return pieces[row][col];
    }

    //
    public MoveResult tryMove(int fromRow, int fromCol, int toRow, int toCol) {
        // 对局结束后不再接受走子
        if (gameState != GameState.PLAYING) {
            return MoveResult.ILLEGAL;
        }

        if (!isInside(fromRow, fromCol) || !isInside(toRow, toCol)) {
            return MoveResult.ILLEGAL;
        }
        if (fromRow == toRow && fromCol == toCol) {
            return MoveResult.ILLEGAL;
        }

        Piece piece = getPieceAt(fromRow, fromCol);
        if (piece == null) {
            return MoveResult.ILLEGAL;
        }

        // 回合检查，只允许当前一方移动自己的棋子
        if (piece.isRed() != turn){
            return MoveResult.ILLEGAL;
        }

        // 区分己方占用与敌方棋子，并实现吃子
        Piece target = getPieceAt(toRow, toCol);
        if (target != null && target.isRed() == piece.isRed()) {
            return MoveResult.ILLEGAL;
        }

        if (!piece.canMove(this, fromRow, fromCol, toRow, toCol)) {
            return MoveResult.ILLEGAL;
        }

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

        // 先试走一步，检查走完后己方将/帅是否安全（不能送将）
        Piece captured = pieces[toRow][toCol];
        pieces[fromRow][fromCol] = null;
        pieces[toRow][toCol] = piece;

        if (isInCheck(piece.isRed())) {
            // 走完后仍被将军或造成将帅照面：撤销试走，提示正在将军
            pieces[fromRow][fromCol] = piece;
            pieces[toRow][toCol] = captured;
            return MoveResult.SELF_CHECK;
        }

        // 记录走棋历史与悔棋信息
        undoStack.push(new UndoEntry(fromRow, fromCol, toRow, toCol, piece, captured));
        history.add(new MoveRecord(fromRow, fromCol, toRow, toCol,
                piece.isRed(), piece.getName(),
                captured == null ? null : captured.getName()));

        // 仅在成功移动后切换回合
        turn = !turn;

        // 绝杀/困毙判断：新行动方无任何合法走法即告负
        if (!hasAnyLegalMove()) {
            gameState = turn ? GameState.BLACK_WIN : GameState.RED_WIN;
            endReason = isInCheck(turn) ? "绝杀" : "困毙";
        }

        return MoveResult.SUCCESS;
    }

    //当前行动方是否还存在至少一个合法走法（用于绝杀/困毙判断）
    public boolean hasAnyLegalMove() {
        for (int fromRow = 0; fromRow < ROWS; fromRow++) {
            for (int fromCol = 0; fromCol < COLS; fromCol++) {
                Piece piece = pieces[fromRow][fromCol];
                if (piece == null || piece.isRed() != turn) {
                    continue;
                }
                for (int toRow = 0; toRow < ROWS; toRow++) {
                    for (int toCol = 0; toCol < COLS; toCol++) {
                        if (isMoveSafe(fromRow, fromCol, toRow, toCol, piece)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    //走法测试（无副作用）：验证规则与走后己方将帅安全
    private boolean isMoveSafe(int fromRow, int fromCol, int toRow, int toCol, Piece piece) {
        if (fromRow == toRow && fromCol == toCol) {
            return false;
        }
        Piece target = pieces[toRow][toCol];
        if (target != null && target.isRed() == piece.isRed()) {
            return false;
        }
        if (!piece.canMove(this, fromRow, fromCol, toRow, toCol)) {
            return false;
        }
        Piece captured = pieces[toRow][toCol];
        pieces[fromRow][fromCol] = null;
        pieces[toRow][toCol] = piece;
        boolean safe = !isInCheck(piece.isRed());
        pieces[fromRow][fromCol] = piece;
        pieces[toRow][toCol] = captured;
        return safe;
    }

    //悔棋：撤销最后一手，恢复被吃棋子并回到走子方回合
    public boolean undoMove() {
        if (undoStack.isEmpty()) {
            return false;
        }
        UndoEntry entry = undoStack.pop();
        pieces[entry.toRow][entry.toCol] = entry.captured;
        pieces[entry.fromRow][entry.fromCol] = entry.moved;
        history.remove(history.size() - 1);
        turn = entry.moved.isRed();
        gameState = GameState.PLAYING;
        endReason = null;
        return true;
    }

    //走子结果：成功 / 不符合走法规则 / 走后己方将帅被将军
    public enum MoveResult {
        SUCCESS, ILLEGAL, SELF_CHECK
    }

    //当前轮到行动的一方是否正被将军
    public boolean isCheck() {
        return isInCheck(turn);
    }

    //查找指定一方将/帅的位置，返回 [row, col]，找不到返回 null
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

    //判断指定一方的将/帅当前是否被将军（含将帅照面）
    private boolean isInCheck(boolean isRed) {
        int[] general = findGeneral(isRed);
        if (general == null) {
            return false;
        }
        int generalRow = general[0];
        int generalCol = general[1];

        // 任意一枚敌方棋子能走到将/帅的位置即为将军
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                Piece piece = pieces[row][col];
                if (piece == null || piece.isRed() == isRed) {
                    continue;
                }
                if (piece.canMove(this, row, col, generalRow, generalCol)) {
                    return true;
                }
            }
        }

        // 将帅照面：双方将/帅同列且中间无子，视为被将军
        int[] enemyGeneral = findGeneral(!isRed);
        if (enemyGeneral != null && enemyGeneral[1] == generalCol) {
            int top = Math.min(enemyGeneral[0], generalRow);
            int bottom = Math.max(enemyGeneral[0], generalRow);
            boolean blocked = false;
            for (int row = top + 1; row < bottom; row++) {
                if (pieces[row][generalCol] != null) {
                    blocked = true;
                    break;
                }
            }
            if (!blocked) {
                return true;
            }
        }
        return false;
    }

    //获取走棋历史（只读视图）
    public List<MoveRecord> getHistory() {
        return Collections.unmodifiableList(history);
    }

    //清空走棋历史（重新开始/读档时使用）
    public void clearHistory() {
        history.clear();
    }

    //读档恢复走棋历史，并重建悔棋信息
    public void restoreHistory(List<MoveRecord> records) {
        history.clear();
        undoStack.clear();
        for (MoveRecord record : records) {
            history.add(record);
            undoStack.push(new UndoEntry(record.fromRow, record.fromCol, record.toRow, record.toCol,
                    createPieceByName(record.red, record.pieceName),
                    record.capturedName == null
                            ? null
                            : createPieceByName(!record.red, record.capturedName)));
        }
    }

    //清空棋盘所有棋子（读档恢复前调用）
    public void clearPieces() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                pieces[row][col] = null;
            }
        }
    }

    //在指定交叉点放置棋子（读档恢复时使用）
    public void setPieceAt(int row, int col, Piece piece) {
        if (!isInside(row, col)) {
            throw new IllegalArgumentException("棋子位置越界: " + row + "," + col);
        }
        pieces[row][col] = piece;
    }

    //设置当前回合（读档恢复时使用）
    public void setTurn(boolean redTurn) {
        this.turn = redTurn;
    }

    //按颜色与名称创建棋子（悔棋恢复与存档读取共用）
    public static Piece createPieceByName(boolean red, String name) {
        switch (name) {
            case "帅":
            case "将":
                return new GeneralPiece(red);
            case "仕":
            case "士":
                return new AdvisorPiece(red);
            case "相":
            case "象":
                return new ElephantPiece(red);
            case "马":
                return new HorsePiece(red);
            case "车":
                return new ChariotPiece(red);
            case "炮":
                return new CannonPiece(red);
            case "兵":
            case "卒":
                return new SoldierPiece(red);
            default:
                return null;
        }
    }

    //一条走棋记录
    public static final class MoveRecord {
        public final int fromRow;
        public final int fromCol;
        public final int toRow;
        public final int toCol;
        public final boolean red;          // 走子方
        public final String pieceName;     // 棋子名称
        public final String capturedName;  // 被吃棋子名称，null 表示未吃子

        public MoveRecord(int fromRow, int fromCol, int toRow, int toCol,
                          boolean red, String pieceName, String capturedName) {
            this.fromRow = fromRow;
            this.fromCol = fromCol;
            this.toRow = toRow;
            this.toCol = toCol;
            this.red = red;
            this.pieceName = pieceName;
            this.capturedName = capturedName;
        }

        //用于界面展示的描述文本
        public String describe() {
            StringBuilder text = new StringBuilder();
            text.append(red ? "红" : "黑").append(pieceName)
                    .append(" (").append(fromRow).append(",").append(fromCol).append(")")
                    .append("→(").append(toRow).append(",").append(toCol).append(")");
            if (capturedName != null) {
                text.append(" 吃 ").append(red ? "黑" : "红").append(capturedName);
            }
            return text.toString();
        }
    }

    //悔棋所需的单步信息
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
}
/*提供了坐标表可以在这里查看棋盘的布局和棋子的位置
 * ================= 中国象棋坐标表 =================
 *
 *                    col（列）
 *         0    1    2    3    4    5    6    7    8
 *       ------------------------------------------------
 * row 0 | 黑车 黑马  黑象  黑士 黑将  黑士  黑象  黑马  黑车 |
 * row 1 |  ·    ·    ·    ·    ·    ·    ·    ·    ·   |
 * row 2 |  ·   黑炮   ·    ·    ·    ·    ·   黑炮  ·   |
 * row 3 | 黑卒  ·    黑卒   ·   黑卒  ·   黑卒   ·   黑卒 |
 * row 4 |  ·    ·    ·    ·    ·    ·    ·    ·    ·   |
 *       |-------------- 楚 河 / 汉 界 ----------------|
 * row 5 |  ·    ·    ·    ·    ·    ·    ·    ·    ·   |
 * row 6 | 红兵  ·   红兵   ·   红兵   ·   红兵   ·   红兵 |
 * row 7 |  ·   红炮  ·    ·    ·     ·    ·    红炮  ·   |
 * row 8 |  ·    ·    ·    ·    ·    ·    ·     ·    ·   |
 * row 9 | 红车 红马  红相  红仕  红帅  红仕  红相  红马  红车 |
 *       ------------------------------------------------
 */