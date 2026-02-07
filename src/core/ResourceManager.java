// File: core/ResourceManager.java
package core;

import java.awt.Image;
import java.awt.Toolkit;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;

/**
 * 优化后的资源管理器：
 *  - 线程安全缓存（ConcurrentHashMap + computeIfAbsent）
 *  - 支持从文件系统和 classpath 双路径加载
 *  - 提供缩放版缓存
 *  - 可选调试日志（一次输出，避免重复打印）
 */
public class ResourceManager {
    private static final ConcurrentHashMap<String, Image> cache = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Boolean> missingLog = new ConcurrentHashMap<>();
    private static boolean debug = false;

    /** 打开或关闭调试日志（默认关闭） */
    public static void setDebug(boolean on) {
        debug = on;
    }

    /**
     * 加载并缓存图片（优先文件系统，其次 classpath）。
     * @param path 相对文件系统路径或 classpath 路径（以 / 开头）
     */
    public static Image getImage(String path) {
        return cache.computeIfAbsent(path, p -> {
            Image img = loadFromFile(p);
            if (img == null) img = loadFromClasspath(p);
            if (img == null) {
                logMissing(p);
            }
            return img;
        });
    }

    /**
     * 便利重载：加载并缩放
     * @param path    原始图片路径
     * @param width   目标宽度
     * @param height  目标高度
     */
    public static Image getImage(String path, int width, int height) {
        String key = path + "#" + width + "x" + height;
        return cache.computeIfAbsent(key, k -> {
            Image src = getImage(path);
            if (src == null) return null;
            return src.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        });
    }

    /**
     * 清除所有缓存（包括缩放版本）。
     */
    public static void clearCache() {
        cache.clear();
        missingLog.clear();
    }

    // ----------------- 私有辅助 -----------------

    private static Image loadFromFile(String path) {
        File file = new File(path);
        if (file.exists()) {
            try {
                if (debug) System.out.println("[ResourceManager] FS load: " + file.getAbsolutePath());
                return ImageIO.read(file);
            } catch (IOException e) {
                System.err.println("[ResourceManager] Failed FS load: "
                        + file.getAbsolutePath() + " - " + e.getMessage());
            }
        }
        return null;
    }

    private static Image loadFromClasspath(String path) {
        String resource = path.startsWith("/") ? path : "/" + path;
        try (InputStream is = ResourceManager.class.getResourceAsStream(resource)) {
            if (is != null) {
                if (debug) System.out.println("[ResourceManager] CP load: " + resource);
                return ImageIO.read(is);
            }
        } catch (IOException e) {
            System.err.println("[ResourceManager] Failed CP load: "
                    + resource + " - " + e.getMessage());
        }
        return null;
    }

    private static void logMissing(String path) {
        missingLog.computeIfAbsent(path, p -> {
            System.err.println("[ResourceManager] Missing resource: " + p);
            return true;
        });
    }
}
