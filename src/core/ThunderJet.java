
// File: core/ThunderJet.java
package core;

import java.awt.Image;
import java.awt.event.KeyEvent;
import java.util.*;
import javax.swing.*;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import entities.*;
import ui.*;
import utils.Timer;

public class ThunderJet extends GameEngine {
    private boolean justReturnedToMenu = false;

    private GameState state = GameState.MENU;
    private Difficulty difficulty = Difficulty.MEDIUM;
    private Image background;

    private Player player1, player2;
    private List<EnemyType1> enemies1 = new ArrayList<>();
    private List<EnemyType2> enemies2 = new ArrayList<>();
    private List<Asteroid> asteroids = new ArrayList<>();
    private BossEnemy boss;
    private boolean bossSpawned = false;

    private List<Projectile> projectiles = new ArrayList<>();
    private List<Explosion> explosions = new ArrayList<>();
    private Timer spawnTimer1, spawnTimer2, spawnTimerAst;
    private boolean player1Exploded = false;
    private boolean player2Exploded = false;


    private Image p1Sprite, p2Sprite, pFlame;

    private int score;

    private static final String MENU_BGM    = "resources/audio/menu.wav";
    private static final String BATTLE_BGM  = "resources/audio/battle.wav";
    private static final String BOSS_BGM    = "resources/audio/boss.wav";
    private static final String SFX_EXPLODE = "resources/audio/explode.wav";
    private static final String SFX_VICTORY = "resources/audio/victory.wav";

    private MenuScreen menuScreen;
    private HUD hud;
    private PauseMenu pauseMenu;
    private VictoryScreen victoryScreen;
    private SwingUtilities SwingUtilities;

    public static void main(String[] args) {
        createGame(new ThunderJet(), 60);
    }

    @Override
    public void init() {
        setWindowSize(800, 600);

        // 播放菜单音乐
        AudioManager.playBgm(MENU_BGM);

         //预加载并拉伸背景
       Image rawBg = ResourceManager.getImage("resources/images/game_bg.png");
        background = rawBg != null
                ? rawBg.getScaledInstance(width(), height(), Image.SCALE_SMOOTH)
                : null;
        // 预加载玩家和尾焰贴图
        p1Sprite = ResourceManager.getImage("resources/images/player1.png", 64, 64);
        p2Sprite = ResourceManager.getImage("resources/images/player2.png", 64, 64);
        pFlame   = ResourceManager.getImage("resources/images/player_flame.png", 32, 32);
        ResourceManager.getImage("resources/images/boss.png", 120, 100);
        ResourceManager.getImage("resources/images/boss_skill1.png", 16, 16);
// ThunderJet.init() 中


        // 初始化 UI
       // JComponent canvas = (JComponent) mFrame.getContentPane();
        menuScreen    = new MenuScreen(mPanel);
        hud           = new HUD(width(), height());
        pauseMenu     = new PauseMenu(width(), height());
        victoryScreen = new VictoryScreen(width(), height(), score);

        // 初始化刷怪/小行星计时器
        spawnTimer1   = new Timer(5.0);
        spawnTimer2   = new Timer(5.0);
        spawnTimerAst = new Timer(3.0);
        spawnTimer1.start();
        spawnTimer2.start();
        spawnTimerAst.start();

        // 首次构建所有游戏对象
        SwingUtilities.invokeLater(() -> {
            resetGame();                // 现在 width()/height() 已是 800×600
            mFrame.addKeyListener(this);
        });
    }

