package core;

import javax.sound.sampled.*;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * 优化后的音频管理器：负责加载、播放和停止音效及背景音乐。
 * 支持音量控制、区分BGM与音效、避免多次创建同一剪辑。
 */
public class AudioManager {
    private static final Map<String, Clip> clipCache = new HashMap<>();
    private static Clip currentBgm;
    private static Clip currentEffect; // ⬅ 当前播放中的音效

    /**
     * 播放一次性音效（非循环）
     * @param path 音效文件路径
     */
    public static synchronized void playEffect(String path) {
        Clip clip = getClip(path);
        if (clip == null) return;
        clip.stop();
        clip.setFramePosition(0);
        clip.start();
        currentEffect = clip; // ⬅ 记录当前音效
    }

    /**
     * 停止当前播放中的一次性音效（如胜利音效）
     */
    public static synchronized void stopCurrentEffect() {
        if (currentEffect != null && currentEffect.isRunning()) {
            currentEffect.stop();
            currentEffect = null;
        }
    }

    /**
     * 播放循环背景音乐
     * @param path 背景音乐文件路径
     */
    public static synchronized void playBgm(String path) {
        if (currentBgm != null && currentBgm.isRunning()) {
            String key = findKeyByClip(currentBgm);
            if (key != null && key.equals(path)) return; // 同一BGM已在播放
            currentBgm.stop();
        }
        Clip clip = getClip(path);
        if (clip == null) return;
        clip.setFramePosition(0);
        clip.loop(Clip.LOOP_CONTINUOUSLY);
        currentBgm = clip;
    }

    /**
     * 停止指定背景音乐或音效
     * @param path 文件路径
     */
    public static synchronized void stop(String path) {
        Clip clip = clipCache.get(path);
        if (clip != null && clip.isRunning()) {
            clip.stop();
            if (clip == currentBgm) currentBgm = null;
        }
    }

    /**
     * 停止所有正在播放的剪辑
     */
    public static synchronized void stopAll() {
        for (Clip clip : clipCache.values()) {
            if (clip.isRunning()) clip.stop();
        }
        currentBgm = null;
        currentEffect = null;
    }

    /**
     * 设置背景音乐音量（-80.0f 最低，6.0f 最高）
     */
    public static void setBgmVolume(float dB) {
        setVolume(currentBgm, dB);
    }

    /**
     * 设置指定音效音量
     */
    public static void setEffectVolume(String path, float dB) {
        setVolume(getClip(path), dB);
    }

    // ----------------- 私有方法 -----------------

    private static synchronized Clip getClip(String path) {
        try {
            if (!clipCache.containsKey(path)) {
                File file = new File(path);
                AudioInputStream ais = AudioSystem.getAudioInputStream(file);
                Clip clip = AudioSystem.getClip();
                clip.open(ais);
                clipCache.put(path, clip);
            }
            return clipCache.get(path);
        } catch (Exception e) {
            System.err.println("AudioManager加载失败: " + path + " - " + e.getMessage());
            return null;
        }
    }

    private static void setVolume(Clip clip, float dB) {
        if (clip == null) return;
        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl vol = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            dB = Math.max(vol.getMinimum(), Math.min(vol.getMaximum(), dB));
            vol.setValue(dB);
        }
    }

    private static String findKeyByClip(Clip clip) {
        for (Map.Entry<String, Clip> entry : clipCache.entrySet()) {
            if (entry.getValue() == clip) return entry.getKey();
        }
        return null;
    }
}
