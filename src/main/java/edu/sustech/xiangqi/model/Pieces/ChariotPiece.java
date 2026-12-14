package edu.sustech.xiangqi.model.Pieces;

import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.model.Piece;

public class ChariotPiece extends Piece {
    public ChariotPiece(boolean isRed) {
        super("车", isRed);
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {

        if (fromRow != toRow && fromCol != toCol) {
            return false;
        }

        if (fromRow == toRow) {
            // 沿行移动
            int step = (toCol - fromCol) > 0 ? 1 : -1;
            for (int col = fromCol + step; col != toCol; col += step) {
                if (board.getPieceAt(fromRow, col) != null) {
                    return false;
                }
            }
        } else {
            // 沿列移动
            int step = (toRow - fromRow) > 0 ? 1 : -1;
            for (int row = fromRow + step; row != toRow; row += step) {
                if (board.getPieceAt(row, fromCol) != null) {
                    return false;
                }
            }
        }
        return true;
    }
}