    /**
     * 初始化或重置两名玩家及其按键绑定
     */
    private void resetPlayers() {
        // Player 1
        player1 = new Player(100, height()/2.0, p1Sprite, pFlame, width(), height());
        player1.setKeyBinding(KeyEvent.VK_W, v -> player1.setUp(v));
        player1.setKeyBinding(KeyEvent.VK_S, v -> player1.setDown(v));
        player1.setKeyBinding(KeyEvent.VK_A, v -> player1.setLeft(v));
        player1.setKeyBinding(KeyEvent.VK_D, v -> player1.setRight(v));
        player1.setKeyBinding(KeyEvent.VK_F, v -> player1.setFiring(v));
        player1.setKeyBinding(KeyEvent.VK_Q, v -> player1.setSkill1(v));
        player1.setKeyBinding(KeyEvent.VK_E, v -> player1.setSkill2(v));
        player1.setKeyBinding(KeyEvent.VK_R, v -> player1.setSkill3(v));

        // Player 2
        player2 = new Player(width() - 100, height()/2.0, p2Sprite, pFlame, width(), height());
        player2.setKeyBinding(KeyEvent.VK_UP,    v -> player2.setUp(v));
        player2.setKeyBinding(KeyEvent.VK_DOWN,  v -> player2.setDown(v));
        player2.setKeyBinding(KeyEvent.VK_LEFT,  v -> player2.setLeft(v));
        player2.setKeyBinding(KeyEvent.VK_RIGHT, v -> player2.setRight(v));
        player2.setKeyBinding(KeyEvent.VK_M,     v -> player2.setFiring(v));
        player2.setKeyBinding(KeyEvent.VK_J,     v -> player2.setSkill1(v));
        player2.setKeyBinding(KeyEvent.VK_K,     v -> player2.setSkill2(v));
        player2.setKeyBinding(KeyEvent.VK_L,     v -> player2.setSkill3(v));
    }

    @Override
    public void update(double dt) {
        switch (state) {
            case MENU:
                menuScreen.update(dt);
                if (menuScreen.isStartPressed()) {
                    difficulty = menuScreen.getSelectedDifficulty();
                    state = GameState.PLAYING;
                    AudioManager.stop(MENU_BGM);
                    AudioManager.playBgm(BATTLE_BGM);
                }
                break;
            case PLAYING:
                updatePlaying(dt);
                break;
            case PAUSED:
                pauseMenu.update(dt);
                break;
            case VICTORY:
                victoryScreen.update(dt);
                break;
            case GAME_OVER:
                // 等待 ENTER
                break;
        }
    }

