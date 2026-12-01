package edu.sustech.xiangqi.model;

import edu.sustech.xiangqi.model.Pieces.AdvisorPiece;
import edu.sustech.xiangqi.model.Pieces.CannonPiece;
import edu.sustech.xiangqi.model.Pieces.ChariotPiece;
import edu.sustech.xiangqi.model.Pieces.ElephantPiece;
import edu.sustech.xiangqi.model.Pieces.GeneralPiece;
import edu.sustech.xiangqi.model.Pieces.HorsePiece;
import edu.sustech.xiangqi.model.Pieces.SoldierPiece;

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

    public GameState getGameState() {
        return gameState;
    }
    // 定义棋盘大小
    public static final int ROWS = 10;
    public static final int COLS = 9;
    private boolean turn = true;//判断回合

    // 存储棋子位置
    private final Piece[][] pieces = new Piece[ROWS][COLS];
    
    //构造方法
    public Board() {
        initializePieces();
    }

    public void reset() {
        // 清空棋盘
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                pieces[i][j] = null;
            }
        }

        // 调用原来的棋盘初始化方法
        initializePieces();

        // 恢复红方先手
        turn = true;

        // 恢复游戏状态
        gameState = GameState.PLAYING;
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
    public boolean tryMove(int fromRow, int fromCol, int toRow, int toCol) {
        
        if (gameState != GameState.PLAYING) {
            return false;
        }
        
        if (!isInside(fromRow, fromCol) || !isInside(toRow, toCol)) {
            return false;
        }

        if (fromRow == toRow && fromCol == toCol) {
            return false;
        }

        Piece piece = getPieceAt(fromRow, fromCol);
        if (piece == null) {
            return false;
        }

        // TODO: 加入回合检查，只允许当前一方移动自己的棋子(完成)
        if (piece.isRed() != turn){
            return false;
        }

        // TODO: 区分己方占用与敌方棋子，并实现吃子(完成)
        Piece target = getPieceAt(toRow, toCol);
        if (target != null && target.isRed() == piece.isRed()) {
            return false;
        }

        if (!piece.canMove(this, fromRow, fromCol, toRow, toCol)) {
            return false;
        }

        pieces[fromRow][fromCol] = null;
        pieces[toRow][toCol] = piece;

        // TODO: 检查走完后己方将帅是否安全
        if (target instanceof GeneralPiece) {
            if (piece.isRed()) {
                gameState = GameState.RED_WIN;
            } else {
                gameState = GameState.BLACK_WIN;
            }

            return true;
        }

        // TODO: 仅在成功移动后切换回合（完成），并判断将军、胜负等状态（目前还不能悔棋）
        
        turn = !turn;

        return true;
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