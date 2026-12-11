package com.blockscepter.mixin;


import net.minecraft.world.level.levelgen.synth.PerlinNoise;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Farland 保留：原版 Yarn 的 OctavePerlinNoiseSampler.maintainPrecision
 * 在 Mojang 映射 1.21.1 中为 PerlinNoise.wrap(double)。
 */
@Mixin(PerlinNoise.class)
public class FarlandMixin {

    @Inject(method="wrap", at = @At("HEAD"), cancellable = true)
    private static void inject(double value, CallbackInfoReturnable<Double> cir){
        cir.setReturnValue(value);
    }

}
