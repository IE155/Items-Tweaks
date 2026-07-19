package io.qzz.iie.client.input;

import io.qzz.iie.network.ThrowTntPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.item.Items;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

/** 仅在左键空气时向服务端请求投掷 TNT。 */
public final class TntThrowClient {
    private static boolean leftMouseWasDown;

    private TntThrowClient() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean leftMouseDown = GLFW.glfwGetMouseButton(
                    client.getWindow().getHandle(),
                    GLFW.GLFW_MOUSE_BUTTON_LEFT
            ) == GLFW.GLFW_PRESS;

            if (leftMouseDown && !leftMouseWasDown
                    && client.player != null
                    && client.currentScreen == null
                    && !client.player.isSpectator()
                    && client.player.getMainHandStack().isOf(Items.TNT)
                    && client.crosshairTarget != null
                    && client.crosshairTarget.getType() == HitResult.Type.MISS
                    && ClientPlayNetworking.canSend(ThrowTntPayload.ID)) {
                ClientPlayNetworking.send(new ThrowTntPayload());
            }

            leftMouseWasDown = leftMouseDown;
        });
    }
}
