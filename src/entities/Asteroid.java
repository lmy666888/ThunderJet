package entities;

import core.Difficulty;
import core.CollisionDetector;
import java.awt.Graphics2D;
import java.awt.Image;
import core.ResourceManager;

/**
 * 小行星实体：从屏幕顶部随机位置落下，可与玩家碰撞
 */
public class Asteroid {
    private static final int SIZE = 60;           // 贴图与碰撞尺寸

    private double x, y;
    private final double speed;
    private final int damage;
    private final int scoreValue = 1;

    private final Image sprite;
    private boolean consumed = false;
    private final int screenWidth, screenHeight;

    /**
     * 构造函数，依据难度和屏幕尺寸初始化
     */
    public Asteroid(Difficulty diff, int screenWidth, int screenHeight) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        // 随机水平位置
        this.x = Math.random() * (screenWidth - SIZE);
        this.y = -SIZE;
        // 速度与伤害根据难度倍率
        this.speed = 100 * diff.getSpeedMultiplier();
        this.damage = (int)(2 * diff.getDamageMultiplier());
        // 加载并缩放贴图
        this.sprite = ResourceManager.getImage(
                "resources/images/asteroid.png", SIZE, SIZE
        );
    }

    /** 更新位置及生命周期 */
    public void update(double dt) {
        y += speed * dt;
        if (y > screenHeight) {
            consumed = true;
        }
    }

    /** 绘制小行星 */
    public void render(Graphics2D g) {
        g.drawImage(sprite, (int)x, (int)y, null);
    }

    /** 矩形 AABB 碰撞检测 */
    public boolean collides(double px, double py, double pw, double ph) {
        return CollisionDetector.intersects(
                x, y, SIZE, SIZE,
                px, py, pw, ph
        );
    }

    public int getDamage()      { return damage; }
    public int getScoreValue()  { return scoreValue; }
    public boolean isConsumed() { return consumed; }
    public void consume()       { consumed = true; }

    // Getter
    public double getX()      { return x; }
    public double getY()      { return y; }
    public double getWidth()  { return SIZE; }
    public double getHeight() { return SIZE; }
}
