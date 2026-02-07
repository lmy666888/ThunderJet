// File: entities/EnemyType2.java
package entities;

import core.Difficulty;
import core.CollisionDetector;
import core.ResourceManager;
import java.awt.Graphics2D;
import java.awt.Image;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 普通敌机2：在屏幕内随机目标点间漫游，
 * 周期发射激光子弹（使用 enemy1_attack 特效），碰撞到玩家自爆。
 */
public class EnemyType2 {
    private static final int SIZE = 60;
    private static final double BASE_SPEED    = 120;   // 调慢移动速度
    private static final double BASE_HEALTH   = 5;
    private static final double BASE_COOLDOWN = 1.5;   // 秒

    private final Difficulty diff;
    private final int screenWidth, screenHeight;

    private double x, y;
    private double speed;
    private double health;
    private final double shootCooldown;
    private double shootTimer = 0;

    // 漫游目标点
    private double targetX, targetY;

    private boolean alive = true;

    private final Image sprite;
    private final Image attackSprite;  // 攻击特效贴图
    private final List<Projectile> newProjectiles = new ArrayList<>();
    private final Random rnd = new Random();

    public EnemyType2(Difficulty diff, int screenWidth, int screenHeight) {
        this.diff         = diff;
        this.screenWidth  = screenWidth;
        this.screenHeight = screenHeight;
        this.speed        = BASE_SPEED * diff.getSpeedMultiplier();
        this.health       = BASE_HEALTH * diff.getHealthMultiplier();
        this.shootCooldown = BASE_COOLDOWN / diff.getSpeedMultiplier();

        // 初始位置：屏幕内随机
        this.x = rnd.nextDouble() * (screenWidth - SIZE);
        this.y = rnd.nextDouble() * (screenHeight - SIZE);

        pickNewTarget();

        // 载入并缩放贴图
        sprite = ResourceManager.getImage(
                "resources/images/enemy2.png", SIZE, SIZE
        );
        attackSprite = ResourceManager.getImage(
                "resources/images/enemy1_attack.png", 16, 16
        );
    }

    /** 为漫游选一个新的目标点 */
    private void pickNewTarget() {
        targetX = rnd.nextDouble() * (screenWidth - SIZE);
        targetY = rnd.nextDouble() * (screenHeight - SIZE);
    }

    /**
     * 更新：漫游移动、发射激光、越界修正
     */
    public void update(double dt, List<Player> players) {
        if (!alive) return;

        // 1) 朝目标点移动
        double dx = targetX - x;
        double dy = targetY - y;
        double dist = Math.hypot(dx, dy);
        if (dist < speed*dt || dist < 5) {
            pickNewTarget();
        } else {
            x += dx/dist * speed * dt;
            y += dy/dist * speed * dt;
        }

        // 2) 保证不出屏幕
        x = Math.max(0, Math.min(x, screenWidth  - SIZE));
        y = Math.max(0, Math.min(y, screenHeight - SIZE));

        // 3) 周期性发射普通激光，分别指向两个玩家
        shootTimer += dt;
        if (shootTimer >= shootCooldown) {
            shootTimer -= shootCooldown;
            for (Player p : players) {
                if (p.isDead()) continue;
                double pdx = p.getX() - (x + SIZE/2.0);
                double pdy = p.getY() - (y + SIZE/2.0);
                double angleDeg = Math.toDegrees(Math.atan2(pdy, pdx)) + 90;
                LaserShot shot = new LaserShot(
                        x + SIZE/2.0,
                        y + SIZE/2.0,
                        angleDeg,
                        300,
                        diff,
                        LaserShot.Type.NORMAL,
                        screenWidth,
                        screenHeight
                );
                // 标记归属
                shot.setOwner(this);
                // 如果 LaserShot 支持自定义贴图，请确保已在 LaserShot 类中添加：
                //     public void setSprite(Image s) { this.sprite = s; }
                shot.setSprite(attackSprite);
                newProjectiles.add(shot);
            }
        }
    }

    /** 渲染 */
    public void render(Graphics2D g) {
        if (alive && sprite != null) {
            g.drawImage(sprite, (int)x, (int)y, null);
        }
    }

    /** 收集刚发射的子弹 */
    public List<Projectile> collectProjectiles() {
        List<Projectile> out = new ArrayList<>(newProjectiles);
        newProjectiles.clear();
        // 为了后续碰撞识别，设置每颗子弹的归属
        for (Projectile pr : out) {
            pr.setOwner(this);
        }
        return out;
    }

    /** 受击 */
    public void takeDamage(double dmg) {
        health -= dmg;
        if (health <= 0) alive = false;
    }

    /** 碰撞检测 */
    public boolean collides(double px, double py, double pw, double ph) {
        return CollisionDetector.intersects(
                x, y, SIZE, SIZE,
                px, py, pw, ph
        );
    }

    // getters
    public boolean isAlive()       { return alive; }
    public double  getX()          { return x; }
    public double  getY()          { return y; }
    public double  getWidth()      { return SIZE; }
    public double  getHeight()     { return SIZE; }
    public int     getScoreValue() { return 10; }
}
