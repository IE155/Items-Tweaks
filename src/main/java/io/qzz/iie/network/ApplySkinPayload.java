package io.qzz.iie.network;

import io.qzz.iie.ItemsTweaks;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Sends a requested official player name from the server command to one client. */
public record ApplySkinPayload(String playerName) implements CustomPayload {
    public static final CustomPayload.Id<ApplySkinPayload> ID = new CustomPayload.Id<>(
            Identifier.of(ItemsTweaks.MOD_ID, "apply_skin")
    );
    public static final PacketCodec<RegistryByteBuf, ApplySkinPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING,
            ApplySkinPayload::playerName,
            ApplySkinPayload::new
    );

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
