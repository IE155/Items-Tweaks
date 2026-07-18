package io.qzz.iie.client.gui;

final class GuiTheme {
    static final int OVERLAY_COLOR = 0xB0101216;
    static final int COLUMN_COLOR = 0xE826292F;
    static final int ROW_COLOR = 0xFF30343B;
    static final int BLUE = 0xFF159CFF;
    static final int WHITE = 0xFFFFFFFF;
    static final int MUTED = 0xFFB8C0CB;

    private GuiTheme() {
    }

    static int scaled(float scale, int value) {
        return Math.max(1, Math.round(value * scale));
    }
}
