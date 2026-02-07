// File: entities/BossEnemy.java
package entities;

import core.Difficulty;
import core.CollisionDetector;
import core.ResourceManager;
import java.awt.Graphics2D;
import java.awt.Image;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import core.AudioManager;
/**
 * Boss 敌机：在屏幕上半部分随机漫游，
 * 技能1：径向光球（boss_skill1.png），血量<20% 时加快频率，造成 5/10/15 点伤害
 * 技能2：跟随激光（Beam），始终悬挂于 Boss 底部，击中玩家不再爆炸，
 *        按难度分别扣 20/40/60 点血
 */
public class BossEnemy {
    private static final int WIDTH  = 120;
    private static final int HEIGHT = 100;

    private final Difficulty diff;
    private final int screenWidth, screenHeight;
    private final Random rnd = new Random();

    private double x, y, targetX, targetY, speed;
    private double health, maxHealth;

    private double timerSkill1 = 0;
    private double cooldownSkill1;

    private Beam followBeam;
    private double timerBeam = 0;
    private double cooldownBeam = 1.0;

    private final Image sprite;
    private final Image orbSprite;
    private static final String SFX_BOSS_LASER = "resources/audio/boss_laser.wav";
    private static final String SFX_BEAM       = "resources/audio/beam.wav";

    private final List<Projectile> newProjectiles = new ArrayList<>();

    public BossEnemy(Difficulty diff, int screenWidth, int screenHeight) {
        this.diff = diff;
        this.screenWidth  = screenWidth;
        this.screenHeight = screenHeight;

        // 位置初始化
        this.x = (screenWidth - WIDTH) / 2.0;
        this.y = 20;
        pickNewTarget();

        // 属性
        this.maxHealth = 200 * diff.getHealthMultiplier();
        this.health    = maxHealth;
        this.speed     = 100 * diff.getSpeedMultiplier();

        // 技能1 冷却
        this.cooldownSkill1 = 6.0 / diff.getSpeedMultiplier();

        // 贴图
        this.sprite    = ResourceManager.getImage("resources/images/boss.png", WIDTH, HEIGHT);
        this.orbSprite = ResourceManager.getImage("resources/images/boss_skill1.png", 16, 16);

        spawnFollowBeam();
    }

    private void pickNewTarget() {
        targetX = rnd.nextDouble() * (screenWidth - WIDTH);
        targetY = rnd.nextDouble() * (screenHeight / 2.0 - HEIGHT) + 20;
    }

    private void spawnFollowBeam() {
        followBeam = new Beam(
                x + WIDTH/2.0,
                y + HEIGHT,
                screenHeight - (y + HEIGHT),
                diff
        );
        AudioManager.playEffect(SFX_BEAM);

    }

    public void update(double dt, Player p1, Player p2, List<EnemyType1> dummy) {
        // 漫游
        double dx = targetX - x, dy = targetY - y;
        double dist = Math.hypot(dx, dy);
        if (dist < speed * dt) pickNewTarget();
        else {
            x += dx / dist * speed * dt;
            y += dy / dist * speed * dt;
        }

        // 技能1：发射光球
        timerSkill1 += dt;
        double cd1 = (health < maxHealth * 0.2) ? cooldownSkill1/2 : cooldownSkill1;
        if (timerSkill1 >= cd1) {
            timerSkill1 -= cd1;
            spawnOrbs();
        }

        // 技能2：跟随激光
        if (followBeam != null && !followBeam.isExpired()) {
            followBeam.setOrigin(x + WIDTH/2.0, y + HEIGHT);
            newProjectiles.add(followBeam);
            followBeam.update(dt);
        } else {
            timerBeam += dt;
            if (timerBeam >= cooldownBeam) {
                timerBeam -= cooldownBeam;
                spawnFollowBeam();
            }
        }
    }

    public void render(Graphics2D g) {
        if (sprite != null) {
            g.drawImage(sprite, (int)x, (int)y, null);
        }
    }

    public List<Projectile> collectProjectiles() {
        List<Projectile> out = new ArrayList<>(newProjectiles);
        newProjectiles.clear();
        return out;
    }

    public void takeDamage(double dmg) { health -= dmg; }
    public boolean isAlive() { return health > 0; }

    public double getX()        { return x; }
    public double getY()        { return y; }
    public double getWidth()    { return WIDTH; }
    public double getHeight()   { return HEIGHT; }
    public double getHealth()   { return health; }
    public double getMaxHealth(){ return maxHealth; }

    // 技能1：发射 8 粒光球，伤害 5/10/15
    private void spawnOrbs() {
        AudioManager.playEffect(SFX_BOSS_LASER);

        int count = 8;
        double cx = x + WIDTH/2.0, cy = y + HEIGHT/2.0;
        double orbDmg = 5 * diff.getDamageMultiplier();
        for (int i = 0; i < count; i++) {
            double ang = 2 * Math.PI / count * i;
            double vx = Math.cos(ang) * 150 * diff.getSpeedMultiplier();
            double vy = Math.sin(ang) * 150 * diff.getSpeedMultiplier();
            Orb orb = new Orb(cx, cy, vx, vy, orbDmg, screenWidth, screenHeight, orbSprite);
            newProjectiles.add(orb);
        }
    }

    private static class Orb extends Projectile {
        private final double damage;
        private final Image img;
        private final double minX, minY, maxX, maxY;
        private boolean expired = false;

        public Orb(double x, double y, double vx, double vy,
                   double damage, int sw, int sh, Image img) {
            super(x, y, vx, vy);
            this.damage = damage;
            this.img    = img;
            this.minX = -16; this.minY = -16;
            this.maxX = sw + 16; this.maxY = sh + 16;
        }

        @Override
        public void update(double dt) {
            super.update(dt);
            if (x < minX || x > maxX || y < minY || y > maxY) {expired = true;}
        }
        @Override
        public void expire() {
            // 标记父类和自己的过期
            super.expire();
            expired = true;
        }

        @Override
        public boolean isExpired() {
            // 只要父类 expired 或 本地 expired 任何一个为真，就算过期
            return super.isExpired() || expired;
        }
        @Override
        public void render(Graphics2D g) {
            if (img != null) g.drawImage(img, (int)x-8, (int)y-8, null);
        }

        @Override
        public boolean checkCollision(double ox, double oy, double ow, double oh) {
            return CollisionDetector.intersects(x-8, y-8, 16, 16, ox, oy, ow, oh);
        }

        @Override public double getDamage()  { return damage; }

    }
}
