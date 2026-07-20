package io.qzz.iie.network;

import io.qzz.iie.ItemsTweaks;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Client request to release the active ender-eye fishing rod tether. */
public record DetachEnderEyeTetherPayload() implements CustomPayload {
    public static final CustomPayload.Id<DetachEnderEyeTetherPayload> ID = new CustomPayload.Id<>(
            Identifier.of(ItemsTweaks.MOD_ID, "detach_ender_eye_tether")
    );
    public static final PacketCodec<RegistryByteBuf, DetachEnderEyeTetherPayload> CODEC = PacketCodec.unit(
            new DetachEnderEyeTetherPayload()
    );

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
