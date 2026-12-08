package edu.sustech.xiangqi.controller;

// 棋盘选中状态：记录当前选中的行列，-1 表示未选中
public final class SelectionState {
    public static final int NONE = -1;

    private int row = NONE;
    private int col = NONE;

    public boolean isSelected() {
        return row != NONE;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public void select(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public void clear() {
        row = NONE;
        col = NONE;
    }
}
