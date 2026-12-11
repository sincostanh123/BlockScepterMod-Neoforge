package com.blockscepter.network.payloads;

import com.blockscepter.BlockScepter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record BlessedPlayerAddPayload(long durationTick) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<BlessedPlayerAddPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID, "blessed_player_add"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BlessedPlayerAddPayload> STREAM_CODEC = StreamCodec.<RegistryFriendlyByteBuf, BlessedPlayerAddPayload>of(
            (buf, payload) -> payload.write(buf),
            BlessedPlayerAddPayload::new
    );

    public BlessedPlayerAddPayload(RegistryFriendlyByteBuf buf) {
        this(buf.readLong());
    }

    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeLong(durationTick);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
