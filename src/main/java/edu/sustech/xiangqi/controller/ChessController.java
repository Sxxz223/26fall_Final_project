package edu.sustech.xiangqi.controller;

import edu.sustech.xiangqi.model.*;
import edu.sustech.xiangqi.timer.GameTimer;
import edu.sustech.xiangqi.view.BoardPanel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

// 处理点击和选中状态，并驱动对局计时
public class ChessController extends MouseAdapter {
    private final Board board;
    private final BoardPanel boardPanel;
    private final JLabel statusLabel;
    private final JLabel timerLabel;
    private final JButton pauseButton;
    private final JButton restartButton;
    private final JButton giveupButton;
    private final JButton drawButton;
    private final JLabel lastMoveLabel;
    private final GameTimer gameTimer = new GameTimer();

    // 对局因超时结束后锁定棋盘；暂停期间同样不响应走子与悔棋；
    // 点击"开始对局"前对局尚未开始，棋盘与计时均保持静止
    private boolean gameEnded = false;
    private boolean paused = false;
    private boolean started = false;

    // 当前选中的棋子位置（-1 表示未选中）
    private final SelectionState selection = new SelectionState();

    public ChessController(Board board, BoardPanel boardPanel,
                           JLabel statusLabel, JLabel timerLabel, JLabel lastMoveLabel,
                           JButton pauseButton, JButton restartButton, JButton giveupButton, JButton drawButton) {
        this.board = board;
        this.boardPanel = boardPanel;
        this.statusLabel = statusLabel;
        this.timerLabel = timerLabel;
        this.lastMoveLabel = lastMoveLabel;
        this.pauseButton = pauseButton;
        this.restartButton = restartButton;
        this.giveupButton = giveupButton;
        this.drawButton = drawButton;
        restartButton.setText("开始对局"); // 进入界面先等待玩家点击开始
        gameTimer.setListener(new GameTimer.Listener() {
            @Override
            public void onTick() {
                refreshTimerLabel();
            }

            @Override
            public void onTimeout(boolean redTimedOut) {
                handleTimeout(redTimedOut);
            }
        });
        updateStatus();
        updateLastMoveLabel();
        refreshTimerLabel();
        statusLabel.setText("点击「开始对局」开始对局");
    }

    @Override
    public void mouseClicked(MouseEvent event) {
        if (!SwingUtilities.isLeftMouseButton(event)) {
            return;
        }

        Point position = boardPanel.getIntersectionAt(event.getX(), event.getY());
        if (position != null) {
            handleClick(position.y, position.x);
        }
    }

    public void updateLastMoveLabel() {
        lastMoveLabel.setText(StatusText.lastMove(board));
    }

