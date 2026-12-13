package com.blockscepter.network.payloads;


import com.blockscepter.BlockScepter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record LapisFuncParticlePayload(double x, double y, double z) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<LapisFuncParticlePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID, "lapis_func_particle"));
    public static final StreamCodec<RegistryFriendlyByteBuf, LapisFuncParticlePayload> STREAM_CODEC = StreamCodec.<RegistryFriendlyByteBuf, LapisFuncParticlePayload>of(
            (buf, payload) -> payload.write(buf),
            LapisFuncParticlePayload::new
    );

    public LapisFuncParticlePayload(RegistryFriendlyByteBuf buf) {
        this(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeDouble(x);
        buf.writeDouble(y);
        buf.writeDouble(z);
    }


    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
