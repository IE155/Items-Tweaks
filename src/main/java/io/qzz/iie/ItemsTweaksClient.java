package io.qzz.iie;

import io.qzz.iie.client.appearance.ClientSkinOverride;
import io.qzz.iie.client.config.ClientConfig;
import io.qzz.iie.client.input.TntThrowClient;
import io.qzz.iie.client.input.EnderEyeTetherClient;
import io.qzz.iie.client.render.FireballLandingRenderer;
import io.qzz.iie.client.gui.HackVisionScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class ItemsTweaksClient implements ClientModInitializer {
    private static KeyBinding openHackVisionKey;

    @Override
    public void onInitializeClient() {
        FireballLandingRenderer.register();
        TntThrowClient.register();
        EnderEyeTetherClient.register();
        ClientSkinOverride.register();
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> ClientSkinOverride.loadLocalSkin());
        ClientConfig.load();

        openHackVisionKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.items-tweaks.open_hack_vision",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of("items-tweaks", "hack_vision"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openHackVisionKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new HackVisionScreen());
                }
            }
        });
    }
}
