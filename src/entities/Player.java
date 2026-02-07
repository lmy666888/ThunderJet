package entities;

import core.Difficulty;
import core.CollisionDetector;
import core.ResourceManager;
import core.AudioManager;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.event.KeyEvent;
import java.util.*;
import java.util.function.Consumer;

/**
 * 玩家飞机，(x,y) 表示精灵中心，带有移动时显示的尾焰特效
 */
public class Player {
    public static final double MAX_HEALTH = 100;
    private static boolean MISSILES_ENABLED = true;
    public static void setMissilesEnabled(boolean enabled) {
        MISSILES_ENABLED = enabled;
    }

    // 技能音效路径
    private static final String SFX_MISSILE = "resources/audio/missile.wav";
    private static final String SFX_HEAL    = "resources/audio/heal.wav";
    private static final String SFX_SPREAD  = "resources/audio/spread.wav";

    // —— 可配置常量 ——
    private static final double BASE_MOVE_SPEED = 200;
    private static final double FIRE_CD    = 0.2;
    private static final double SPREAD_CD  = 5;
    private static final double MISSILE_CD = 6;
    private static final double HEAL_CD    = 10;
    private static final int    SPRITE_W   = 64;
    private static final int    SPRITE_H   = 64;
    private static final int    FLAME_W    = 32;
    private static final int    FLAME_H    = 32;
    private static final int    LASER_SIZE = 16; // 激光贴图大小

    private enum Skill { FIRE, SPREAD, MISSILE, HEAL }

    private double x, y;
    private double health = MAX_HEALTH;
    private final int screenW, screenH;
    private final Image sprite, flame;

    private final double[] cooldowns = { FIRE_CD, SPREAD_CD, MISSILE_CD, HEAL_CD };
    private final double[] timers    = new double[Skill.values().length];

    private boolean up, down, left, right;
    private boolean firing, skill1, skill2, skill3;
    private boolean moving = false;

    private final List<Projectile> newProjectiles = new ArrayList<>();
    private final Map<Integer, Consumer<Boolean>> keyBindings = new HashMap<>();

    public Player(double startX, double startY, Image sprite, Image flame,
                  int screenW, int screenH) {
        this.x = startX;
        this.y = startY;
        this.sprite = sprite;
        this.flame  = flame;
        this.screenW = screenW;
        this.screenH = screenH;
    }

    public void setKeyBinding(int key, Consumer<Boolean> action) {
        keyBindings.put(key, action);
    }

    public void setUp(boolean v)     { up    = v; }
    public void setDown(boolean v)   { down  = v; }
    public void setLeft(boolean v)   { left  = v; }
    public void setRight(boolean v)  { right = v; }
    public void setFiring(boolean v) { firing= v; }
    public void setSkill1(boolean v) { skill1= v; }
    public void setSkill2(boolean v) { skill2= v; }
    public void setSkill3(boolean v) { skill3= v; }

    public void update(double dt, Difficulty diff) {
        // —— 移动逻辑 ——
        double dx = (left ? -1 : 0) + (right ? 1 : 0);
        double dy = (up   ? -1 : 0) + (down  ? 1 : 0);
        double len = Math.hypot(dx, dy);
        if (len > 1e-6) {
            moving = true;
            double speed = BASE_MOVE_SPEED * diff.getSpeedMultiplier();
            x += dx/len * speed * dt;
            y += dy/len * speed * dt;
        } else {
            moving = false;
        }
        // 限制在窗口内
        double halfW = SPRITE_W/2.0, halfH = SPRITE_H/2.0;
        x = clamp(x, halfW, screenW - halfW);
        y = clamp(y, halfH, screenH - halfH);

        // 冷却计时
        for (int i = 0; i < timers.length; i++) {
            timers[i] = Math.max(0, timers[i] - dt);
        }

        // 普通射击
        if (firing && timers[Skill.FIRE.ordinal()] <= 0) {
            timers[Skill.FIRE.ordinal()] = cooldowns[Skill.FIRE.ordinal()];
            fire(diff);
        }
        // 扇形射击
        if (skill1 && timers[Skill.SPREAD.ordinal()] <= 0) {
            timers[Skill.SPREAD.ordinal()] = cooldowns[Skill.SPREAD.ordinal()];
            spread(diff);
            // 播放扇形射击音效
            AudioManager.playEffect(SFX_SPREAD);
        }
        // 自动追踪导弹
        if (skill2 && timers[Skill.MISSILE.ordinal()] <= 0) {
            timers[Skill.MISSILE.ordinal()] = cooldowns[Skill.MISSILE.ordinal()];
            missile(diff);
            // 播放导弹音效
            AudioManager.playEffect(SFX_MISSILE);
        }
        // 治疗
        if (skill3 && timers[Skill.HEAL.ordinal()] <= 0) {
            timers[Skill.HEAL.ordinal()] = cooldowns[Skill.HEAL.ordinal()];
            heal();
            // 播放治疗音效
            AudioManager.playEffect(SFX_HEAL);
        }
    }

    private void fire(Difficulty diff) {
        double startX = x - LASER_SIZE/2.0;
        double startY = y - SPRITE_H/2.0 - LASER_SIZE;
        LaserShot shot = new LaserShot(
                startX, startY,
                0, 400,
                diff, LaserShot.Type.NORMAL,
                screenW, screenH
        );
        shot.setOwner(this);
        newProjectiles.add(shot);
    }

    private void spread(Difficulty diff) {
        int[] angs = {-40, -20, 0, 20, 40};
        for (int a : angs) {
            double startX = x - LASER_SIZE/2.0;
            double startY = y - SPRITE_H/2.0 - LASER_SIZE;
            LaserShot shot = new LaserShot(
                    startX, startY,
                    a, 300,
                    diff, LaserShot.Type.SPREAD,
                    screenW, screenH
            );
            shot.setOwner(this);
            newProjectiles.add(shot);
        }
    }

    private void missile(Difficulty diff) {
        HomingMissile m = new HomingMissile(
                x, y - SPRITE_H/2.0, diff, screenW, screenH
        );
        m.setOwner(this);
        newProjectiles.add(m);
    }

    private void heal() {
        health = Math.min(MAX_HEALTH, health * 1.1);
    }

    public void render(Graphics2D g) {
        if (moving && flame != null) {
            int fx = (int)(x - FLAME_W/2.0);
            int fy = (int)(y + SPRITE_H/2.0 - FLAME_H/2.0);
            g.drawImage(flame, fx, fy, FLAME_W, FLAME_H, null);
        }
        if (sprite != null) {
            int px = (int)(x - SPRITE_W/2.0);
            int py = (int)(y - SPRITE_H/2.0);
            g.drawImage(sprite, px, py, SPRITE_W, SPRITE_H, null);
        }
    }

    public void onKeyPressed(int key) {
        keyBindings.getOrDefault(key, b->{ }).accept(true);
    }
    public void onKeyReleased(int key) {
        keyBindings.getOrDefault(key, b->{ }).accept(false);
    }

    public boolean isDead() { return health <= 0; }
    public void takeDamage(double d) { health -= d; }

    public List<Projectile> collectProjectiles() {
        List<Projectile> out = new ArrayList<>(newProjectiles);
        newProjectiles.clear();
        return out;
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(v, max));
    }

    public double getX()      { return x; }
    public double getY()      { return y; }
    public double getWidth()  { return SPRITE_W; }
    public double getHeight() { return SPRITE_H; }
    public double getHealth() { return health; }
    public double getMaxHealth(){ return MAX_HEALTH; }
}