    private void updatePlaying(double dt) {
        // —— 在处理玩家之前，先决定导弹能否发射 ——
        boolean anyEnemy1 = enemies1.stream().anyMatch(EnemyType1::isAlive);
        boolean anyEnemy2 = enemies2.stream().anyMatch(EnemyType2::isAlive);
        boolean anyBoss   = boss != null && boss.isAlive();
        Player.setMissilesEnabled(anyEnemy1 || anyEnemy2 || anyBoss);

        // —— 只对存活的玩家执行更新与投射物收集 ——
        if (!player1.isDead()) {
            player1.update(dt, difficulty);
            collectPlayerProjectiles(player1);
        }
        if (!player2.isDead()) {
            player2.update(dt, difficulty);
            collectPlayerProjectiles(player2);
        }

        // —— 敌机1 刷新与更新 ——
        spawnTimer1.update(dt);
        if (spawnTimer1.isExpired()) {
            spawnTimer1.start();
            enemies1.add(new EnemyType1(difficulty, width(), height()));
        }
        enemies1.forEach(e -> e.update(dt, player1, player2));
        enemies1.removeIf(e -> !e.isAlive());

        // —— 敌机2 刷新与更新 ——
        spawnTimer2.update(dt);
        if (spawnTimer2.isExpired()) {
            spawnTimer2.start();
            enemies2.add(new EnemyType2(difficulty, width(), height()));
        }
        for (EnemyType2 e : enemies2) {
            collectEnemy2Projectiles(e);
            e.update(dt, Arrays.asList(player1, player2));
        }
        enemies2.removeIf(e -> !e.isAlive());

        // —— 小行星刷新与更新 ——
        spawnTimerAst.update(dt);
        if (spawnTimerAst.isExpired()) {
            spawnTimerAst.start();
            asteroids.add(new Asteroid(difficulty, width(), height()));
        }
        asteroids.forEach(a -> a.update(dt));
        asteroids.removeIf(Asteroid::isConsumed);

        // —— Boss 逻辑 ——
        if (!bossSpawned && score >= 200) {
            bossSpawned = true;
            boss = new BossEnemy(difficulty, width(), height());
            AudioManager.stop(BATTLE_BGM);
            AudioManager.playBgm(BOSS_BGM);
        }
        if (bossSpawned && boss.isAlive()) {
            collectBossProjectiles();
            boss.update(dt, player1, player2, enemies1);
        }

        // —— 投射物更新 ——
        projectiles.forEach(p -> p.update(dt));

        // —— 碰撞检测 ——
        handleCollisions();

        // —— 清理过期投射物 ——
        projectiles.removeIf(Projectile::isExpired);

        // —— 更新爆炸效果 ——
        explosions.forEach(ex -> ex.update(dt));
        explosions.removeIf(Explosion::isFinished);

        // —— 玩家死亡触发一次性爆炸 ——
        if (player1.isDead() && !player1Exploded) {
            explosions.add(new Explosion(player1.getX(), player1.getY()));
            player1Exploded = true;
        }
        if (player2.isDead() && !player2Exploded) {
            explosions.add(new Explosion(player2.getX(), player2.getY()));
            player2Exploded = true;
        }

        // —— 胜利/失败判定 ——
        if (bossSpawned && !boss.isAlive()) {
            // Boss 最后一击爆炸
            explosions.add(new Explosion(
                    boss.getX() + boss.getWidth() / 2.0,
                    boss.getY() + boss.getHeight() / 2.0
            ));
            state = GameState.VICTORY;
            AudioManager.stop(BOSS_BGM);
            AudioManager.playEffect(SFX_VICTORY);
            victoryScreen = new VictoryScreen(width(), height(), score);
        }
        if (player1.isDead() && player2.isDead()) {
            AudioManager.stop(BATTLE_BGM);
            state = GameState.GAME_OVER;
            return;
        }

        // —— HUD 更新 ——
        hud.update(player1, player2, score, boss);
    }

    @Override
    public void paintComponent() {
        // 1) 清空画布
        clearBackground(width(), height());

        switch (state) {
            case MENU:
                // 由 MenuScreen 负责绘制自身背景和选项
                menuScreen.render(mGraphics);
                break;

            case PLAYING:
                // 在游戏内渲染全局背景
                if (background != null) {
                    drawImage(background, 0, 0, width(), height());
                }
                renderPlaying();
                break;

            case PAUSED:
                renderPlaying();  // 保持场景不动
                pauseMenu.render(mGraphics);
                break;
            case VICTORY:
            case GAME_OVER:
                // 其他状态也要先画背景
                if (background != null) {
                    drawImage(background, 0, 0, width(), height());
                }
                if (state == GameState.PAUSED) {
                    pauseMenu.render(mGraphics);
                } else if (state == GameState.VICTORY) {
                    victoryScreen.render(mGraphics);
                } else {
                    // GAME_OVER，用明亮黄色 + 黑色描边
                    String title = "GAME OVER!";
                    String hint  = "Press Enter to Restart";

                    // 标题
                    Font titleFont = new Font("Arial", Font.BOLD, 60);
                    mGraphics.setFont(titleFont);
                    FontMetrics fmTitle = mGraphics.getFontMetrics();
                    int tx = (width() - fmTitle.stringWidth(title)) / 2;
                    int ty = height() / 2;

                    // 四向黑色描边
                    mGraphics.setColor(Color.BLACK);
                    mGraphics.drawString(title, tx - 2, ty - 2);
                    mGraphics.drawString(title, tx + 2, ty - 2);
                    mGraphics.drawString(title, tx - 2, ty + 2);
                    mGraphics.drawString(title, tx + 2, ty + 2);

                    // 黄色主字
                    mGraphics.setColor(Color.YELLOW);
                    mGraphics.drawString(title, tx, ty);

                    // 提示文字
                    Font hintFont = new Font("Arial", Font.BOLD, 30);
                    mGraphics.setFont(hintFont);
                    FontMetrics fmHint = mGraphics.getFontMetrics();
                    int hx = (width() - fmHint.stringWidth(hint)) / 2;
                    int hy = ty + 80;

                    // 描边
                    mGraphics.setColor(Color.BLACK);
                    mGraphics.drawString(hint, hx - 1, hy - 1);
                    mGraphics.drawString(hint, hx + 1, hy - 1);
                    mGraphics.drawString(hint, hx - 1, hy + 1);
                    mGraphics.drawString(hint, hx + 1, hy + 1);

                    // 主色
                    mGraphics.setColor(Color.YELLOW);
                    mGraphics.drawString(hint, hx, hy);
                }
                break;
        }
    }



