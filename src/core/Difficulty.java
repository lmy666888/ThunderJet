package core;

/**
 * 游戏难度枚举：提供不同模式下参数权重
 */
public enum Difficulty {
    EASY(1.0, 1.0, 1.0),   // 简单模式：1x 速度, 1x 血量, 1x 伤害
    MEDIUM(1.5, 1.5, 1.5), // 中等模式：1.5x
    HARD(2.0, 2.0, 2.0);   // 困难模式：2x

    private final double speedMultiplier;
    private final double healthMultiplier;
    private final double damageMultiplier;

    Difficulty(double speedMultiplier, double healthMultiplier, double damageMultiplier) {
        this.speedMultiplier = speedMultiplier;
        this.healthMultiplier = healthMultiplier;
        this.damageMultiplier = damageMultiplier;
    }

    /**
     * 敌机及投射物移动速度倍率
     */
    public double getSpeedMultiplier() {
        return speedMultiplier;
    }

    /**
     * 敌机及玩家最大血量倍率
     */
    public double getHealthMultiplier() {
        return healthMultiplier;
    }

    /**
     * 攻击伤害倍率
     */
    public double getDamageMultiplier() {
        return damageMultiplier;
    }

    /**
     * 根据模式调整基础值
     * @param base 基础数值
     * @return 调整后数值
     */
    public double scale(double base) {
        return base * damageMultiplier;
    }

    @Override
    public String toString() {
        switch(this) {
            case EASY: return "简单";
            case MEDIUM: return "中等";
            case HARD: return "困难";
            default: return super.toString();
        }
    }
}
