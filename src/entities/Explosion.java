// File: entities/Explosion.java
package entities;

import java.awt.Graphics2D;
import java.awt.Image;
import core.ResourceManager;

public class Explosion {
    // 精灵表路径
    private static final String SPRITESHEET = "resources/images/explosion_spritesheet.png";
    // 列数、行数
    private static final int FRAME_COLS = 8;
    private static final int FRAME_ROWS = 6;
    private static final int TOTAL_FRAMES = FRAME_COLS * FRAME_ROWS; // 48
    // 整图尺寸
    private static final int SHEET_W = 282;
    private static final int SHEET_H = 211;
    // 单帧尺寸（向下取整）
    private static final int FRAME_W = SHEET_W / FRAME_COLS; // 35
    private static final int FRAME_H = SHEET_H / FRAME_ROWS; // 35
    // 动画总时长（秒），可调
    private static final double DURATION = 0.8;

    private final Image sheet;
    private final double x, y;      // 爆炸中心
    private double timer = 0;
    private final double frameTime = DURATION / TOTAL_FRAMES;

    public Explosion(double centerX, double centerY) {
        // 把坐标从中心转换为左上角
        this.x = centerX - FRAME_W / 2.0;
        this.y = centerY - FRAME_H / 2.0;
        this.sheet = ResourceManager.getImage(SPRITESHEET);
    }

    /** 更新动画进度 */
    public void update(double dt) {
        timer += dt;
    }

    /** 渲染当前帧 */
    public void render(Graphics2D g) {
        int frameIndex = (int)(timer / frameTime);
        if (frameIndex >= TOTAL_FRAMES) frameIndex = TOTAL_FRAMES - 1;
        int row = frameIndex / FRAME_COLS;
        int col = frameIndex % FRAME_COLS;

        int sx1 = col * FRAME_W;
        int sy1 = row * FRAME_H;
        int sx2 = sx1 + FRAME_W;
        int sy2 = sy1 + FRAME_H;

        g.drawImage(
                sheet,
                (int)x, (int)y, (int)(x + FRAME_W), (int)(y + FRAME_H),
                sx1, sy1, sx2, sy2,
                null
        );
    }

    /** 动画是否播放完毕 */
    public boolean isFinished() {
        return timer >= DURATION;
    }
}
