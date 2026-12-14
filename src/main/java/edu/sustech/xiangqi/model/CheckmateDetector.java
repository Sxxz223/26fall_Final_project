package edu.sustech.xiangqi.model;

// 绝杀/困毙判定：当前行动方是否还有至少一个合法走法
public final class CheckmateDetector {
    private CheckmateDetector() {}

    public static boolean hasAnyLegalMove(Board board) {
        for (int fromRow = 0; fromRow < Board.ROWS; fromRow++) {
            for (int fromCol = 0; fromCol < Board.COLS; fromCol++) {
                Piece piece = board.getPieceAt(fromRow, fromCol);
                if (piece == null || piece.isRed() != board.isRedTurn()) {
                    continue;
                }
                for (int toRow = 0; toRow < Board.ROWS; toRow++) {
                    for (int toCol = 0; toCol < Board.COLS; toCol++) {
                        if (isMoveSafe(board, fromRow, fromCol, toRow, toCol, piece)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    // 试走：调canMove验证走法规则，调isInCheck判断走后己方将帅会不会被将军
    private static boolean isMoveSafe(Board board,
                                      int fromRow, int fromCol,
                                      int toRow, int toCol, Piece piece) {
        if (fromRow == toRow && fromCol == toCol) {
            return false;
        }
        Piece target = board.getPieceAt(toRow, toCol);
        if (target != null && target.isRed() == piece.isRed()) {
            return false;
        }
        if (!piece.canMove(board, fromRow, fromCol, toRow, toCol)) {
            return false;
        }

        Piece captured = board.getPieceAt(toRow, toCol);
        board.setPieceAt(fromRow, fromCol, null);
        board.setPieceAt(toRow, toCol, piece);
        boolean safe = !CheckDetector.isInCheck(board, piece.isRed());
        board.setPieceAt(fromRow, fromCol, piece);
        board.setPieceAt(toRow, toCol, captured);
        return safe;
    }
}