    private void renderPlaying() {
        if (!player1.isDead()) player1.render(mGraphics);
        if (!player2.isDead()) player2.render(mGraphics);
        enemies1.forEach(e -> e.render(mGraphics));
        enemies2.forEach(e -> e.render(mGraphics));
        asteroids.forEach(a -> a.render(mGraphics));
        if (bossSpawned) boss.render(mGraphics);
        projectiles.forEach(p -> p.render(mGraphics));
        explosions.forEach(ex -> ex.render(mGraphics));
        hud.render(mGraphics);
    }
    private void resetGame() {
        // 停掉任何正在播放的音效
        AudioManager.stop(BATTLE_BGM);
        AudioManager.stop(BOSS_BGM);

        // 重新初始化玩家
        resetPlayers();

        // 清空所有敌人、弹道、爆炸效果
        enemies1.clear();
        enemies2.clear();
        asteroids.clear();
        projectiles.clear();
        explosions.clear();

        // 重置 Boss 相关
        boss = null;
        bossSpawned = false;

        // 重置计时器
        spawnTimer1 = new Timer(5.0);
        spawnTimer2 = new Timer(5.0);
        spawnTimerAst = new Timer(3.0);
        spawnTimer1.start();
        spawnTimer2.start();
        spawnTimerAst.start();

        // 重置分数
        score = 0;

        // 重置菜单状态
        menuScreen.reset();  // 需要在 MenuScreen 中实现 reset(): 将 startPressed 设为 false，selected 复位为默认
    }

    // In core/ThunderJet.java

    @Override
    public void keyPressed(KeyEvent e) {
        int c = e.getKeyCode();

        // 切换暂停状态
        if (c == KeyEvent.VK_P) {
            if (state == GameState.PLAYING) {
                state = GameState.PAUSED;
                AudioManager.stop(BATTLE_BGM);
                AudioManager.stop(BOSS_BGM);
            } else if (state == GameState.PAUSED) {
                state = GameState.PLAYING;
                if (bossSpawned && boss != null && boss.isAlive()) {
                    AudioManager.playBgm(BOSS_BGM);
                } else {
                    AudioManager.playBgm(BATTLE_BGM);
                }
            }
            return;
        }

        // 游戏胜利或失败后按 Enter 返回菜单
        // 游戏胜利或失败后按 Enter 返回菜单
        if ((state == GameState.GAME_OVER || state == GameState.VICTORY) && c == KeyEvent.VK_ENTER) {
            state = GameState.MENU;
            menuScreen.reset();
            justReturnedToMenu = true; // 避免立即进入游戏
            AudioManager.stop(BATTLE_BGM);
            AudioManager.stop(BOSS_BGM);
            AudioManager.stopCurrentEffect(); // ⬅ 在此添加，用于关闭胜利音效
            AudioManager.playBgm(MENU_BGM);
            return;
        }


        // 主菜单处理
        if (state == GameState.MENU) {
            if (justReturnedToMenu && c == KeyEvent.VK_ENTER) {
                // 首次回到菜单不响应 Enter
                justReturnedToMenu = false;
                return;
            }
            menuScreen.onKeyPressed(c);
            if (c == KeyEvent.VK_ENTER && menuScreen.isStartPressed()) {
                resetGame(); // 游戏在此时才真正重启
                difficulty = menuScreen.getSelectedDifficulty();
                state = GameState.PLAYING;
                AudioManager.stop(MENU_BGM);
                AudioManager.playBgm(BATTLE_BGM);
            }
            return;
        }

        // 游戏中处理玩家键位
        if (state == GameState.PLAYING) {
            boolean anyEnemy = enemies1.stream().anyMatch(EnemyType1::isAlive)
                    || enemies2.stream().anyMatch(EnemyType2::isAlive)
                    || (boss != null && boss.isAlive());

            if ((c == KeyEvent.VK_E || c == KeyEvent.VK_K) && !anyEnemy) return;

            if (!player1.isDead()) player1.onKeyPressed(c);
            if (!player2.isDead()) player2.onKeyPressed(c);
        }
    }


