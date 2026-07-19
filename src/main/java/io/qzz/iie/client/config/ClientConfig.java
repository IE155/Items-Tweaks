package io.qzz.iie.client.config;

import io.qzz.iie.ItemsTweaks;
import io.qzz.iie.client.gui.GuiPosition;
import io.qzz.iie.client.render.FireballLandingRenderer;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** 客户端视觉功能与 GUI 状态的本地持久化配置。 */
public final class ClientConfig {
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("items-tweaks-client.properties");
    private static boolean loaded;

    private ClientConfig() {
    }

    public static void load() {
        loaded = false;
        Properties properties = new Properties();
        if (Files.isRegularFile(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
                properties.load(reader);
            } catch (IOException exception) {
                ItemsTweaks.LOGGER.warn("无法读取客户端配置 {}，将使用默认设置", CONFIG_PATH, exception);
            }
        }

        ClientVisualFeatures.setFullBrightEnabled(readBoolean(properties, "full_bright.enabled", false));
        ClientVisualFeatures.setNoRenderEnabled(readBoolean(properties, "no_render.enabled", false));
        ClientVisualFeatures.setHideTotemAnimation(readBoolean(properties, "no_render.hide_totem_animation", true));
        ClientVisualFeatures.setHideTotemParticles(readBoolean(properties, "no_render.hide_totem_particles", true));
        ClientVisualFeatures.setHideExplosionParticles(readBoolean(properties, "no_render.hide_explosion_particles", true));
        ClientVisualFeatures.setHideDarknessEffect(readBoolean(properties, "no_render.hide_darkness_effect", true));
        ClientVisualFeatures.setHideFirstPersonFire(readBoolean(properties, "no_render.hide_first_person_fire", true));
        FireballLandingRenderer.setSmallFireballPreviewEnabled(readBoolean(properties, "render.blaze_fireball_preview", true));
        FireballLandingRenderer.setGhastFireballPreviewEnabled(readBoolean(properties, "render.ghast_fireball_preview", true));
        GuiPosition.setCenter(
                readDouble(properties, "gui.center_x", 0.5D),
                readDouble(properties, "gui.center_y", 0.45D)
        );
        loaded = true;
        save();
    }

    public static void save() {
        if (!loaded) {
            return;
        }

        Properties properties = new Properties();
        properties.setProperty("full_bright.enabled", String.valueOf(ClientVisualFeatures.isFullBrightEnabled()));
        properties.setProperty("no_render.enabled", String.valueOf(ClientVisualFeatures.isNoRenderEnabled()));
        properties.setProperty("no_render.hide_totem_animation", String.valueOf(ClientVisualFeatures.isHideTotemAnimationEnabled()));
        properties.setProperty("no_render.hide_totem_particles", String.valueOf(ClientVisualFeatures.isHideTotemParticlesEnabled()));
        properties.setProperty("no_render.hide_explosion_particles", String.valueOf(ClientVisualFeatures.isHideExplosionParticlesEnabled()));
        properties.setProperty("no_render.hide_darkness_effect", String.valueOf(ClientVisualFeatures.isHideDarknessEffectEnabled()));
        properties.setProperty("no_render.hide_first_person_fire", String.valueOf(ClientVisualFeatures.isHideFirstPersonFireEnabled()));
        properties.setProperty("render.blaze_fireball_preview", String.valueOf(FireballLandingRenderer.isSmallFireballPreviewEnabled()));
        properties.setProperty("render.ghast_fireball_preview", String.valueOf(FireballLandingRenderer.isGhastFireballPreviewEnabled()));
        properties.setProperty("gui.center_x", String.valueOf(GuiPosition.getCenterX()));
        properties.setProperty("gui.center_y", String.valueOf(GuiPosition.getCenterY()));

        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH, StandardCharsets.UTF_8)) {
                properties.store(writer, "Items Tweaks client settings");
            }
        } catch (IOException exception) {
            ItemsTweaks.LOGGER.warn("无法保存客户端配置 {}", CONFIG_PATH, exception);
        }
    }

    private static boolean readBoolean(Properties properties, String key, boolean fallback) {
        return Boolean.parseBoolean(properties.getProperty(key, String.valueOf(fallback)));
    }

    private static double readDouble(Properties properties, String key, double fallback) {
        try {
            return Double.parseDouble(properties.getProperty(key, String.valueOf(fallback)));
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }
}
