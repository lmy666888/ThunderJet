package core;

/**
 * 游戏状态机：菜单、进行中、暂停、胜利、失败
 * <p>
 * 提供了常用的状态判断与转换辅助方法，简化调用处的逻辑分支。
 */
public enum GameState {
    /** 主菜单界面 */
    MENU,
    /** 正在进行游戏 */
    PLAYING,
    /** 游戏已暂停 */
    PAUSED,
    /** 已取得胜利（通关） */
    VICTORY,
    /** 游戏失败（全灭） */
    GAME_OVER;

    /**
     * 是否处于可暂停状态（仅当正在 PLAYING 时可暂停）。
     */
    public boolean canPause() {
        return this == PLAYING;
    }

    /**
     * 是否处于可恢复状态（仅当已暂停时可恢复）。
     */
    public boolean canResume() {
        return this == PAUSED;
    }

    /**
     * 是否处于游戏进行中状态。
     */
    public boolean isRunning() {
        return this == PLAYING;
    }

    /**
     * 是否已结束，包括胜利或失败。
     */
    public boolean isFinished() {
        return this == VICTORY || this == GAME_OVER;
    }

    /**
     * 获取下一个逻辑状态：
     * MENU -> PLAYING
     * PLAYING -> PAUSED
     * PAUSED -> PLAYING
     * VICTORY/ GAME_OVER -> MENU
     */
    public GameState next() {
        switch (this) {
            case MENU:       return PLAYING;
            case PLAYING:    return PAUSED;
            case PAUSED:     return PLAYING;
            case VICTORY:
            case GAME_OVER:  return MENU;
            default:         return MENU;
        }
    }
}
