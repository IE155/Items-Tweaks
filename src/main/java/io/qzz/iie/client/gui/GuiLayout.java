package io.qzz.iie.client.gui;

import java.util.List;

record GuiLayout(
        int left,
        int top,
        int columnWidth,
        int columnGap,
        int headerHeight,
        int rowHeight,
        int padding,
        int panelWidth,
        int panelHeight
) {
    static GuiLayout create(int screenWidth, int screenHeight, List<ModuleCategory> categories) {
        float scale = Math.max(0.72F, Math.min(1.25F, Math.min(screenWidth / 760.0F, screenHeight / 520.0F)));
        int columnWidth = GuiTheme.scaled(scale, 190);
        int columnGap = GuiTheme.scaled(scale, 8);
        int headerHeight = GuiTheme.scaled(scale, 24);
        int rowHeight = GuiTheme.scaled(scale, 24);
        int padding = GuiTheme.scaled(scale, 6);
        int maxRows = categories.stream().mapToInt(category -> category.modules().size()).max().orElse(0);
        int panelWidth = categories.size() * columnWidth + Math.max(0, categories.size() - 1) * columnGap;
        int panelHeight = headerHeight + padding * 2 + maxRows * rowHeight;
        int left = GuiPosition.left(screenWidth, panelWidth);
        int top = GuiPosition.top(screenHeight, panelHeight);
        return new GuiLayout(left, top, columnWidth, columnGap, headerHeight, rowHeight, padding, panelWidth, panelHeight);
    }

    int columnLeft(int column) {
        return left + column * (columnWidth + columnGap);
    }

    int rowTop(int row) {
        return top + headerHeight + padding + row * rowHeight;
    }

    boolean containsPanel(double mouseX, double mouseY) {
        return contains(mouseX, mouseY, left, top - 28, panelWidth, panelHeight + 28);
    }

    boolean contains(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}
