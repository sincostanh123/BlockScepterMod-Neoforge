package com.blockscepter.network.payloads;

import com.blockscepter.BlockScepter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record CreatorFlightSyncPayload(boolean isFlying) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CreatorFlightSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID, "sync_flight_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CreatorFlightSyncPayload> STREAM_CODEC = StreamCodec.<RegistryFriendlyByteBuf, CreatorFlightSyncPayload>of(
            (buf, payload) -> payload.write(buf),
            CreatorFlightSyncPayload::new
    );

    public CreatorFlightSyncPayload(RegistryFriendlyByteBuf buf) {
        this(buf.readBoolean());
    }

    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeBoolean(isFlying);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
