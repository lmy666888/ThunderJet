package ui;

import java.awt.*;
import core.ResourceManager;
import entities.Player;
import entities.BossEnemy;

/**
 * HUD 界面：显示双人血条、Boss 血条与分数，死亡时在玩家位置显示 RIP 图标
 */
public class HUD {
    private static final int PLAYER_BAR_WIDTH  = 60;
    private static final int PLAYER_BAR_HEIGHT = 8;
    private static final int BOSS_BAR_WIDTH    = 150;
    private static final int BOSS_BAR_HEIGHT   = 10;
    private static final int RIP_SIZE          = 64;
    private static final Font SCORE_FONT       = new Font("Arial", Font.BOLD, 18);

    private final Image playerBarImg;
    private final Image bossBarImg;
    private final Image ripImg;

    private Player p1, p2;
    private BossEnemy boss;
    private int score;
    private double pct1, pct2, pctB;

    public HUD(int screenW, int screenH) {
        // 预先缩放底板贴图
        playerBarImg = ResourceManager.getImage(
                "resources/images/player_bar.png", PLAYER_BAR_WIDTH, PLAYER_BAR_HEIGHT);
        bossBarImg   = ResourceManager.getImage(
                "resources/images/boss_bar.png", BOSS_BAR_WIDTH, BOSS_BAR_HEIGHT);
        // RIP 图标
        ripImg = ResourceManager.getImage(
                "resources/images/rip.png", RIP_SIZE, RIP_SIZE);
    }

    public void update(Player p1, Player p2, int score, BossEnemy boss) {
        this.p1 = p1;
        this.p2 = p2;
        this.boss = boss;
        this.score = score;

        pct1 = p1.getHealth() / p1.getMaxHealth();
        pct2 = p2.getHealth() / p2.getMaxHealth();
        pctB = (boss != null && boss.isAlive())
                ? boss.getHealth() / boss.getMaxHealth()
                : 0;
    }

    public void render(Graphics2D g) {
        if (p1 == null || p2 == null) return; // 防止空指针异常

        // 玩家1
        if (p1.isDead()) {
            int rx = (int)(p1.getX() - RIP_SIZE / 2.0);
            int ry = (int)(p1.getY() - RIP_SIZE / 2.0);
            if (ripImg != null) {
                g.drawImage(ripImg, rx, ry, RIP_SIZE, RIP_SIZE, null);
            }
        } else {
            int x1 = (int)(p1.getX() - PLAYER_BAR_WIDTH / 2.0);
            int y1 = (int)(p1.getY() + 40);
            if (playerBarImg != null) {
                g.drawImage(playerBarImg, x1, y1, null);
            }
            g.setColor(Color.GREEN);
            g.fillRect(x1, y1, (int)(PLAYER_BAR_WIDTH * pct1), PLAYER_BAR_HEIGHT);
        }

        // 玩家2
        if (p2.isDead()) {
            int rx = (int)(p2.getX() - RIP_SIZE / 2.0);
            int ry = (int)(p2.getY() - RIP_SIZE / 2.0);
            if (ripImg != null) {
                g.drawImage(ripImg, rx, ry, RIP_SIZE, RIP_SIZE, null);
            }
        } else {
            int x2 = (int)(p2.getX() - PLAYER_BAR_WIDTH / 2.0);
            int y2 = (int)(p2.getY() + 40);
            if (playerBarImg != null) {
                g.drawImage(playerBarImg, x2, y2, null);
            }
            g.setColor(Color.GREEN);
            g.fillRect(x2, y2, (int)(PLAYER_BAR_WIDTH * pct2), PLAYER_BAR_HEIGHT);
        }

        // Boss 血条
        if (boss != null && boss.isAlive()) {
            int bx = (int)(boss.getX() - BOSS_BAR_WIDTH / 2.0);
            int by = (int)(boss.getY() - 50);
            if (bossBarImg != null) {
                g.drawImage(bossBarImg, bx, by, null);
            }
            g.setColor(Color.RED);
            g.fillRect(bx, by, (int)(BOSS_BAR_WIDTH * pctB), BOSS_BAR_HEIGHT);
        }

        // 分数
        g.setFont(SCORE_FONT);
        g.setColor(Color.WHITE);
        g.drawString("Score: " + score, 20, 24);
    }

}
