package edu.sustech.xiangqi.model.Pieces;

import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.model.Piece;

// 将/帅：只能在己方九宫内沿横线或竖线走一格
public class GeneralPiece extends Piece {
    public GeneralPiece(boolean isRed) {
        super(isRed ? "帅" : "将", isRed);
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        // 行或列恰好变化一格，不能斜走、原地停留或跨越多格
        if (Math.abs(toRow - fromRow) + Math.abs(toCol - fromCol) != 1) {
            return false;
        }
        // 列必须在九宫范围（3~5）
        if (toCol < 3 || toCol > 5) {
            return false;
        }
        // 行必须在己方九宫：红方 7~9，黑方 0~2
        if (isRed()) {
            return toRow >= 7 && toRow <= 9;
        } else {
            return toRow >= 0 && toRow <= 2;
        }
    }
}
