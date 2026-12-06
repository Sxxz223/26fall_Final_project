package edu.sustech.xiangqi.view;

import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.model.Piece;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import javax.swing.Timer;

// 绘制棋盘、棋子和选中效果
public final class BoardPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int CELL_SIZE = 75;
    private static final int MARGIN = 45;
    private static final int PIECE_RADIUS = 30;
    private static final int HIT_RADIUS = 32;

    private final Board board;
    private int highlightedRow = -1;
    private int highlightedCol = -1;

    // 被将军特效：将/帅位置红圈闪烁
    private final Timer checkTimer;
    private boolean checkFlashVisible = true;
    private int checkRow = -1;
    private int checkCol = -1;

    public BoardPanel(Board board) {
        this.board = board;
        setBackground(new Color(239, 218, 179));
        setPreferredSize(new Dimension(
                MARGIN * 2 + CELL_SIZE * (Board.COLS - 1),
                MARGIN * 2 + CELL_SIZE * (Board.ROWS - 1)));
        checkTimer = new Timer(350, e -> {
            checkFlashVisible = !checkFlashVisible;
            repaint();
        });
    }

    // 返回交叉点坐标
    public Point getIntersectionAt(int x, int y) {
        int col = (int) Math.round((x - MARGIN) / (double) CELL_SIZE);
        int row = (int) Math.round((y - MARGIN) / (double) CELL_SIZE);
        if (!board.isInside(row, col)) {
            return null;
        }

        int dx = x - screenX(col);
        int dy = y - screenY(row);
        if (dx * dx + dy * dy > HIT_RADIUS * HIT_RADIUS) {
            return null;
        }
        return new Point(col, row);
    }

    public void showSelection(int row, int col) {
        highlightedRow = row;
        highlightedCol = col;

        repaint();
    }

    //被将军的将/帅位置，开始红圈闪烁特效
    public void showCheck(int row, int col) {
        checkRow = row;
        checkCol = col;
        checkFlashVisible = true;
        checkTimer.start();
        repaint();
    }

    //解除将军状态，停止闪烁
    public void clearCheck() {
        checkTimer.stop();
        checkRow = -1;
        checkCol = -1;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawBoard(g);
        drawPieces(g);
        g.dispose();
    }

    private void drawBoard(Graphics2D g) {
        g.setColor(new Color(117, 83, 51));
        g.setStroke(new BasicStroke(1.5f));

        for (int row = 0; row < Board.ROWS; row++) {
            drawGridLine(g, row, 0, row, Board.COLS - 1);
        }
        for (int col = 0; col < Board.COLS; col++) {
            if (col == 0 || col == Board.COLS - 1) {
                drawGridLine(g, 0, col, Board.ROWS - 1, col);
            } else {
                drawGridLine(g, 0, col, 4, col);
                drawGridLine(g, 5, col, Board.ROWS - 1, col);
            }
        }

        // 上下九宫各有两条对角线。
        drawGridLine(g, 0, 3, 2, 5);
        drawGridLine(g, 0, 5, 2, 3);
        drawGridLine(g, 7, 3, 9, 5);
        drawGridLine(g, 7, 5, 9, 3);

        g.setFont(new Font(Font.SERIF, Font.BOLD, 38));
        int riverY = (screenY(4) + screenY(5)) / 2;
        drawCenteredText(g, "楚 河", screenX(2), riverY);
        drawCenteredText(g, "汉 界", screenX(6), riverY);
    }

    private void drawPieces(Graphics2D g) {
        for (int row = 0; row < Board.ROWS; row++) {
            for (int col = 0; col < Board.COLS; col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece == null) {
                    continue;
                }

                int x = screenX(col);
                int y = screenY(row);
                if (row == highlightedRow && col == highlightedCol) {
                    g.setColor(new Color(31, 120, 119));
                    g.setStroke(new BasicStroke(3));
                    int radius = PIECE_RADIUS + 5;
                    g.drawOval(x - radius, y - radius, radius * 2, radius * 2);
                }

                drawModernPiece(g, x, y, piece.isRed());
                g.setColor(piece.isRed() ? new Color(0xFFE9D2) : new Color(0xE4EAEF));
                g.setFont(new Font(Font.SERIF, Font.BOLD, 28));
                drawCenteredText(g, piece.getName(), x, y);

                // 被将军特效：红圈闪烁
                if (row == checkRow && col == checkCol && checkFlashVisible) {
                    g.setColor(new Color(230, 30, 30));
                    g.setStroke(new BasicStroke(4));
                    int radius = PIECE_RADIUS + 8;
                    g.drawOval(x - radius, y - radius, radius * 2, radius * 2);
                }
            }
        }
    }

    //现代奢品风棋子：柔和落影 + 哑光对角渐变 + 顶部柔光 + 金属细环
    //红方胭脂红配香槟金环，黑方曜石黑配钛银环
    private void drawModernPiece(Graphics2D g, int x, int y, boolean red) {
        int r = PIECE_RADIUS;

        //柔和落影：大而淡，贴合棋盘
        g.setColor(new Color(50, 35, 20, 55));
        g.fillOval(x - r + 2, y - r + 5, r * 2 - 4, r * 2 - 4);

        //主体：对角线性渐变哑光面
        GradientPaint body = new GradientPaint(
                x - r, y - r,
                red ? new Color(0xD4535E) : new Color(0x3A3F46),
                x + r * 0.6f, y + r,
                red ? new Color(0x8E2620) : new Color(0x14171B));
        g.setPaint(body);
        g.fillOval(x - r, y - r, r * 2, r * 2);

        //顶部柔光：上缘向下淡出，营造哑光材质的轻盈感
        g.setPaint(new GradientPaint(0, y - r, new Color(255, 255, 255, 55),
                0, y, new Color(255, 255, 255, 0)));
        g.fillOval(x - r + 2, y - r + 2, r * 2 - 4, r * 2 - 4);
        g.setPaint(null);

        //金属细环：红方香槟金 / 黑方钛银
        g.setColor(red ? new Color(0xE6C88A) : new Color(0xAEB9C4));
        g.setStroke(new BasicStroke(2.2f));
        g.drawOval(x - r + 3, y - r + 3, r * 2 - 6, r * 2 - 6);

        //外轮廓深色收边
        g.setColor(red ? new Color(0x6E1B16) : new Color(0x0A0C0E));
        g.setStroke(new BasicStroke(1.6f));
        g.drawOval(x - r, y - r, r * 2, r * 2);
    }

    private void drawGridLine(Graphics2D g, int fromRow, int fromCol, int toRow, int toCol) {
        g.drawLine(screenX(fromCol), screenY(fromRow), screenX(toCol), screenY(toRow));
    }

    private void drawCenteredText(Graphics2D g, String text, int x, int y) {
        FontMetrics metrics = g.getFontMetrics();
        int baseline = y + (metrics.getAscent() - metrics.getDescent()) / 2;
        g.drawString(text, x - metrics.stringWidth(text) / 2, baseline);
    }

    private int screenX(int col) {
        return MARGIN + col * CELL_SIZE;
    }

    private int screenY(int row) {
        return MARGIN + row * CELL_SIZE;
    }
}
