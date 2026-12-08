package edu.sustech.xiangqi.model;

import edu.sustech.xiangqi.model.Pieces.*;

// 按颜色与名称创建棋子（悔棋恢复与存档读取共用）
public final class PieceFactory {
    private PieceFactory() {}

    public static Piece createByName(boolean red, String name) {
        switch (name) {
            case "帅":
            case "将":
                return new GeneralPiece(red);
            case "仕":
            case "士":
                return new AdvisorPiece(red);
            case "相":
            case "象":
                return new ElephantPiece(red);
            case "马":
                return new HorsePiece(red);
            case "车":
                return new ChariotPiece(red);
            case "炮":
                return new CannonPiece(red);
            case "兵":
            case "卒":
                return new SoldierPiece(red);
            default:
                return null;
        }
    }
}