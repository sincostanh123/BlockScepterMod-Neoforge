package com.blockscepter.network.payloads;

import com.blockscepter.BlockScepter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record CreatorStateSyncPayload(boolean activate) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CreatorStateSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID, "sync_hud_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CreatorStateSyncPayload> STREAM_CODEC = StreamCodec.<RegistryFriendlyByteBuf, CreatorStateSyncPayload>of(
            (buf, payload) -> payload.write(buf),
            CreatorStateSyncPayload::new
    );

    public CreatorStateSyncPayload(RegistryFriendlyByteBuf buf) {
        this(buf.readBoolean());
    }

    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeBoolean(activate);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