    @Override
    public void keyReleased(KeyEvent e) {
        int c = e.getKeyCode();
        // 只有存活的玩家才接收松键，否则会在死亡后依旧保留按下状态
        if (!player1.isDead()) player1.onKeyReleased(c);
        if (!player2.isDead()) player2.onKeyReleased(c);
        // 菜单状态也要处理释放，防止菜单按键卡住
        if (state == GameState.MENU) {
            menuScreen.onKeyReleased(c);
        }
    }


    // 辅助方法

    /**
     * 收集并初始化玩家投射物：
     *  - 设置归属
     *  - 对于追踪导弹，在有可追踪目标时注入目标列表，否则丢弃
     */
    /**
     * 收集并初始化玩家投射物：
     *  - 设置归属
     *  - 对于追踪导弹，注入目标列表（即使列表为空，导弹也会直线飞行）
     */
    private void collectPlayerProjectiles(Player p) {
        // 1) 只调用一次 collectProjectiles()，并保留结果
        List<Projectile> newMissiles = p.collectProjectiles();

        // 2) 遍历这份新列表，做归属标记 + HomingMissile 专属处理
        for (Projectile pr : newMissiles) {
            pr.setOwner(p);  // 标记归属

            if (pr instanceof HomingMissile hm) {
                // 注入三个目标列表
                hm.setTargets1(enemies1);
                hm.setTargets2(enemies2);
                hm.setBoss(boss);

                // 如果此时场上没有任何目标，直接过期并跳过加入
                boolean hasTarget = (boss != null && boss.isAlive())
                        || enemies1.stream().anyMatch(EnemyType1::isAlive)
                        || enemies2.stream().anyMatch(EnemyType2::isAlive);
                if (!hasTarget) {
                    hm.expire();
                    continue;
                }
            }

            // 3) 只有未过期的才加入主列表
            if (!pr.isExpired()) {
                projectiles.add(pr);
            }
        }
    }

