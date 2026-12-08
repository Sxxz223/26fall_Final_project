package edu.sustech.xiangqi.model.Pieces;

import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.model.Piece;

// 马：走"日"字，马腿被堵时不能走
public class HorsePiece extends Piece {
    public HorsePiece(boolean isRed) {
        super("马", isRed);
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        int dr = Math.abs(toRow - fromRow);
        int dc = Math.abs(toCol - fromCol);
        // 走"日"字：行 2 列 1，或行 1 列 2
        if (!((dr == 2 && dc == 1) || (dr == 1 && dc == 2))) {
            return false;
        }

        // 马腿位置：行方向跳两格时取行中点，否则取列中点
        int stepRow = fromRow;
        int stepCol = fromCol;
        if (dr == 2) {
            stepRow = (toRow + fromRow) / 2;
        } else {
            stepCol = (toCol + fromCol) / 2;
        }

        // 马腿被堵则不能走
        if (board.getPieceAt(stepRow, stepCol) != null) {
            return false;
        }
        return true;
    }
}
