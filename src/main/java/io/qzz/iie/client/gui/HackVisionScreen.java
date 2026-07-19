package io.qzz.iie.client.gui;

import io.qzz.iie.client.config.ClientConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * 以分类列展示客户端功能的模块菜单。
 */
public final class HackVisionScreen extends Screen {
    private static final List<ModuleCategory> CATEGORIES = List.of(
            new ModuleCategory("Render", List.of(GuiModule.BLAZE_FIREBALL, GuiModule.GHAST_FIREBALL)),
            new ModuleCategory("Vision", List.of(GuiModule.FULL_BRIGHT)),
            new ModuleCategory("No Render", List.of(GuiModule.NO_RENDER))
    );

    private boolean rightButtonHeld;
    private boolean dragging;
    private GuiModule rightClickedModule;
    private double pressX;
    private double pressY;
    private double grabOffsetX;
    private double grabOffsetY;

    public HackVisionScreen() {
        super(Text.literal("Items Tweaks"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, GuiTheme.OVERLAY_COLOR);

        GuiLayout layout = GuiLayout.create(this.width, this.height, CATEGORIES);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Items Tweaks / Modules"), layout.left(), layout.top() - 22, GuiTheme.WHITE);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Left click: toggle   Right click: settings   Hold right mouse and drag: move"), layout.left(), layout.top() - 10, GuiTheme.MUTED);

        for (int index = 0; index < CATEGORIES.size(); index++) {
            renderCategory(context, layout, CATEGORIES.get(index), index, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        GuiLayout layout = GuiLayout.create(this.width, this.height, CATEGORIES);
        GuiModule module = getModuleAt(layout, click.x(), click.y());

        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT && module != null) {
            module.toggle();
            return true;
        }

        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT && layout.containsPanel(click.x(), click.y())) {
            rightButtonHeld = true;
            dragging = false;
            rightClickedModule = module;
            pressX = click.x();
            pressY = click.y();
            grabOffsetX = click.x() - layout.left();
            grabOffsetY = click.y() - layout.top();
            return true;
        }

        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (!rightButtonHeld || click.button() != GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            return super.mouseDragged(click, offsetX, offsetY);
        }

        if (!dragging && Math.hypot(click.x() - pressX, click.y() - pressY) >= 3.0D) {
            dragging = true;
        }

        if (dragging) {
            GuiLayout layout = GuiLayout.create(this.width, this.height, CATEGORIES);
            GuiPosition.moveTo(
                    (int) Math.round(click.x() - grabOffsetX),
                    (int) Math.round(click.y() - grabOffsetY),
                    this.width,
                    this.height,
                    layout.panelWidth(),
                    layout.panelHeight()
            );
        }
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (click.button() != GLFW.GLFW_MOUSE_BUTTON_RIGHT || !rightButtonHeld) {
            return super.mouseReleased(click);
        }

        boolean openSettings = !dragging && rightClickedModule != null;
        GuiModule module = rightClickedModule;
        rightButtonHeld = false;
        dragging = false;
        rightClickedModule = null;

        if (openSettings) {
            MinecraftClient.getInstance().setScreen(new ModuleSettingsScreen(this, module));
        }
        if (!openSettings) {
            ClientConfig.save();
        }
        return true;
    }

    private void renderCategory(
            DrawContext context,
            GuiLayout layout,
            ModuleCategory category,
            int categoryIndex,
            int mouseX,
            int mouseY
    ) {
        int left = layout.columnLeft(categoryIndex);
        context.fill(left, layout.top(), left + layout.columnWidth(), layout.top() + layout.panelHeight(), GuiTheme.COLUMN_COLOR);
        context.fill(left, layout.top(), left + layout.columnWidth(), layout.top() + layout.headerHeight(), GuiTheme.BLUE);
        context.drawTextWithShadow(this.textRenderer, Text.literal(category.name()), left + layout.padding() + 2, layout.top() + (layout.headerHeight() - 8) / 2, GuiTheme.WHITE);

        for (int index = 0; index < category.modules().size(); index++) {
            GuiModule module = category.modules().get(index);
            int rowTop = layout.rowTop(index);
            int rowLeft = left + layout.padding();
            int rowWidth = layout.columnWidth() - layout.padding() * 2;
            boolean hovered = layout.contains(mouseX, mouseY, rowLeft, rowTop, rowWidth, layout.rowHeight() - 2);
            context.fill(rowLeft, rowTop, rowLeft + rowWidth, rowTop + layout.rowHeight() - 2, module.isEnabled() || hovered ? GuiTheme.BLUE : GuiTheme.ROW_COLOR);
            context.drawTextWithShadow(this.textRenderer, Text.literal(module.displayName()), rowLeft + layout.padding() + 1, rowTop + (layout.rowHeight() - 8) / 2, GuiTheme.WHITE);
        }
    }

    private GuiModule getModuleAt(GuiLayout layout, double mouseX, double mouseY) {
        for (int categoryIndex = 0; categoryIndex < CATEGORIES.size(); categoryIndex++) {
            ModuleCategory category = CATEGORIES.get(categoryIndex);
            int left = layout.columnLeft(categoryIndex) + layout.padding();
            int rowWidth = layout.columnWidth() - layout.padding() * 2;

            for (int moduleIndex = 0; moduleIndex < category.modules().size(); moduleIndex++) {
                if (layout.contains(mouseX, mouseY, left, layout.rowTop(moduleIndex), rowWidth, layout.rowHeight() - 2)) {
                    return category.modules().get(moduleIndex);
                }
            }
        }
        return null;
    }
}
