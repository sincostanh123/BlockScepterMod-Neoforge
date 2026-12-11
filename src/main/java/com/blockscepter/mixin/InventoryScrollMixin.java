package com.blockscepter.mixin;

import com.blockscepter.scepter.CreatorFunc.CreatorModeManager;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(Inventory.class)
public class InventoryScrollMixin {
//    @Shadow @Final public Player player;

    // Mojang 映射：Inventory.scrollInHotbar(double) -> Inventory.swapPaint(double)
    @Inject(method = "swapPaint", at = @At("HEAD"),cancellable = true)
    public void scrollInHotbar(double scrollAmount, CallbackInfo ci) {
        CreatorModeManager.scrollInventory(scrollAmount,ci);
    }
}
