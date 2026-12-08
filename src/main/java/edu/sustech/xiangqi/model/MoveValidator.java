package edu.sustech.xiangqi.model;

// 走子前的合法性预检：只检查"能不能走"，不负责执行、送将和判负
public final class MoveValidator {
    private MoveValidator() {}

    /**
     * 预检通过返回要移动的棋子；任一规则不满足返回 null。
     */
    public static Piece resolveMove(Board board,
                                    int fromRow, int fromCol,
                                    int toRow, int toCol) {
        if (board.getGameState() != Board.GameState.PLAYING) {
            return null;
        }
        if (!board.isInside(fromRow, fromCol) || !board.isInside(toRow, toCol)) {
            return null;
        }
        if (fromRow == toRow && fromCol == toCol) {
            return null;
        }

        Piece piece = board.getPieceAt(fromRow, fromCol);
        if (piece == null) {
            return null;
        }
        // 回合检查：只允许当前一方移动自己的棋子
        if (piece.isRed() != board.isRedTurn()) {
            return null;
        }
        // 目标点是己方棋子则不能走
        Piece target = board.getPieceAt(toRow, toCol);
        if (target != null && target.isRed() == piece.isRed()) {
            return null;
        }
        // 局部走法规则
        if (!piece.canMove(board, fromRow, fromCol, toRow, toCol)) {
            return null;
        }
        return piece;
    }
}
