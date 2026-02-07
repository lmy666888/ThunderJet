// File: entities/Beam.java
package entities;

import core.Difficulty;
import core.CollisionDetector;
import java.awt.Graphics2D;
import java.awt.Color;

/**
 * Boss 的激光束攻击：从指定点垂直向下延伸，并可随 Boss 移动
 */
public class Beam extends Projectile {
    private static final double BASE_WIDTH   = 10;
    private static final double BASE_DAMAGE  = 10;
    // 永不自动过期，由 Boss 控制
    private static final double DURATION_SEC = Double.MAX_VALUE;

    private double x, y;
    private final double length;
    private final double width;
    private final double damage;
    private boolean expired = false;

    /**
     * @param startX 发射中心 X
     * @param startY 发射起点 Y
     * @param length 激光长度
     * @param diff   难度，影响伤害
     */
    public Beam(double startX, double startY, double length, Difficulty diff) {
        super(startX, startY, 0, 0);
        this.width  = BASE_WIDTH;
        this.x      = startX - width / 2;
        this.y      = startY;
        this.length = length;
        // 将基础伤害按难度倍率缩放
        this.damage = BASE_DAMAGE * diff.getDamageMultiplier();
    }

    @Override
    public void update(double dt) {
        // 不自动过期，由 Boss 决定何时调用 expire()
        super.update(dt);
    }

    @Override
    public void render(Graphics2D g) {
        g.setColor(Color.RED);
        g.fillRect((int)x, (int)y, (int)width, (int)length);
        // 重置颜色以免影响后续绘制
        g.setColor(Color.WHITE);
    }

    @Override
    public boolean checkCollision(double ox, double oy, double ow, double oh) {
        return CollisionDetector.intersects(
                x, y, width, length,
                ox, oy, ow, oh
        );
    }

    @Override
    public double getDamage() {
        return damage;
    }

    @Override
    public boolean isExpired() {
        return expired;
    }

    /** 立即令激光过期（例如 Boss 死亡时调用） */
    @Override
    public void expire() {
        expired = true;
    }

    /**
     * 将激光的起点移动到 Boss 底部，使其始终跟随。
     * @param centerX Boss 的水平中心
     * @param startY  Boss 底部 Y 坐标
     */
    public void setOrigin(double centerX, double startY) {
        this.x = centerX - width / 2;
        this.y = startY;
        this.expired = false;
    }
}
