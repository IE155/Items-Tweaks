package io.qzz.iie.client.input;

import io.qzz.iie.network.DetachEnderEyeTetherPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Sends a release request when the player double-presses their sneak key. */
public final class EnderEyeTetherClient {
    private static final long DOUBLE_PRESS_WINDOW_TICKS = 7L;
    private static long lastSneakPressTick = Long.MIN_VALUE;

    private EnderEyeTetherClient() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.currentScreen != null) {
                return;
            }

            while (client.options.sneakKey.wasPressed()) {
                long tick = client.player.age;
                if (tick - lastSneakPressTick <= DOUBLE_PRESS_WINDOW_TICKS
                        && ClientPlayNetworking.canSend(DetachEnderEyeTetherPayload.ID)) {
                    ClientPlayNetworking.send(new DetachEnderEyeTetherPayload());
                    lastSneakPressTick = Long.MIN_VALUE;
                } else {
                    lastSneakPressTick = tick;
                }
            }
        });
    }
}
