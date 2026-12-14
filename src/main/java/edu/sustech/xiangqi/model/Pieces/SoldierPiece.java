package edu.sustech.xiangqi.model.Pieces;

import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.model.Piece;

// 兵/卒：过河前只能向前走，过河后可向前或横走，不能后退
public class SoldierPiece extends Piece {
    public SoldierPiece(boolean isRed) {
        super(isRed ? "兵" : "卒", isRed);
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        // 每次只能走一格
        if (Math.abs(toRow - fromRow) + Math.abs(toCol - fromCol) != 1) {
            return false;
        }

        if (isRed()) {
            if (toRow - fromRow > 0) {
                return false;
            }
            if (fromRow > 4 && fromCol != toCol) {
                return false;
            }
        } else {
            if (toRow - fromRow < 0) {
                return false;
            }

            if (fromRow < 5 && fromCol != toCol) {
                return false;
            }
        }
        return true;
    }
}
