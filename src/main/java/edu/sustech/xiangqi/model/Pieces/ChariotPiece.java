package edu.sustech.xiangqi.model.Pieces;

import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.model.Piece;

// 车：沿横线或竖线直走，路径上不能有棋子
public class ChariotPiece extends Piece {
    public ChariotPiece(boolean isRed) {
        super("车", isRed);
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        // 必须沿同一条横线或竖线移动
        if (fromRow != toRow && fromCol != toCol) {
            return false;
        }

        if (fromRow == toRow) {
            // 沿行移动：逐格检查中间是否有棋子阻挡
            int step = (toCol - fromCol) > 0 ? 1 : -1;
            for (int col = fromCol + step; col != toCol; col += step) {
                if (board.getPieceAt(fromRow, col) != null) {
                    return false;
                }
            }
        } else {
            // 沿列移动：逐格检查中间是否有棋子阻挡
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
