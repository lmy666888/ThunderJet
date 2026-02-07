package entities;

import core.Difficulty;
import core.CollisionDetector;
import java.awt.Graphics2D;
import java.awt.Image;
import core.ResourceManager;

/**
 * 普通敌机1：自动追踪玩家，碰撞后自爆
 */
public class EnemyType1 {
    private static final int SIZE = 60;
    private static final double BASE_SPEED = 100;
    private static final double BASE_HEALTH = 5;
    private static final double BASE_COLLISION_DAMAGE = 1;

    private double x, y;
    private final double speed;
    private double health;
    private final double collisionDamage;
    private final int scoreValue = 5;
    private boolean alive = true;
    private final Image sprite;
    private final double minX, minY, maxX, maxY;

    /**
     * 构造函数
     */
    public EnemyType1(Difficulty diff, int screenWidth, int screenHeight) {
        this.x = Math.random() * (screenWidth - SIZE);
        this.y = -SIZE;
        this.speed = BASE_SPEED * diff.getSpeedMultiplier();
        this.health = BASE_HEALTH * diff.getHealthMultiplier();
        this.collisionDamage = BASE_COLLISION_DAMAGE * diff.getDamageMultiplier();
        this.sprite = ResourceManager.getImage(
                "resources/images/enemy1.png", SIZE, SIZE
        );
        this.minX = -SIZE;
        this.minY = -SIZE;
        this.maxX = screenWidth;
        this.maxY = screenHeight;
    }

    /** 供 Boss 召唤时设置位置 */
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /** 自动追踪两位玩家中最近的 */
    public void update(double dt, Player p1, Player p2) {
        if (!alive) return;
        // 选择最近玩家
        Player target;
        double d1 = p1.isDead() ? Double.MAX_VALUE :
                CollisionDetector.distance(x, y, p1.getX(), p1.getY());
        double d2 = p2.isDead() ? Double.MAX_VALUE :
                CollisionDetector.distance(x, y, p2.getX(), p2.getY());
        target = d1 < d2 ? p1 : p2;
        // 移动
        double dx = target.getX() - x;
        double dy = target.getY() - y;
        double len = Math.hypot(dx, dy);
        if (len > 1e-3) {
            x += dx/len * speed * dt;
            y += dy/len * speed * dt;
        }
        // 出界或生命耗尽
        if (x < minX || x > maxX || y < minY || y > maxY) {
            alive = false;
        }
    }

    /** 渲染 */
    public void render(Graphics2D g) {
        if (alive) {
            g.drawImage(sprite, (int)x, (int)y, null);
        }
    }

    /** 碰撞检测 */
    public boolean collides(double px, double py, double pw, double ph) {
        return CollisionDetector.intersects(
                x, y, SIZE, SIZE,
                px, py, pw, ph
        );
    }

    /** 受到伤害 */
    public void takeDamage(double dmg) {
        health -= dmg;
        if (health <= 0) {
            alive = false;
        }
    }

    public boolean isAlive() {
        return alive;
    }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return SIZE; }
    public double getHeight() { return SIZE; }
    public double getCollisionDamage() { return collisionDamage; }
    public int getScoreValue() { return scoreValue; }
}
