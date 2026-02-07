// File: entities/Projectile.java
package entities;

import java.awt.Graphics2D;

/**
 * 抽象投射物基类，定义所有投射物的接口
 */
public abstract class Projectile {
    // 归属此弹的实体（玩家、敌机、Boss 等）
    private Object owner;

    // 位置与速度
    protected double x, y;
    protected final double vx, vy;

    // 过期标志
    private boolean expired = false;

    /**
     * 构造投射物
     *
     * @param startX 初始 X 坐标
     * @param startY 初始 Y 坐标
     * @param vx      水平速度
     * @param vy      垂直速度
     */
    public Projectile(double startX, double startY, double vx, double vy) {
        this.x = startX;
        this.y = startY;
        this.vx = vx;
        this.vy = vy;
    }

    /** 设置此投射物的拥有者（可以是 Player、EnemyType2、BossEnemy 等） */
    public void setOwner(Object owner) {
        this.owner = owner;
    }

    /** 获取此投射物的拥有者 */
    public Object getOwner() {
        return owner;
    }

    /**
     * 更新投射物状态；默认执行位移并调用子类 onUpdate
     *
     * @param dt 时间增量（秒）
     */
    public void update(double dt) {
        x += vx * dt;
        y += vy * dt;
        onUpdate(dt);
    }

    /**
     * 子类可覆盖以添加额外的更新逻辑（边界检查、加速等）
     *
     * @param dt 时间增量
     */
    protected void onUpdate(double dt) {}

    /**
     * 绘制投射物
     *
     * @param g 画布
     */
    public abstract void render(Graphics2D g);

    /**
     * 碰撞检测
     *
     * @param ox 对象左上角 X
     * @param oy 对象左上角 Y
     * @param ow 对象宽度
     * @param oh 对象高度
     * @return 如果相交返回 true
     */
    public abstract boolean checkCollision(double ox, double oy, double ow, double oh);

    /** 造成的伤害数值 */
    public abstract double getDamage();

    /** 是否已过期（例如出界或命中后） */
    public boolean isExpired() {
        return expired;
    }

    /** 标记投射物为过期 */
    public void expire() {
        this.expired = true;
    }

    /**
     * 边界检测辅助
     *
     * @param minX 左边界
     * @param minY 上边界
     * @param maxX 右边界
     * @param maxY 下边界
     */
    protected void checkBounds(double minX, double minY, double maxX, double maxY) {
        if (x < minX || x > maxX || y < minY || y > maxY) {
            expire();
        }
    }

    /** 获取当前 X 坐标 */
    public double getX() {
        return x;
    }

    /** 获取当前 Y 坐标 */
    public double getY() {
        return y;
    }
}