    private void collectEnemy2Projectiles(EnemyType2 e) {
        projectiles.addAll(e.collectProjectiles());
    }
    private void collectBossProjectiles() {
        projectiles.addAll(boss.collectProjectiles());
    }
    private void handleCollisions() {
        // --- 1) EnemyType2 与玩家直接碰撞 ---
        for (EnemyType2 e : enemies2) {
            if (!e.isAlive()) continue;
            if (e.collides(player1.getX(), player1.getY(),
                    player1.getWidth(), player1.getHeight())) {
                player1.takeDamage((int)(2 * difficulty.getDamageMultiplier()));
                e.takeDamage(Double.MAX_VALUE);
                explosions.add(new Explosion(
                        e.getX() + e.getWidth()/2.0,
                        e.getY() + e.getHeight()/2.0
                ));
                AudioManager.playEffect(SFX_EXPLODE);
            }
            if (e.collides(player2.getX(), player2.getY(),
                    player2.getWidth(), player2.getHeight())) {
                player2.takeDamage((int)(2 * difficulty.getDamageMultiplier()));
                e.takeDamage(Double.MAX_VALUE);
                explosions.add(new Explosion(
                        e.getX() + e.getWidth()/2.0,
                        e.getY() + e.getHeight()/2.0
                ));
                AudioManager.playEffect(SFX_EXPLODE);
            }
        }

        // --- 2) EnemyType1 与玩家直接碰撞 ---
        for (EnemyType1 e : enemies1) {
            if (!e.isAlive()) continue;
            if (e.collides(player1.getX(), player1.getY(),
                    player1.getWidth(), player1.getHeight())) {
                player1.takeDamage(e.getCollisionDamage());
                e.takeDamage(Double.MAX_VALUE);
                explosions.add(new Explosion(
                        e.getX() + e.getWidth()/2.0,
                        e.getY() + e.getHeight()/2.0
                ));
                AudioManager.playEffect(SFX_EXPLODE);
            }
            if (e.collides(player2.getX(), player2.getY(),
                    player2.getWidth(), player2.getHeight())) {
                player2.takeDamage(e.getCollisionDamage());
                e.takeDamage(Double.MAX_VALUE);
                explosions.add(new Explosion(
                        e.getX() + e.getWidth()/2.0,
                        e.getY() + e.getHeight()/2.0
                ));
                AudioManager.playEffect(SFX_EXPLODE);
            }
        }

        // --- 3) 所有非玩家投射物撞击玩家 ---
        for (Projectile p : projectiles) {
            Object ownerObj = p.getOwner();
            // 跳过玩家自身发射的子弹
            if (ownerObj instanceof Player) continue;

            // 检查碰撞
            boolean hit1 = p.checkCollision(
                    player1.getX(), player1.getY(),
                    player1.getWidth(), player1.getHeight()
            );
            boolean hit2 = p.checkCollision(
                    player2.getX(), player2.getY(),
                    player2.getWidth(), player2.getHeight()
            );

            // —— 3.1 Boss 二技能：Beam ——
            if (p instanceof Beam) {
                int dmg = switch (difficulty) {
                    case EASY   -> 20;
                    case MEDIUM -> 40;
                    case HARD   -> 60;
                };
                if (hit1) player1.takeDamage(dmg);
                if (hit2) player2.takeDamage(dmg);
                if (hit1 || hit2) {
                    p.expire();
                    // 在命中点生成爆炸
                    double ex = hit1 ? player1.getX() : player2.getX();
                    double ey = hit1 ? player1.getY() : player2.getY();
                    explosions.add(new Explosion(ex, ey));
                    AudioManager.playEffect(SFX_EXPLODE);
                }
            }
            // —— 3.2 Boss 一技能：Orb ——
            else if (p.getClass().getSimpleName().equals("Orb")) {
                if (hit1) {
                    player1.takeDamage((int)p.getDamage());
                    p.expire();
                    explosions.add(new Explosion(player1.getX(), player1.getY()));
                    AudioManager.playEffect(SFX_EXPLODE);
                } else if (hit2) {
                    player2.takeDamage((int)p.getDamage());
                    p.expire();
                    explosions.add(new Explosion(player2.getX(), player2.getY()));
                    AudioManager.playEffect(SFX_EXPLODE);
                }
            }
            // —— 3.3 其他敌方子弹（EnemyType2 发射的 LaserShot 等）——
            else {
                if (hit1) {
                    player1.takeDamage((int)p.getDamage());
                    p.expire();
                    explosions.add(new Explosion(player1.getX(), player1.getY()));
                    AudioManager.playEffect(SFX_EXPLODE);
                } else if (hit2) {
                    player2.takeDamage((int)p.getDamage());
                    p.expire();
                    explosions.add(new Explosion(player2.getX(), player2.getY()));
                    AudioManager.playEffect(SFX_EXPLODE);
                }
            }
        }

        // --- 玩家子弹击中 EnemyType1 ---
        for (EnemyType1 e : enemies1) {
            for (Projectile p : projectiles) {
                if (p.getOwner() != null
                        && (p.getOwner() == player1 || p.getOwner() == player2)) {
                    if (p.checkCollision(e.getX(), e.getY(), e.getWidth(), e.getHeight())) {
                        e.takeDamage(p.getDamage());
                        p.expire();
                        if (!e.isAlive()) {
                            score += e.getScoreValue();
                            explosions.add(new Explosion(
                                    e.getX() + e.getWidth() / 2.0,
                                    e.getY() + e.getHeight() / 2.0
                            ));
                            AudioManager.playEffect(SFX_EXPLODE);
                        }
                    }
                }
            }
        }

        // --- 玩家子弹击中 EnemyType2 ---
        for (EnemyType2 e : enemies2) {
            for (Projectile p : projectiles) {
                if (p.getOwner() != null
                        && (p.getOwner() == player1 || p.getOwner() == player2)) {
                    if (p.checkCollision(e.getX(), e.getY(), e.getWidth(), e.getHeight())) {
                        e.takeDamage(p.getDamage());
                        p.expire();
                        if (!e.isAlive()) {
                            score += e.getScoreValue();
                            explosions.add(new Explosion(
                                    e.getX() + e.getWidth() / 2.0,
                                    e.getY() + e.getHeight() / 2.0
                            ));
                            AudioManager.playEffect(SFX_EXPLODE);
                        }
                    }
                }
            }
        }

        // --- 玩家子弹击中小行星 ---
        for (Asteroid a : asteroids) {
            for (Projectile p : projectiles) {
                Object owner = p.getOwner();
                // 只有玩家子弹才处理
                if (!(owner instanceof Player)) continue;
                Player shooter = (Player) owner;

                if (p.checkCollision(a.getX(), a.getY(), a.getWidth(), a.getHeight())) {
                    a.consume();
                    p.expire();
                    score += a.getScoreValue();
                    explosions.add(new Explosion(
                            a.getX() + a.getWidth() / 2.0,
                            a.getY() + a.getHeight() / 2.0
                    ));
                    AudioManager.playEffect(SFX_EXPLODE);
                }
            }
        }


        // --- 小行星撞击玩家 ---
        for (Asteroid a : asteroids) {
            if (a.collides(player1.getX(), player1.getY(), player1.getWidth(), player1.getHeight())) {
                player1.takeDamage(a.getDamage());
                explosions.add(new Explosion(player1.getX(), player1.getY()));
                a.consume();
                AudioManager.playEffect(SFX_EXPLODE);
            }
            if (a.collides(player2.getX(), player2.getY(), player2.getWidth(), player2.getHeight())) {
                player2.takeDamage(a.getDamage());
                explosions.add(new Explosion(player2.getX(), player2.getY()));
                a.consume();
                AudioManager.playEffect(SFX_EXPLODE);
            }
        }

        // --- 玩家子弹击中 Boss ---
        if (bossSpawned && boss != null && boss.isAlive()) {
            for (Projectile p : projectiles) {
                if (p.getOwner() != null
                        && (p.getOwner() == player1 || p.getOwner() == player2)) {
                    if (p.checkCollision(boss.getX(), boss.getY(), boss.getWidth(), boss.getHeight())) {
                        boss.takeDamage(p.getDamage());
                        p.expire();
                        explosions.add(new Explosion(
                                boss.getX() + boss.getWidth() / 2.0,
                                boss.getY() + boss.getHeight() / 2.0
                        ));
                        AudioManager.playEffect(SFX_EXPLODE);
                    }
                }
            }
        }
    }

}