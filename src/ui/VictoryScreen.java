package ui;

import java.awt.*;
import core.ResourceManager;

/**
 * 胜利界面：显示背景图片、呼吸高亮的“VICTORY!”以及玩家最终得分和重启提示
 */
public class VictoryScreen {
    private final int screenW, screenH;
    private double blinkTimer = 0;

    private static final Color HINT_COLOR  = Color.WHITE;
    private static final Font  TITLE_FONT  = new Font("Arial", Font.BOLD, 64);
    private static final Font  SCORE_FONT  = new Font("Arial", Font.BOLD, 48);
    private static final Font  HINT_FONT   = new Font("Arial", Font.PLAIN, 24);

    private final Image background;
    private int finalScore;

    /**
     * @param screenW 窗口宽度
     * @param screenH 窗口高度
     * @param score   玩家最终分数
     */
    public VictoryScreen(int screenW, int screenH, int score) {
        this.screenW = screenW;
        this.screenH = screenH;
        this.finalScore = score;
        // 加载并拉伸背景
        Image raw = ResourceManager.getImage("resources/images/victory.png");
        background = raw != null
                ? raw.getScaledInstance(screenW, screenH, Image.SCALE_SMOOTH)
                : null;
    }

    /**
     * 更新呼吸动画计时（每帧调用，dt 秒）
     * @param dt 时间增量（秒）
     */
    public void update(double dt) {
        blinkTimer = (blinkTimer + dt) % 1.0;
    }

    /**
     * 渲染胜利界面
     * @param g Graphics2D 画布
     */
    public void render(Graphics2D g) {
        // 背景
        if (background != null) {
            g.drawImage(background, 0, 0, screenW, screenH, null);
        } else {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, screenW, screenH);
        }

        // 呼吸高亮的“VICTORY!”文字
        String title = "VICTORY!";
        g.setFont(TITLE_FONT);
        float alpha = 0.5f + 0.5f * (float)Math.sin(blinkTimer * Math.PI * 2);
        g.setColor(new Color(1f, 1f, 0f, alpha));
        FontMetrics fmTitle = g.getFontMetrics();
        int tw = fmTitle.stringWidth(title);
        int tx = (screenW - tw) / 2;
        int ty = screenH / 3;
        g.drawString(title, tx, ty);

        // 最终分数
        String scoreText = "Score: " + finalScore;
        g.setFont(SCORE_FONT);
        g.setColor(Color.WHITE);
        FontMetrics fmScore = g.getFontMetrics();
        int sw = fmScore.stringWidth(scoreText);
        int sx = (screenW - sw) / 2;
        int sy = ty + 60;
        g.drawString(scoreText, sx, sy);

        // 重启提示文字
        String hint = "Press Enter to return to menu";
        g.setFont(HINT_FONT);
        g.setColor(HINT_COLOR);
        FontMetrics fmHint = g.getFontMetrics();
        int hw = fmHint.stringWidth(hint);
        int hx = (screenW - hw) / 2;
        int hy = sy + 50;
        g.drawString(hint, hx, hy);
    }

    /**
     * 更新最终分数，在从游戏逻辑回到胜利界面时调用
     */
    public void setFinalScore(int score) {
        this.finalScore = score;
    }
}
