package io.qzz.iie.client.appearance;

import io.qzz.iie.ItemsTweaks;
import io.qzz.iie.cape.OfficialCape;
import io.qzz.iie.network.ApplyCapePayload;
import io.qzz.iie.network.ApplySkinPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.PlayerSkinTextureDownloader;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.text.Text;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/** Loads an official skin with Minecraft's own skin cache and applies it locally. */
public final class ClientSkinOverride {
    private static final long SKIN_LOOKUP_TIMEOUT_SECONDS = 45;
    private static final Identifier LOCAL_SKIN_TEXTURE_ID = Identifier.of(ItemsTweaks.MOD_ID, "dynamic/local_skin");
    private static final Identifier LOCAL_CAPE_TEXTURE_ID = Identifier.of(ItemsTweaks.MOD_ID, "dynamic/local_cape");

    private static SkinTextures activeSkin;
    private static AssetInfo.TextureAsset activeCape;

    private ClientSkinOverride() {
    }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(ApplySkinPayload.ID, (payload, context) ->
                context.client().execute(() -> loadSkin(payload.playerName()))
        );
        ClientPlayNetworking.registerGlobalReceiver(ApplyCapePayload.ID, (payload, context) ->
                context.client().execute(() -> OfficialCape.byId(payload.capeId())
                        .ifPresentOrElse(ClientSkinOverride::loadCape,
                                () -> sendMessage(context.client(), "未知的官方披风：" + payload.capeId())))
        );
    }

    public static SkinTextures getActiveSkin() {
        return activeSkin;
    }

    /** Combines the original player appearance with this mod's local skin and cape overrides. */
    public static SkinTextures applyOverrides(SkinTextures originalSkin) {
        SkinTextures skin = activeSkin != null ? activeSkin : originalSkin;
        if (activeCape == null) {
            return skin;
        }

        return new SkinTextures(skin.body(), activeCape, skin.elytra(), skin.model(), skin.secure());
    }

    /**
     * Loads a local skin on client startup. Use skin.png for the wide model or
     * skin_slim.png for the slim model in run/items-tweaks/skins/.
     */
    public static void loadLocalSkin() {
        MinecraftClient client = MinecraftClient.getInstance();
        Path skinsDirectory = client.runDirectory.toPath().resolve(ItemsTweaks.MOD_ID).resolve("skins");

        try {
            Files.createDirectories(skinsDirectory);
        } catch (IOException exception) {
            ItemsTweaks.LOGGER.warn("无法创建本地皮肤目录：{}", skinsDirectory, exception);
            return;
        }

        Path slimSkin = skinsDirectory.resolve("skin_slim.png");
        Path wideSkin = skinsDirectory.resolve("skin.png");
        Path skinPath = Files.isRegularFile(slimSkin) ? slimSkin : wideSkin;
        PlayerSkinType skinType = skinPath.equals(slimSkin) ? PlayerSkinType.SLIM : PlayerSkinType.WIDE;

        if (!Files.isRegularFile(skinPath)) {
            return;
        }

        try (InputStream input = Files.newInputStream(skinPath)) {
            NativeImage image = NativeImage.read(input);
            if (image.getWidth() != 64 || image.getHeight() != 64) {
                image.close();
                ItemsTweaks.LOGGER.warn("本地皮肤必须是 64x64 PNG：{}", skinPath);
                return;
            }

            client.getTextureManager().destroyTexture(LOCAL_SKIN_TEXTURE_ID);
            client.getTextureManager().registerTexture(
                    LOCAL_SKIN_TEXTURE_ID,
                    new NativeImageBackedTexture(() -> "Items Tweaks local skin", image)
            );
            activeSkin = new SkinTextures(textureAsset(LOCAL_SKIN_TEXTURE_ID), null, null, skinType, true);
            ItemsTweaks.LOGGER.info("已加载本地玩家皮肤：{}", skinPath);
        } catch (IOException | RuntimeException exception) {
            ItemsTweaks.LOGGER.warn("无法加载本地皮肤：{}", skinPath, exception);
        }
    }

    private static void loadSkin(String playerName) {
        MinecraftClient client = MinecraftClient.getInstance();
        sendMessage(client, "正在获取 " + playerName + " 的正版皮肤…");
        // Timeout the dependent future only; timing out the cache-owned future would
        // cache an artificial failure and prevent a later successful lookup.
        client.getPlayerSkinCache().getFuture(ProfileComponent.ofDynamic(playerName)).copy()
                .orTimeout(SKIN_LOOKUP_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .whenComplete((result, error) -> client.execute(() -> {
                    if (error != null) {
                        sendMessage(client, "获取正版皮肤超时或失败：" + playerName);
                        return;
                    }

                    applyLoadedSkin(client, playerName, result);
                }));
    }

    private static void loadCape(OfficialCape cape) {
        MinecraftClient client = MinecraftClient.getInstance();
        Path capeCacheDirectory = client.runDirectory.toPath()
                .resolve(ItemsTweaks.MOD_ID)
                .resolve("capes")
                .resolve("cache");

        try {
            Files.createDirectories(capeCacheDirectory);
        } catch (IOException exception) {
            ItemsTweaks.LOGGER.warn("无法创建披风缓存目录：{}", capeCacheDirectory, exception);
            sendMessage(client, "无法创建本地披风缓存目录");
            return;
        }

        sendMessage(client, "正在加载官方披风：" + cape.displayName());
        new PlayerSkinTextureDownloader(
                client.getNetworkProxy(),
                client.getTextureManager(),
                client::execute
        ).downloadAndRegisterTexture(
                        LOCAL_CAPE_TEXTURE_ID,
                        capeCacheDirectory.resolve(cape.id() + ".png"),
                        cape.textureUrl(),
                        false
                )
                .whenComplete((ignored, error) -> client.execute(() -> {
                    if (error != null) {
                        ItemsTweaks.LOGGER.warn("无法下载官方披风：{}", cape.id(), error);
                        sendMessage(client, "加载官方披风失败：" + cape.displayName());
                        return;
                    }

                    activeCape = textureAsset(LOCAL_CAPE_TEXTURE_ID);
                    sendMessage(client, "已在本地应用官方披风：" + cape.displayName());
                }));
    }

    private static void applyLoadedSkin(
            MinecraftClient client,
            String playerName,
            Optional<net.minecraft.client.texture.PlayerSkinCache.Entry> result
    ) {
        if (result.isEmpty()) {
            sendMessage(client, "无法获取正版玩家皮肤：" + playerName);
            return;
        }

        activeSkin = result.get().getTextures();
        sendMessage(client, "已在本地应用 " + playerName + " 的皮肤");
    }

    private static void sendMessage(MinecraftClient client, String message) {
        if (client.player != null) {
            client.player.sendMessage(Text.literal(message), false);
        }
    }

    private static AssetInfo.TextureAsset textureAsset(Identifier textureId) {
        return new AssetInfo.TextureAsset() {
            @Override
            public Identifier id() {
                return textureId;
            }

            @Override
            public Identifier texturePath() {
                return textureId;
            }
        };
    }
}
