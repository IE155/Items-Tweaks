package io.qzz.iie.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import io.qzz.iie.events.TestSwordEvent;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;

/** Registers server commands for Items Tweaks. */
public final class ItemsTweaksCommand {
    private static final int MAX_SCOPE_RADIUS = 128;

    private ItemsTweaksCommand() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
                CommandManager.literal("itw")
                        .executes(context -> showCurrentScope(context.getSource()))
                        .then(CommandManager.literal("testsword")
                                .executes(context -> showCurrentScope(context.getSource()))
                                .then(CommandManager.literal("scope")
                                        .then(CommandManager.argument(
                                                        "horizontal_radius",
                                                        IntegerArgumentType.integer(0, MAX_SCOPE_RADIUS)
                                                )
                                                .then(CommandManager.argument(
                                                                "vertical_radius",
                                                                IntegerArgumentType.integer(0, MAX_SCOPE_RADIUS)
                                                        )
                                                        .executes(context -> setTestSwordScope(
                                                                context.getSource(),
                                                                IntegerArgumentType.getInteger(context, "horizontal_radius"),
                                                                IntegerArgumentType.getInteger(context, "vertical_radius")
                                                        ))))))
        ));
    }

    private static int setTestSwordScope(
            net.minecraft.server.command.ServerCommandSource source,
            int horizontalRadius,
            int verticalRadius
    ) {
        TestSwordEvent.setClearScope(horizontalRadius, verticalRadius);
        source.sendFeedback(
                () -> Text.literal("测试之剑清除范围已设置为：水平 " + horizontalRadius + " 格，垂直 " + verticalRadius + " 格"),
                false
        );
        return 1;
    }

    private static int showCurrentScope(net.minecraft.server.command.ServerCommandSource source) {
        source.sendFeedback(
                () -> Text.literal(
                        "测试之剑当前清除范围：水平 " + TestSwordEvent.getHorizontalRadius()
                                + " 格，垂直 " + TestSwordEvent.getVerticalRadius()
                                + " 格。用法：/itw testsword scope <horizontal_radius> <vertical_radius>"
                ),
                false
        );
        return 1;
    }
}
