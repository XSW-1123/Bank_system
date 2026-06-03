package thread;

public class SessionManager {
    // todo 会话管理线程

    private static final long SESSION_TIMEOUT = 180_000;    // 三分钟
    private static final int MAX_WRONG_ATTEMPTS = 5;       // 最大连续错误次数

    private long lastActivity;              // 最后一次活动的时间戳（毫秒）
    private int consecutiveWrongAttempts = 0;  // 连续密码错误次数
    private boolean locked = false;         // 是否被锁定
    private long lockUntil = 0;             // 锁定解除的时间戳


    public void touch() {
        lastActivity = System.currentTimeMillis();
    }

    public boolean isSessionExpired() {
        return !locked && System.currentTimeMillis() - lastActivity > SESSION_TIMEOUT;
    }

    public void recordWrongAttempt() {
        consecutiveWrongAttempts++;
    }

    public void recordSuccess() {
        consecutiveWrongAttempts = 0;
        locked = false;
    }

    public boolean isLocked() {
        if (locked && System.currentTimeMillis() < lockUntil) {
            return true;
        }
        if (locked && System.currentTimeMillis() >= lockUntil) {
            locked = false;
        }
        return locked;
    }

    public long tryAcquire() {
        if (consecutiveWrongAttempts >= MAX_WRONG_ATTEMPTS) {
            long waitSeconds = (long) Math.pow(2, consecutiveWrongAttempts - MAX_WRONG_ATTEMPTS + 1);
            lockUntil = System.currentTimeMillis() + waitSeconds * 1000;
            locked = true;
            return waitSeconds;
        }
        return 0;
    }
}