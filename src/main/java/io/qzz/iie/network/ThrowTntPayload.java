package io.qzz.iie.network;

import io.qzz.iie.ItemsTweaks;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** 客户端请求服务端投掷主手 TNT 的空数据包。 */
public record ThrowTntPayload() implements CustomPayload {
    public static final CustomPayload.Id<ThrowTntPayload> ID = new CustomPayload.Id<>(
            Identifier.of(ItemsTweaks.MOD_ID, "throw_tnt")
    );
    public static final PacketCodec<RegistryByteBuf, ThrowTntPayload> CODEC = PacketCodec.unit(new ThrowTntPayload());

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