    private void handleClick(int row, int col) {
        // 未开局、对局结束或暂停期间不响应点击
        if (!started || gameEnded || paused
                || board.getGameState() != Board.GameState.PLAYING) {
            return;
        }
        if (selection.isSelected() && row == selection.getRow() && col == selection.getCol()) {
            clearSelection();
            return;
        }

        Piece clickedPiece = board.getPieceAt(row, col);
        if (!selection.isSelected()) {
            if (clickedPiece != null) {
                select(row, col);
            }
            return;
        }

        // 点击另一枚己方棋子时切换选择
        Piece selectedPiece = board.getPieceAt(selection.getRow(), selection.getCol());
        if (clickedPiece != null && selectedPiece != null
                && clickedPiece.isRed() == selectedPiece.isRed()) {
            select(row, col);
            return;
        }

        // 移动失败时保留选择，用户可以继续选择其他落点
        MoveResult result = board.tryMove(selection.getRow(), selection.getCol(), row, col);
        if (result == MoveResult.SUCCESS) {
            clearSelection();
            updateStatus();
            updateLastMoveLabel();
            updateCheckEffect();
            gameTimer.onMoveCompleted();

            // 吃掉对方将/帅或绝杀获胜：停止计时、锁定棋盘并弹出结果
            if (board.getGameState() != Board.GameState.PLAYING) {
                String winner = board.getGameState() == Board.GameState.RED_WIN ? "红方" : "黑方";
                String message = winner + "获胜（" + board.getEndReason() + "）";
                endGame(message, message, true);
            }
        } else if (result == MoveResult.SELF_CHECK) {
            // 被将军时行走未能解除威胁，提示正在将军
            JOptionPane.showMessageDialog(boardPanel,
                    "你正在被将军，必须先解除将军！", "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    //开始/重新开始对局：首次点击开始计时，之后重置棋盘与计时回到红方先行
    public void startOrRestartGame() {
        if (!started) {
            started = true;
            restartButton.setText("重新开始");
            gameTimer.start();
            updateStatus();
            updateLastMoveLabel();
            return;
        }
        restartGame();
    }

    //重新开始游戏：复位棋盘、选中、将军特效和计时，回到红方先行
    public void restartGame() {
        board.reset();
        clearSelection();
        boardPanel.clearCheck();
        gameEnded = false;
        paused = false;
        pauseButton.setText("暂停");
        gameTimer.restart();
        updateStatus();
    }

    //暂停/继续对局：暂停时冻结计时并锁定棋盘
    public void togglePause() {
        if (!started || gameEnded || board.getGameState() != Board.GameState.PLAYING) {
            return;
        }
        paused = !paused;
        if (paused) {
            clearSelection();
            gameTimer.pause();
            statusLabel.setText("已暂停");
            pauseButton.setText("继续对局");
        } else {
            gameTimer.resume();
            updateStatus();
            pauseButton.setText("暂停");
        }
    }

    //悔棋：撤销最后一手并同步计时与界面；暂停或无可悔棋步时提示
    public void undoMove() {
        if (!started || gameEnded || paused) {
            return;
        }
        if (!board.undoMove()) {
            JOptionPane.showMessageDialog(boardPanel,
                    "当前没有可悔的棋步", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        clearSelection();
        updateStatus();
        updateLastMoveLabel();
        updateCheckEffect();
        gameTimer.onMoveUndone();
    }

    //统一结束对局：锁定棋盘、清选中/特效、更新状态并弹窗
    private void endGame(String statusText, String dialogText, boolean stopTimer) {
        gameEnded = true;
        if (stopTimer) {
            gameTimer.stopClock();
        }
        clearSelection();
        boardPanel.clearCheck();
        statusLabel.setText("对局结束：" + statusText);
        JOptionPane.showMessageDialog(boardPanel, dialogText, "对局结束",
                JOptionPane.INFORMATION_MESSAGE);
    }

    //超时判负：停止计时、锁定棋盘并宣布胜负
    private void handleTimeout(boolean redTimedOut) {
        String loser = redTimedOut ? "红方" : "黑方";
        String winner = redTimedOut ? "黑方" : "红方";
        endGame(winner + "获胜（" + loser + "超时）",
                loser + "超时判负，" + winner + "获胜！", false);
    }

    //刷新计时标签，读秒时红色警示
    private void refreshTimerLabel() {
        timerLabel.setText(gameTimer.displayText());
        timerLabel.setForeground(gameTimer.isCountdown() ? new Color(211, 47, 47) : Color.BLACK);
    }
    
    //认输：锁定棋盘并弹窗提示对方获胜
    public void giveUp() {
        if (!started || gameEnded || paused) {
            return;
        }
        String winner = board.isRedTurn() ? "黑方" : "红方";
        endGame(winner + "获胜（对方认输）", "对方认输，" + winner + "获胜！", false);
    }
    //和棋邀请
    public void offerDraw() {
        if (!started || gameEnded || paused) {
            return;
        }
        int response = JOptionPane.showConfirmDialog(boardPanel,
                "对方请求和棋，是否同意？", "和棋请求", JOptionPane.YES_NO_OPTION);
        if (response == JOptionPane.YES_OPTION) {
            endGame("双方和棋", "双方同意和棋，游戏结束！", false);
        }
    }
    
    //保存对局：选择文件写入棋盘、回合与走棋历史，失败时弹窗提示
    public void saveGame() {
        GamePersistenceUI.saveGame(board, boardPanel);
    }

    //读取对局：校验通过后恢复棋盘、回合与历史；损坏存档弹窗提示且不影响当前局面
    public void loadGame() {
        GamePersistenceUI.loadGame(board, boardPanel, () -> {
            clearSelection();
            updateLastMoveLabel();
            updateCheckEffect(); // 存档中可能存在将军状态
            if (!paused) {
                updateStatus(); // 暂停期间保持"已暂停"提示
            }
        });
    }

    //刷新"当前玩家"显示，被将军时附加提示
    private void updateStatus() {
        statusLabel.setText(StatusText.currentPlayer(board));
    }

    //根据将军状态显示/清除被将军将帅的闪烁特效
    private void updateCheckEffect() {
        if (board.isCheck()) {
            int[] position = board.findGeneral(board.isRedTurn());
            if (position != null) {
                boardPanel.showCheck(position[0], position[1]);
            }
        } else {
            boardPanel.clearCheck();
        }
    }

    private void select(int row, int col) {
        selection.select(row, col);
        boardPanel.showSelection(row, col);
    }

    private void clearSelection() {
        selection.clear();
        boardPanel.showSelection(SelectionState.NONE, SelectionState.NONE);
    }
}
