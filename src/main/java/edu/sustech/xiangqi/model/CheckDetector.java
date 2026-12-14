package edu.sustech.xiangqi.model;

// 将军判定：任一敌方棋子能走到将/帅位置，或将帅照面
public final class CheckDetector {
    private CheckDetector() {}

    public static boolean isInCheck(Board board, boolean isRed) {
        int[] general = board.findGeneral(isRed);
        if (general == null) {
            return false;
        }
        int generalRow = general[0];
        int generalCol = general[1];

        for (int row = 0; row < Board.ROWS; row++) {
            for (int col = 0; col < Board.COLS; col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece == null || piece.isRed() == isRed) {
                    continue;
                }
                if (piece.canMove(board, row, col, generalRow, generalCol)) {
                    return true;
                }
            }
        }

        // 将帅照面
        int[] enemyGeneral = board.findGeneral(!isRed);
        if (enemyGeneral != null && enemyGeneral[1] == generalCol) {
            int top = Math.min(enemyGeneral[0], generalRow);
            int bottom = Math.max(enemyGeneral[0], generalRow);
            boolean blocked = false;
            for (int row = top + 1; row < bottom; row++) {
                if (board.getPieceAt(row, generalCol) != null) {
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
}