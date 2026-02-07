package utils;

/**
 * 通用倒计时/计时器工具类，用于跟踪时长、倒计时以及检查过期状态
 */
public class Timer {
    private double duration;    // 总时长（秒）
    private double remaining;   // 剩余时间（秒）
    private boolean running;    // 是否正在运行

    /**
     * 构造一个计时器，初始时处于停止状态，remaining = duration
     * @param duration 计时总时长（秒）
     */
    public Timer(double duration) {
        this.duration = duration;
        this.remaining = duration;
        this.running = false;
    }

    /**
     * 开始或重置计时：remaining 重置为 duration，开始运行
     */
    public void start() {
        this.remaining = duration;
        this.running = true;
    }

    /**
     * 停止计时（暂停），保留当前 remaining
     */
    public void stop() {
        this.running = false;
    }

    /**
     * 更新计时器，需在游戏主循环或定时逻辑中每帧调用
     * @param dt 时间增量（秒）
     */
    public void update(double dt) {
        if (!running) return;
        remaining -= dt;
        if (remaining <= 0) {
            remaining = 0;
            running = false;
        }
    }

    /**
     * 检查计时器是否已完成（倒计时结束）
     * @return 如果 remaining == 0，返回 true
     */
    public boolean isExpired() {
        return remaining <= 0;
    }

    /**
     * 获取剩余时间（秒）
     * @return remaining
     */
    public double getRemaining() {
        return remaining;
    }

    /**
     * 获取总时长（秒）
     * @return duration
     */
    public double getDuration() {
        return duration;
    }

    /**
     * 设置新的总时长，并重置 remaining
     * @param duration 新时长（秒）
     */
    public void setDuration(double duration) {
        this.duration = duration;
        this.remaining = duration;
    }

    /**
     * 判断计时器是否正在运行
     * @return running
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * 重置计时器为停止状态，remaining 重置为 duration
     */
    public void reset() {
        this.remaining = duration;
        this.running = false;
    }
}