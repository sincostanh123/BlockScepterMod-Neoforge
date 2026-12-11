package com.blockscepter.network.payloads;

import com.blockscepter.BlockScepter;
import net.minecraft.world.item.Item;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ScepterSubFuncExePayload(String id) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ScepterSubFuncExePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID, "scepter_sub_function_execute"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ScepterSubFuncExePayload> STREAM_CODEC = StreamCodec.<RegistryFriendlyByteBuf, ScepterSubFuncExePayload>of(
            (buf, payload) -> payload.write(buf),
            ScepterSubFuncExePayload::new
    );

    private void write(RegistryFriendlyByteBuf buf) {
        buf.writeUtf(id);
    }

    public ScepterSubFuncExePayload(RegistryFriendlyByteBuf buf) {
        this(buf.readUtf());
    }

    public ScepterSubFuncExePayload(Item item) {
        this(item.toString());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
