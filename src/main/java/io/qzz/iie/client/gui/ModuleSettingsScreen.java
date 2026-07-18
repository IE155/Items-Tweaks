package io.qzz.iie.client.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * 单个模块的设置页；No Render 在这里提供各个渲染拦截项的独立开关。
 */
final class ModuleSettingsScreen extends Screen {
    private final HackVisionScreen parent;
    private final GuiModule module;

    ModuleSettingsScreen(HackVisionScreen parent, GuiModule module) {
        super(Text.literal(module.displayName() + " Settings"));
        this.parent = parent;
        this.module = module;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, GuiTheme.OVERLAY_COLOR);
        SettingsLayout layout = SettingsLayout.create(this.width, this.height, module.settings().length);

        context.fill(layout.left(), layout.top(), layout.left() + layout.width(), layout.top() + layout.height(), GuiTheme.COLUMN_COLOR);
        context.fill(layout.left(), layout.top(), layout.left() + layout.width(), layout.top() + layout.headerHeight(), GuiTheme.BLUE);
        context.drawTextWithShadow(this.textRenderer, Text.literal(module.displayName() + " / Settings"), layout.left() + layout.padding(), layout.top() + (layout.headerHeight() - 8) / 2, GuiTheme.WHITE);

        renderToggle(context, layout, 0, "Enabled", module.isEnabled(), mouseX, mouseY);
        ModuleSetting[] settings = module.settings();
        for (int index = 0; index < settings.length; index++) {
            ModuleSetting setting = settings[index];
            renderToggle(context, layout, index + 1, setting.displayName(), setting.isEnabled(), mouseX, mouseY);
        }

        context.drawTextWithShadow(this.textRenderer, Text.literal("ESC: back"), layout.left() + layout.padding(), layout.top() + layout.height() - layout.padding() - 8, GuiTheme.MUTED);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return super.mouseClicked(click, doubled);
        }

        SettingsLayout layout = SettingsLayout.create(this.width, this.height, module.settings().length);
        int row = layout.getRowAt(click.x(), click.y());
        if (row == 0) {
            module.toggle();
            return true;
        }

        ModuleSetting[] settings = module.settings();
        if (row > 0 && row <= settings.length) {
            settings[row - 1].toggle();
            return true;
        }

        return super.mouseClicked(click, doubled);
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(parent);
    }

    private void renderToggle(
            DrawContext context,
            SettingsLayout layout,
            int index,
            String name,
            boolean enabled,
            int mouseX,
            int mouseY
    ) {
        int rowTop = layout.rowTop(index);
        boolean hovered = layout.contains(mouseX, mouseY, layout.left() + layout.padding(), rowTop, layout.width() - layout.padding() * 2, layout.rowHeight() - 2);
        context.fill(
                layout.left() + layout.padding(),
                rowTop,
                layout.left() + layout.width() - layout.padding(),
                rowTop + layout.rowHeight() - 2,
                enabled || hovered ? GuiTheme.BLUE : GuiTheme.ROW_COLOR
        );
        context.drawTextWithShadow(this.textRenderer, Text.literal(name + ": " + (enabled ? "ON" : "OFF")), layout.left() + layout.padding() * 2, rowTop + (layout.rowHeight() - 8) / 2, GuiTheme.WHITE);
    }

    private record SettingsLayout(int left, int top, int width, int height, int headerHeight, int rowHeight, int padding, int contentRows) {
        static SettingsLayout create(int screenWidth, int screenHeight, int settingCount) {
            float scale = Math.max(0.72F, Math.min(1.25F, Math.min(screenWidth / 760.0F, screenHeight / 520.0F)));
            int width = GuiTheme.scaled(scale, 310);
            int headerHeight = GuiTheme.scaled(scale, 24);
            int rowHeight = GuiTheme.scaled(scale, 24);
            int padding = GuiTheme.scaled(scale, 8);
            int contentRows = settingCount + 1;
            int height = headerHeight + padding * 4 + contentRows * rowHeight;
            return new SettingsLayout((screenWidth - width) / 2, (screenHeight - height) / 2, width, height, headerHeight, rowHeight, padding, contentRows);
        }

        int rowTop(int index) {
            return top + headerHeight + padding + index * rowHeight;
        }

        int getRowAt(double mouseX, double mouseY) {
            for (int index = 0; index < contentRows; index++) {
                if (contains(mouseX, mouseY, left + padding, rowTop(index), width - padding * 2, rowHeight - 2)) {
                    return index;
                }
            }
            return -1;
        }

        boolean contains(double mouseX, double mouseY, int x, int y, int width, int height) {
            return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
        }
    }
}
