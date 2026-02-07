// File: ui/PauseMenu.java
package ui;

import java.awt.*;

/**
 * 暂停菜单：显示半透明遮罩、呼吸高亮的“PAUSED”文字以及提示
 */
public class PauseMenu {
    private final int screenW, screenH;
    private double blinkTimer = 0;

    private static final Color OVERLAY_COLOR = new Color(0, 0, 0, 150);
    private static final Font  PAUSE_FONT    = new Font("Arial", Font.BOLD, 64);
    private static final Font  HINT_FONT     = new Font("Arial", Font.PLAIN, 24);

    /**
     * @param screenW 屏幕宽度
     * @param screenH 屏幕高度
     */
    public PauseMenu(int screenW, int screenH) {
        this.screenW = screenW;
        this.screenH = screenH;
    }

    /**
     * 更新呼吸动画计时（每帧调用，dt 秒）
     * @param dt 时间增量（秒）
     */
    public void update(double dt) {
        blinkTimer = (blinkTimer + dt) % 1.0; // 1 秒一个呼吸周期
    }

    /**
     * 渲染暂停界面
     * @param g Graphics2D 画布
     */
    public void render(Graphics2D g) {
        // 1) 半透明遮罩
        g.setColor(OVERLAY_COLOR);
        g.fillRect(0, 0, screenW, screenH);

        // 2) 呼吸高亮的“PAUSED”文字
        String text = "PAUSED";
        g.setFont(PAUSE_FONT);
        // alpha 在 0.0–1.0 之间往复
        float alpha = 0.5f + 0.5f * (float) Math.sin(blinkTimer * Math.PI * 2);
        g.setColor(new Color(1f, 1f, 1f, alpha));
        FontMetrics fm = g.getFontMetrics();
        int tw = fm.stringWidth(text);
        int tx = (screenW - tw) / 2;
        int ty = screenH / 2;
        g.drawString(text, tx, ty);

        // 3) 固定提示文字
        String hint = "Press P to resume";
        g.setFont(HINT_FONT);
        g.setColor(Color.LIGHT_GRAY);
        fm = g.getFontMetrics();
        int hw = fm.stringWidth(hint);
        int hx = (screenW - hw) / 2;
        int hy = ty + 40;
        g.drawString(hint, hx, hy);
    }
}
