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
            // 红方朝上走，不能后退
            if (toRow - fromRow > 0) {
                return false;
            }
            // 未过河（行 6~9）只能直走，过河后可以横走
            if (fromRow > 4 && fromCol != toCol) {
                return false;
            }
        } else {
            // 黑方朝下走，不能后退
            if (toRow - fromRow < 0) {
                return false;
            }
            // 未过河（行 0~4）只能直走，过河后可以横走
            if (fromRow < 5 && fromCol != toCol) {
                return false;
            }
        }
        return true;
    }
}
