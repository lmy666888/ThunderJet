package ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import core.Difficulty;
import core.ResourceManager;

/**
 * 菜单界面：选择难度并开始游戏，支持呼吸高亮与鼠标操作，带自定义背景
 * 背景动态缩放以铺满整个屏幕
 */
public class MenuScreen implements MouseListener, MouseMotionListener {
    private final Image rawBackground; // 原始背景图
    private final String[] options = {"Easy", "Medium", "Hard"};
    private int selected = 1; // 默认中等
    private boolean startPressed = false;
    private double blinkTimer = 0; // 呼吸高亮计时

    // 文本样式
    private static final Font OPTION_FONT = new Font("Arial", Font.PLAIN, 32);
    private static final Font HINT_FONT   = new Font("Arial", Font.PLAIN, 18);

    public MenuScreen(JComponent component) {
        // 加载原始背景，不在构造时缩放
        rawBackground = ResourceManager.getImage("resources/images/menu_bg.png");

        // 注册鼠标事件
        component.addMouseListener(this);
        component.addMouseMotionListener(this);
    }

    /**
     * 重置菜单状态（回到默认选项、重新开始等待）
     */
    public void reset() {
        selected = 1;
        startPressed = false;
        blinkTimer = 0;
    }

    /**
     * 每帧调用，dt 秒
     */
    public void update(double dt) {
        blinkTimer = (blinkTimer + dt) % 1.0; // 1 秒周期
    }

    /**
     * 渲染菜单，背景动态铺满
     */
    public void render(Graphics2D g) {
        // 获取当前可绘制区域尺寸
        Rectangle bounds = g.getClipBounds();
        int screenW = bounds.width;
        int screenH = bounds.height;

        // 背景
        if (rawBackground != null) {
            g.drawImage(rawBackground, 0, 0, screenW, screenH, null);
        } else {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, screenW, screenH);
        }

        // 选项
        g.setFont(OPTION_FONT);
        FontMetrics fmOpt = g.getFontMetrics();
        int baseY = screenH / 2;
        for (int i = 0; i < options.length; i++) {
            String text = options[i];
            int w = fmOpt.stringWidth(text);
            int h = fmOpt.getAscent();
            int x = (screenW - w) / 2;
            int y = baseY + i * 50;

            if (i == selected) {
                float alpha = 0.5f + 0.5f * (float) Math.sin(blinkTimer * Math.PI * 2);
                g.setColor(new Color(1f, 1f, 0f, alpha));
            } else {
                g.setColor(Color.WHITE);
            }
            g.drawString(text, x, y);
        }

        // 提示文字
        g.setFont(HINT_FONT);
        g.setColor(Color.LIGHT_GRAY);
        String hint = "Use \u2191/\u2193 or mouse to select, ENTER or click to start";
        FontMetrics fmHint = g.getFontMetrics();
        int hw = fmHint.stringWidth(hint);
        g.drawString(hint, (screenW - hw) / 2, screenH - 50);
    }

    public boolean isStartPressed() {
        return startPressed;
    }

    public Difficulty getSelectedDifficulty() {
        return Difficulty.values()[selected];
    }

    // 键盘导航
    public void onKeyPressed(int key) {
        switch (key) {
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_W:
                selected = (selected + options.length - 1) % options.length;
                break;
            case KeyEvent.VK_UP:
            case KeyEvent.VK_S:
                selected = (selected + 1) % options.length;
                break;
            case KeyEvent.VK_ENTER:
                startPressed = true;
                break;
        }
    }
    public void onKeyReleased(int key) {}

    // 鼠标移动：改变选中项
    @Override
    public void mouseMoved(MouseEvent e) {
        int mx = e.getX(), my = e.getY();
        FontMetrics fm = e.getComponent().getFontMetrics(OPTION_FONT);
        int screenW = e.getComponent().getWidth();
        int baseY = e.getComponent().getHeight() / 2;
        for (int i = 0; i < options.length; i++) {
            String text = options[i];
            int w = fm.stringWidth(text), h = fm.getAscent();
            int x = (screenW - w) / 2;
            int y = baseY + i * 50;
            if (mx >= x && mx <= x + w && my >= y - h && my <= y) {
                selected = i;
                break;
            }
        }
    }

    // 鼠标点击：选择并开始
    @Override
    public void mouseClicked(MouseEvent e) {
        int mx = e.getX(), my = e.getY();
        FontMetrics fm = e.getComponent().getFontMetrics(OPTION_FONT);
        int screenW = e.getComponent().getWidth();
        int baseY = e.getComponent().getHeight() / 2;
        for (int i = 0; i < options.length; i++) {
            String text = options[i];
            int w = fm.stringWidth(text), h = fm.getAscent();
            int x = (screenW - w) / 2;
            int y = baseY + i * 50;
            if (mx >= x && mx <= x + w && my >= y - h && my <= y) {
                selected = i;
                startPressed = true;
                break;
            }
        }
    }

    // 未使用的鼠标事件
    @Override public void mousePressed(MouseEvent e) {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
    @Override public void mouseDragged(MouseEvent e) {}
}