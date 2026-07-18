package io.qzz.iie.client.gui;

/**
 * 以窗口比例保存面板中心点，分辨率或 GUI 缩放改变后仍保持相同的相对位置。
 */
public final class GuiPosition {
    private static double centerX = 0.5D;
    private static double centerY = 0.45D;

    private GuiPosition() {
    }

    static int left(int screenWidth, int panelWidth) {
        return clamp((int) Math.round(centerX * screenWidth - panelWidth / 2.0D), 0, Math.max(0, screenWidth - panelWidth));
    }

    static int top(int screenHeight, int panelHeight) {
        return clamp((int) Math.round(centerY * screenHeight - panelHeight / 2.0D), 30, Math.max(30, screenHeight - panelHeight));
    }

    static void moveTo(int left, int top, int screenWidth, int screenHeight, int panelWidth, int panelHeight) {
        int clampedLeft = clamp(left, 0, Math.max(0, screenWidth - panelWidth));
        int clampedTop = clamp(top, 30, Math.max(30, screenHeight - panelHeight));
        centerX = (clampedLeft + panelWidth / 2.0D) / Math.max(1, screenWidth);
        centerY = (clampedTop + panelHeight / 2.0D) / Math.max(1, screenHeight);
    }

    public static double getCenterX() {
        return centerX;
    }

    public static double getCenterY() {
        return centerY;
    }

    public static void setCenter(double x, double y) {
        centerX = clamp(x, 0.0D, 1.0D);
        centerY = clamp(y, 0.0D, 1.0D);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(value, max));
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(value, max));
    }
}
