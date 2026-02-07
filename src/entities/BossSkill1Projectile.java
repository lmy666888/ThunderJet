package entities;

import core.Difficulty;
import core.CollisionDetector;
import java.awt.Graphics2D;
import java.awt.Color;

/**
 * Boss 技能1：径向球形激光
 * 优化：
 *  - 使用常量管理速率与半径
 *  - 应用 Difficulty 倍率
 *  - 缓存边界检测减少参数
 */
public class BossSkill1Projectile extends Projectile {
    private static final double BASE_SPEED   = 150;
    private static final double BASE_DAMAGE  = 2;
    private static final double RADIUS       = 8;

    private double x, y;
    private final double vx, vy;
    private final double damage;
    private final double boundX1, boundY1, boundX2, boundY2;
    private boolean expired = false;

    /**
     * 构造径向激光
     * @param startX       起点 X
     * @param startY       起点 Y
     * @param angleDeg     发射角度（度）
     * @param diff         难度
     * @param screenWidth  屏幕宽度
     * @param screenHeight 屏幕高度
     */
    public BossSkill1Projectile(double startX, double startY, double angleDeg,
                                Difficulty diff, int screenWidth, int screenHeight) {
        super(startX, startY, 0, 0);
        this.x = startX;
        this.y = startY;
        // 应用难度倍率
        double speed  = BASE_SPEED  * diff.getSpeedMultiplier();
        this.damage   = BASE_DAMAGE * diff.getDamageMultiplier();
        // 计算速度分量
        double rad = Math.toRadians(angleDeg);
        this.vx  = Math.cos(rad) * speed;
        this.vy  = Math.sin(rad) * speed;
        // 定义边界，出界则过期
        this.boundX1 = -RADIUS;
        this.boundY1 = -RADIUS;
        this.boundX2 = screenWidth + RADIUS;
        this.boundY2 = screenHeight + RADIUS;
    }

    @Override
    public void update(double dt) {
        x += vx * dt;
        y += vy * dt;
        // 出界检测
        if (x < boundX1 || x > boundX2 || y < boundY1 || y > boundY2) {
            expired = true;
        }
    }

    @Override
    public void render(Graphics2D g) {
        g.setColor(Color.ORANGE);
        int d = (int)(RADIUS * 2);
        g.fillOval((int)(x - RADIUS), (int)(y - RADIUS), d, d);
        g.setColor(Color.WHITE);
    }

    @Override
    public boolean checkCollision(double ox, double oy, double ow, double oh) {
        return CollisionDetector.intersects(
                x - RADIUS, y - RADIUS, RADIUS*2, RADIUS*2,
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

    /**
     * 主动过期
     */
    public void expire() {
        expired = true;
    }
}