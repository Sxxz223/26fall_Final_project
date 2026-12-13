package edu.sustech.xiangqi.timer;

import javax.swing.Timer;

// 对局计时器：每方总时间 25 分钟，每步限时 1 分钟，每走一步加 5 秒；
// 总时间剩 30 秒进入读秒提示；任意超时判负并停止计时
public class GameTimer {
    public interface Listener {
        // 每次时间变化时刷新界面
        void onTick();

        // 超时判负：参数为超时一方（true=红方超时）
        void onTimeout(boolean redTimedOut);
    }

    private static final long TOTAL_BANK_MS = 25 * 60 * 1000;
    private static final long MOVE_LIMIT_MS = 60 * 1000;
    private static final long INCREMENT_MS = 5 * 1000;
    private static final long COUNTDOWN_MS = 30 * 1000;
    private static final long TICK_MS = 100;

    private final Timer ticker = new Timer((int) TICK_MS, e -> tick());

    private long redBankMs = TOTAL_BANK_MS;
    private long blackBankMs = TOTAL_BANK_MS;
    private long moveElapsedMs = 0;
    private boolean redToMove = true;
    private boolean running = false;
    private boolean paused = false;
    private long lastTickAt = 0;
    private Listener listener;

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    //开局计时
    public void start() {
        if (running) {
            return;
        }
        running = true;
        lastTickAt = System.currentTimeMillis();
        ticker.start();
        notifyTick();
    }

    //重新开始：重置双方时间与步时，回到红方计时
    public void restart() {
        ticker.stop();
        running = false;
        paused = false;
        redBankMs = TOTAL_BANK_MS;
        blackBankMs = TOTAL_BANK_MS;
        moveElapsedMs = 0;
        redToMove = true;
        start();
    }

    //走子完成：当前走子方加 5 秒，步时清零，换对方计时
    //（超时后控制器已锁定棋盘，不会再触发本方法）
    public void onMoveCompleted() {
        if (redToMove) {
            redBankMs += INCREMENT_MS;
        } else {
            blackBankMs += INCREMENT_MS;
        }
        moveElapsedMs = 0;
        redToMove = !redToMove;
        notifyTick();
    }

    //悔棋：回到上一手走子方计时，并收回该手获得的 5 秒加成
    public void onMoveUndone() {
        redToMove = !redToMove;
        moveElapsedMs = 0;
        if (redToMove) {
            redBankMs = Math.max(0, redBankMs - INCREMENT_MS);
        } else {
            blackBankMs = Math.max(0, blackBankMs - INCREMENT_MS);
        }
        notifyTick();
    }

    //停止计时（对局结束）
    public void stopClock() {
        running = false;
        ticker.stop();
    }

    //暂停对局：冻结双方计时
    public void pause() {
        if (!running || paused) {
            return;
        }
        paused = true;
        ticker.stop();
        notifyTick();
    }

    //继续对局：从暂停处恢复计时
    public void resume() {
        if (!running || !paused) {
            return;
        }
        paused = false;
        lastTickAt = System.currentTimeMillis();
        ticker.start();
        notifyTick();
    }

    private void tick() {
        if (!running) {
            return;
        }
        long now = System.currentTimeMillis();
        advance(now - lastTickAt);
        lastTickAt = now;
        notifyTick();
    }

    //推进时间并判定超时（包内可见，供测试精确驱动）
    void advance(long deltaMs) {
        if (deltaMs <= 0 || paused) {
            return;
        }
        if (redToMove) {
            redBankMs = Math.max(0, redBankMs - deltaMs);
        } else {
            blackBankMs = Math.max(0, blackBankMs - deltaMs);
        }
        moveElapsedMs += deltaMs;

        boolean bankExhausted = redToMove ? redBankMs <= 0 : blackBankMs <= 0;
        if (bankExhausted || moveElapsedMs >= MOVE_LIMIT_MS) {
            stopClock();
            if (listener != null) {
                listener.onTimeout(redToMove);
            }
        }
    }

    //当前走子方是否进入读秒（总时间 ≤ 30 秒）
    public boolean isCountdown() {
        return activeBankMs() <= COUNTDOWN_MS;
    }

    //计时标签显示文本：▶ 标记正在计时的一方（未开局时不显示），
    //对局中额外显示本步剩余时间（每步 1 分钟），读秒时附加提示
    public String displayText() {
        String text = String.format("%s 红方 %s    %s 黑方 %s",
                running && redToMove ? "▶" : "　", format(redBankMs),
                running && !redToMove ? "▶" : "　", format(blackBankMs));
        if (running) {
            text += String.format("　步时 %s", format(Math.max(0, MOVE_LIMIT_MS - moveElapsedMs)));
        }
        if (paused) {
            text += "（暂停）";
        } else if (isCountdown()) {
            text += "（读秒）";
        }
        return text;
    }

    private long activeBankMs() {
        return redToMove ? redBankMs : blackBankMs;
    }

    private void notifyTick() {
        if (listener != null) {
            listener.onTick();
        }
    }

    //毫秒格式化为 分:秒
    private static String format(long ms) {
        long totalSeconds = ms / 1000;
        return String.format("%d:%02d", totalSeconds / 60, totalSeconds % 60);
    }
}
