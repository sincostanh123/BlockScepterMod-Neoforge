package com.blockscepter.mixin;


import com.blockscepter.Util;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public class BlockPlaceMixin {

    @Inject(method = "useOn", at = @At("HEAD"))
    public void onPlacedMixin(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
//        Util.logStackTrace();
    }
}
