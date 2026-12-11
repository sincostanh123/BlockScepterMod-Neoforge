package com.blockscepter.network.payloads;

import com.blockscepter.BlockScepter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record BlessedPlayerRemovePayload() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<BlessedPlayerRemovePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID, "blessed_player_remove"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BlessedPlayerRemovePayload> STREAM_CODEC = StreamCodec.<RegistryFriendlyByteBuf, BlessedPlayerRemovePayload>of(
            (buf, payload) -> payload.write(buf),
            buf -> new BlessedPlayerRemovePayload()
    );

    public void write(RegistryFriendlyByteBuf buf) {
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
