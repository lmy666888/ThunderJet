// File: entities/HomingMissile.java
package entities;

import core.Difficulty;
import core.CollisionDetector;
import core.ResourceManager;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Color;
import java.util.List;

/**
 * 自动追踪导弹：优先追踪最近的 EnemyType1、EnemyType2 或 Boss，
 * 没有目标时直线向上，出界或生命周期结束自动过期。
 */
public class HomingMissile extends Projectile {
    private static final double BASE_SPEED   = 350;
    private static final double BASE_DAMAGE  = 10;
    private static final int    SPRITE_SIZE  = 32;
    private static final double MAX_LIFE     = 5.0; // 最大生命周期（秒）

    private final double speed;
    private final double damage;
    private final Image  sprite;
    private final double minX, minY, maxX, maxY;

    private List<EnemyType1> targets1;
    private List<EnemyType2> targets2;
    private BossEnemy        boss;

    private double lifeTime = MAX_LIFE;

    public HomingMissile(double startX, double startY,
                         Difficulty diff,
                         int screenWidth, int screenHeight) {
        super(startX, startY, 0, 0);

        this.speed  = BASE_SPEED  * diff.getSpeedMultiplier();
        this.damage = BASE_DAMAGE * diff.getDamageMultiplier();

        // 尝试两种路径加载贴图，保证不会为 null
        Image img = ResourceManager.getImage(
                "resources/images/missile.png", SPRITE_SIZE, SPRITE_SIZE
        );
        if (img == null) {
            // 备用：classpath 下的路径
            img = ResourceManager.getImage(
                    "/images/missile.png", SPRITE_SIZE, SPRITE_SIZE
            );
        }
        if (img == null) {
            System.err.println("[HomingMissile] 警告：missile.png 加载失败，将使用占位图");
        }
        this.sprite = img;

        // 出界后过期的边界值
        this.minX = -SPRITE_SIZE;
        this.minY = -SPRITE_SIZE;
        this.maxX = screenWidth  + SPRITE_SIZE;
        this.maxY = screenHeight + SPRITE_SIZE;
    }

    public void setTargets1(List<EnemyType1> list) { this.targets1 = list; }
    public void setTargets2(List<EnemyType2> list) { this.targets2 = list; }
    public void setBoss(BossEnemy b)               { this.boss     = b; }

    @Override
    public void update(double dt) {
        // 确保目标列表已注入
        if (targets1 == null || targets2 == null) {
            expire();
            return;
        }

        lifeTime -= dt;
        if (lifeTime <= 0) {
            expire();
            return;
        }

        double bestDist = Double.MAX_VALUE, tx = 0, ty = 0;

        // Boss 优先
        if (boss != null && boss.isAlive()) {
            double cx = boss.getX() + boss.getWidth()/2.0;
            double cy = boss.getY() + boss.getHeight()/2.0;
            double d = CollisionDetector.distance(x, y, cx, cy);
            if (d < bestDist) { bestDist = d; tx = cx; ty = cy; }
        }
        // 普通敌机1
        for (EnemyType1 e : targets1) {
            if (!e.isAlive()) continue;
            double cx = e.getX() + e.getWidth()/2.0;
            double cy = e.getY() + e.getHeight()/2.0;
            double d = CollisionDetector.distance(x, y, cx, cy);
            if (d < bestDist) { bestDist = d; tx = cx; ty = cy; }
        }
        // 普通敌机2
        for (EnemyType2 e : targets2) {
            if (!e.isAlive()) continue;
            double cx = e.getX() + e.getWidth()/2.0;
            double cy = e.getY() + e.getHeight()/2.0;
            double d = CollisionDetector.distance(x, y, cx, cy);
            if (d < bestDist) { bestDist = d; tx = cx; ty = cy; }
        }

        double mvx, mvy;
        if (bestDist < Double.MAX_VALUE) {
            double dx = tx - x, dy = ty - y, len = Math.hypot(dx, dy);
            if (len > 1e-6) {
                mvx = dx / len * speed;
                mvy = dy / len * speed;
            } else {
                mvx = mvy = 0;
            }
        } else {
            // 无目标时直线向上
            mvx = 0;
            mvy = -speed;
        }

        x += mvx * dt;
        y += mvy * dt;

        // 边界检测
        if (x < minX || x > maxX || y < minY || y > maxY) {
            expire();
        }
    }

    @Override
    public void render(Graphics2D g) {
        int drawX = (int)(x - SPRITE_SIZE/2.0);
        int drawY = (int)(y - SPRITE_SIZE/2.0);

        if (sprite != null) {
            g.drawImage(sprite, drawX, drawY, null);
        } else {
            // 占位图：红色圆形
            g.setColor(Color.RED);
            g.fillOval(drawX, drawY, SPRITE_SIZE, SPRITE_SIZE);
        }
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
}
