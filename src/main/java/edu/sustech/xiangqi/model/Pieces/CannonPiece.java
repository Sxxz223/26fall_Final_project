package edu.sustech.xiangqi.model.Pieces;

import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.model.Piece;

// 炮：不吃子时沿直线走，吃子时必须隔一个棋子（炮架）
public class CannonPiece extends Piece {
    public CannonPiece(boolean isRed) {
        super("炮", isRed);
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        // 必须沿同一条横线或竖线移动
        if (fromRow != toRow && fromCol != toCol) {
            return false;
        }

        // 统计路径上（不含起终点）的棋子数量
        int piecesBetween = 0;
        if (fromRow == toRow) {
            int step = (toCol - fromCol) > 0 ? 1 : -1;
            for (int col = fromCol + step; col != toCol; col += step) {
                if (board.getPieceAt(fromRow, col) != null) {
                    piecesBetween++;
                }
            }
        } else {
            int step = (toRow - fromRow) > 0 ? 1 : -1;
            for (int row = fromRow + step; row != toRow; row += step) {
                if (board.getPieceAt(row, fromCol) != null) {
                    piecesBetween++;
                }
            }
        }

        // 吃子时必须恰好一个炮架；不吃子时路径上不能有棋子
        boolean captures = board.getPieceAt(toRow, toCol) != null;
        if (captures) {
            return piecesBetween == 1;
        }
        return piecesBetween == 0;
    }
}
