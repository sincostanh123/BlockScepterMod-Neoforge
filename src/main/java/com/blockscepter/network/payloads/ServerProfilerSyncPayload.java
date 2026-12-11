package com.blockscepter.network.payloads;

import com.blockscepter.Util;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ServerProfilerSyncPayload(boolean isEnabled) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ServerProfilerSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Util.idOf("server_profiler_sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerProfilerSyncPayload> STREAM_CODEC = StreamCodec.<RegistryFriendlyByteBuf, ServerProfilerSyncPayload>of(
            (buf, payload) -> payload.write(buf),
            ServerProfilerSyncPayload::new
    );

    public ServerProfilerSyncPayload(RegistryFriendlyByteBuf buf) {
        this(buf.readBoolean());
    }

    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeBoolean(isEnabled);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
