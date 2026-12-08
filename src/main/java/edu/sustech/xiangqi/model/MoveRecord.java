package edu.sustech.xiangqi.model;

public class MoveRecord {
    // 一条走棋记录：坐标、走子方、棋子名、被吃棋子名

    public final int fromRow;
    public final int fromCol;
    public final int toRow;
    public final int toCol;
    public final boolean red;          // 走子方
    public final String pieceName;     // 棋子名称
    public final String capturedName;  // 被吃棋子名称，null 表示未吃子

    public MoveRecord(int fromRow, int fromCol, int toRow, int toCol,
                        boolean red, String pieceName, String capturedName) {
        this.fromRow = fromRow;
        this.fromCol = fromCol;
        this.toRow = toRow;
        this.toCol = toCol;
        this.red = red;
        this.pieceName = pieceName;
        this.capturedName = capturedName;
    }

    //用于界面展示的描述文本
    public String describe() {
        StringBuilder text = new StringBuilder();
        text.append(red ? "红" : "黑").append(pieceName)
                .append(" (").append(fromRow).append(",").append(fromCol).append(")")
                .append("→(").append(toRow).append(",").append(toCol).append(")");
        if (capturedName != null) {
            text.append(" 吃 ").append(red ? "黑" : "红").append(capturedName);
        }
        return text.toString();
    }
}
