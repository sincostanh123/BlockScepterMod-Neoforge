package com.blockscepter.mixin;

import com.blockscepter.scepter.ScepterFunc.functions.HerobrineHeadFunc;
import com.blockscepter.tags.ModItemTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public class BlastInvulnerable {

    @Inject(method="isInvulnerableTo",at=@At("HEAD"), cancellable = true)
    public void isInvulnerableTo(DamageSource damageSource, CallbackInfoReturnable<Boolean> cir){
        ServerPlayer player = (ServerPlayer)(Object)this;
        if(player.getMainHandItem().is(ModItemTags.SCEPTER) && damageSource.is(DamageTypeTags.IS_EXPLOSION)){
            if(HerobrineHeadFunc.isHerobrineHead(player.getOffhandItem())
                || player.getOffhandItem().is(Items.TNT)){
                cir.setReturnValue(true);
            }
        }
    }
}
