package io.qzz.iie.network;

import io.qzz.iie.ItemsTweaks;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Sends the selected official cape from the command server to one client. */
public record ApplyCapePayload(String capeId) implements CustomPayload {
    public static final CustomPayload.Id<ApplyCapePayload> ID = new CustomPayload.Id<>(
            Identifier.of(ItemsTweaks.MOD_ID, "apply_cape")
    );
    public static final PacketCodec<RegistryByteBuf, ApplyCapePayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING,
            ApplyCapePayload::capeId,
            ApplyCapePayload::new
    );

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
