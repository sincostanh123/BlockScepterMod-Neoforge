package com.blockscepter.network.payloads;

import com.blockscepter.BlockScepter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record CreatorFuncExePayload(int slot) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CreatorFuncExePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID, "execute_function"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CreatorFuncExePayload> STREAM_CODEC = StreamCodec.<RegistryFriendlyByteBuf, CreatorFuncExePayload>of(
            (buf, payload) -> payload.write(buf),
            CreatorFuncExePayload::new
    );

    public CreatorFuncExePayload(RegistryFriendlyByteBuf buf) {
        this(buf.readInt());
    }

    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeInt(slot);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
