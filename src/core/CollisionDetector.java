package core;

/**
 * 碰撞检测工具类：基于原生算术比较的 AABB、圆-矩形和圆-圆碰撞检测，
 * 避免任何临时对象分配，性能友好。
 */
public final class CollisionDetector {
    private CollisionDetector() {}  // 禁止实例化

    /**
     * AABB 矩形相交检测
     *
     * @param x1 第一个矩形左上角 X
     * @param y1 第一个矩形左上角 Y
     * @param w1 第一个矩形宽度
     * @param h1 第一个矩形高度
     * @param x2 第二个矩形左上角 X
     * @param y2 第二个矩形左上角 Y
     * @param w2 第二个矩形宽度
     * @param h2 第二个矩形高度
     * @return 如果相交返回 true，否则 false
     */
    public static boolean intersects(
            double x1, double y1, double w1, double h1,
            double x2, double y2, double w2, double h2) {
        return x1 < x2 + w2
                && x1 + w1 > x2
                && y1 < y2 + h2
                && y1 + h1 > y2;
    }

    /**
     * 圆形与矩形相交检测
     *
     * @param cx 圆心 X
     * @param cy 圆心 Y
     * @param radius 圆半径
     * @param rx 矩形左上角 X
     * @param ry 矩形左上角 Y
     * @param rw 矩形宽度
     * @param rh 矩形高度
     * @return 如果圆与矩形相交返回 true
     */
    public static boolean circleIntersectsRect(
            double cx, double cy, double radius,
            double rx, double ry, double rw, double rh) {

        // 找到圆心到矩形边界的最近点
        double nearestX = cx < rx ? rx : (cx > rx + rw ? rx + rw : cx);
        double nearestY = cy < ry ? ry : (cy > ry + rh ? ry + rh : cy);

        // 计算距离平方并与半径平方比较
        double dx = cx - nearestX;
        double dy = cy - nearestY;
        return dx * dx + dy * dy <= radius * radius;
    }

    /**
     * 圆形与圆形相交检测
     *
     * @param x1 第一个圆心 X
     * @param y1 第一个圆心 Y
     * @param r1 第一个圆半径
     * @param x2 第二个圆心 X
     * @param y2 第二个圆心 Y
     * @param r2 第二个圆半径
     * @return 如果两圆相交返回 true
     */
    public static boolean circleIntersectsCircle(
            double x1, double y1, double r1,
            double x2, double y2, double r2) {

        double dx = x2 - x1;
        double dy = y2 - y1;
        double combined = r1 + r2;
        return dx * dx + dy * dy <= combined * combined;
    }

    /**
     * 两点间距离平方（避免开方）
     *
     * @param x1 第一点 X
     * @param y1 第一点 Y
     * @param x2 第二点 X
     * @param y2 第二点 Y
     * @return 平方距离
     */
    public static double distanceSq(double x1, double y1, double x2, double y2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        return dx * dx + dy * dy;
    }

    /**
     * 两点间欧氏距离
     *
     * @param x1 第一点 X
     * @param y1 第一点 Y
     * @param x2 第二点 X
     * @param y2 第二点 Y
     * @return 距离
     */
    public static double distance(double x1, double y1, double x2, double y2) {
        return Math.sqrt(distanceSq(x1, y1, x2, y2));
    }
}
