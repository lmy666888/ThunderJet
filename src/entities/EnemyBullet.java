package entities;

import core.Difficulty;
import core.CollisionDetector;
import core.ResourceManager;
import java.awt.Graphics2D;
import java.awt.Image;
import java.util.List;

/**
 * 敌机2发射的追踪子弹：自动追踪最近的玩家
 * 优化：
 *  - 使用 switch 而非不存在的 getSpeedMultiplier()
 *  - 缩放贴图一次性完成
 *  - 缓存出界边界值
 */
public class EnemyBullet extends Projectile {
    private static final int SPRITE_SIZE = 16;  // 按实际图片尺寸调整

    private double x, y;
    private final double speed;
    private final double damage;
    private final Image sprite;
    private final double minX, minY, maxX, maxY;
    private boolean expired = false;

    // 追踪目标列表
    private List<Player> targets;

    /**
     * 构造函数
     */
    public EnemyBullet(double startX, double startY, Difficulty diff,
                       int screenWidth, int screenHeight) {
        super(startX, startY, 0, 0);
        this.x = startX;
        this.y = startY;

        // 根据难度设定速度和伤害
        switch (diff) {
            case EASY:
                speed  = 150;
                damage = 1;
                break;
            case MEDIUM:
                speed  = 250;
                damage = 2;
                break;
            case HARD:
                speed  = 350;
                damage = 3;
                break;
            default:
                speed  = 200;
                damage = 1;
        }

        // 加载并缩放贴图
        this.sprite = ResourceManager.getImage(
                "resources/images/enemy_bullet.png",
                SPRITE_SIZE, SPRITE_SIZE
        );

        // 预compute 出界边界
        this.minX = -SPRITE_SIZE;
        this.minY = -SPRITE_SIZE;
        this.maxX = screenWidth  + SPRITE_SIZE;
        this.maxY = screenHeight + SPRITE_SIZE;
    }

    /** 设置目标列表 */
    public void setTargets(List<Player> players) {
        this.targets = players;
    }

    @Override
    public void update(double dt) {
        if (targets != null && !targets.isEmpty()) {
            // 找到最近目标
            double bestDist = Double.MAX_VALUE;
            double tx = 0, ty = 0;
            for (Player p : targets) {
                if (p.isDead()) continue;
                double dx = p.getX() - x, dy = p.getY() - y;
                double d = Math.hypot(dx, dy);
                if (d < bestDist) {
                    bestDist = d;
                    tx = p.getX();
                    ty = p.getY();
                }
            }
            if (bestDist < Double.MAX_VALUE) {
                x += (tx - x) / bestDist * speed * dt;
                y += (ty - y) / bestDist * speed * dt;
            } else {
                // 如果遍历后没有活目标，直线下落
                y += speed * dt;
            }
        } else {
            // 无目标则垂直下落
            y += speed * dt;
        }

        // 出界过期
        if (x < minX || x > maxX || y < minY || y > maxY) {
            expired = true;
        }
    }

    @Override
    public void render(Graphics2D g) {
        g.drawImage(sprite, (int)x, (int)y, null);
    }

    @Override
    public boolean checkCollision(double ox, double oy, double ow, double oh) {
        return CollisionDetector.intersects(
                x, y, SPRITE_SIZE, SPRITE_SIZE,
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

    /** 主动过期 */
    @Override
    public void expire() {
        this.expired = true;
    }
}
