package io.qzz.iie.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.qzz.iie.cape.OfficialCape;
import io.qzz.iie.events.test.TestSwordEvent;
import io.qzz.iie.network.ApplyCapePayload;
import io.qzz.iie.network.ApplySkinPayload;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/** Registers server commands for Items Tweaks. */
public final class ItemsTweaksCommand {
    private static final int MAX_SCOPE_RADIUS = 128;

    private ItemsTweaksCommand() {
    }

    public static void register() {
        PayloadTypeRegistry.playS2C().register(ApplyCapePayload.ID, ApplyCapePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ApplySkinPayload.ID, ApplySkinPayload.CODEC);
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
                CommandManager.literal("itw")
                        .executes(context -> showCurrentScope(context.getSource()))
                        .then(CommandManager.literal("skin")
                                .then(CommandManager.argument("official_player_id", StringArgumentType.word())
                                        .executes(context -> applySkin(
                                                context.getSource(),
                                                StringArgumentType.getString(context, "official_player_id")
                                        ))))
                        .then(CommandManager.literal("cape")
                                .then(CommandManager.argument("official_cape", StringArgumentType.word())
                                        .suggests((context, builder) -> CommandSource.suggestMatching(OfficialCape.ids(), builder))
                                        .executes(context -> applyCape(
                                                context.getSource(),
                                                StringArgumentType.getString(context, "official_cape")
                                        ))))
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

    private static int applySkin(net.minecraft.server.command.ServerCommandSource source, String playerName)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        ServerPlayNetworking.send(player, new ApplySkinPayload(playerName));
        source.sendFeedback(() -> Text.literal("正在向客户端请求 " + playerName + " 的正版皮肤"), false);
        return 1;
    }

    private static int applyCape(net.minecraft.server.command.ServerCommandSource source, String capeId)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        OfficialCape cape = OfficialCape.byId(capeId).orElse(null);
        if (cape == null) {
            source.sendError(Text.literal("未知的官方披风：" + capeId));
            return 0;
        }

        ServerPlayerEntity player = source.getPlayerOrThrow();
        ServerPlayNetworking.send(player, new ApplyCapePayload(cape.id()));
        source.sendFeedback(() -> Text.literal("正在向客户端加载官方披风：" + cape.displayName()), false);
        return 1;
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
