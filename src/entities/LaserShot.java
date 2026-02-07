// File: entities/LaserShot.java
package entities;

import core.Difficulty;
import core.CollisionDetector;
import core.ResourceManager;

import java.awt.Graphics2D;
import java.awt.Image;

/**
 * 激光射击：普通、扇形（SPREAD）及 Boss 径向（BOSS_RADIAL）
 */
public class LaserShot extends Projectile {
    public enum Type { NORMAL, SPREAD, BOSS_RADIAL }

    private static final int SPRITE_SIZE = 16;   // 假设贴图是 16×16
    private static final double BASE_DAMAGE_NORMAL = 5;
    private static final double BASE_DAMAGE_SPREAD = 5;
    private static final double BASE_DAMAGE_RADIAL = 2;

    private double x, y;
    private final double vx, vy;
    private final double damage;
    private Image sprite;    // 允许在运行时替换贴图
    private final double minX, minY, maxX, maxY;
    private boolean expired = false;

    /**
     * @param startX       起点 X
     * @param startY       起点 Y
     * @param angleDeg     发射角度（度），0° 向上
     * @param speed        飞行速度
     * @param diff         难度
     * @param type         激光类型
     * @param screenWidth  屏幕宽度
     * @param screenHeight 屏幕高度
     */
    public LaserShot(double startX, double startY, double angleDeg, double speed,
                     Difficulty diff, Type type,
                     int screenWidth, int screenHeight) {
        super(startX, startY, 0, 0);
        this.x = startX;
        this.y = startY;

        // 计算速度分量（-90° 转换）
        double rad = Math.toRadians(angleDeg - 90);
        this.vx = Math.cos(rad) * speed;
        this.vy = Math.sin(rad) * speed;

        // 加载并缩放默认贴图
        Image src = ResourceManager.getImage("resources/images/laser.png");
        this.sprite = (src != null)
                ? src.getScaledInstance(SPRITE_SIZE, SPRITE_SIZE, Image.SCALE_SMOOTH)
                : null;

        // 缓存出界边界
        this.minX = -SPRITE_SIZE;
        this.minY = -SPRITE_SIZE;
        this.maxX = screenWidth  + SPRITE_SIZE;
        this.maxY = screenHeight + SPRITE_SIZE;

        // 计算基础伤害
        double base = switch (type) {
            case BOSS_RADIAL -> BASE_DAMAGE_RADIAL;
            case SPREAD      -> BASE_DAMAGE_SPREAD;
            default          -> BASE_DAMAGE_NORMAL;
        };
        // 根据难度再调整
        switch (diff) {
            case EASY:   this.damage = base;        break;
            case MEDIUM: this.damage = base * 1.2;  break;
            case HARD:   this.damage = base * 1.5;  break;
            default:     this.damage = base;        break;
        }
    }

    @Override
    public void update(double dt) {
        x += vx * dt;
        y += vy * dt;
        if (x < minX || x > maxX || y < minY || y > maxY) {
            expired = true;
        }
    }

    @Override
    public void render(Graphics2D g) {
        if (sprite != null) {
            g.drawImage(sprite, (int)x, (int)y, null);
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

    @Override
    public boolean isExpired() {
        return expired;
    }

    @Override
    public void expire() {
        expired = true;
    }

    /**
     * 在运行时替换当前贴图，比如用敌机2的攻击特效
     * @param img 新贴图
     */
    public void setSprite(Image img) {
        if (img != null) {
            this.sprite = img.getScaledInstance(
                    SPRITE_SIZE, SPRITE_SIZE, Image.SCALE_SMOOTH
            );
        }
    }
}
