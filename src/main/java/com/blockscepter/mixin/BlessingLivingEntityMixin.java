package com.blockscepter.mixin;


import com.blockscepter.effect.ModStatusEffects;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(LivingEntity.class)
public class BlessingLivingEntityMixin {

    @Inject(method="baseTick", at=@At("HEAD"))
    public void baseTickMixin(CallbackInfo ci){
        LivingEntity entity = (LivingEntity) (Object) this;
        if(entity.hasEffect(ModStatusEffects.BLESSING)){
            List<Holder<MobEffect>> negativeEffects = entity.getActiveEffects()
                    .stream().map(MobEffectInstance::getEffect)
                    .filter(effect->effect.value().getCategory()==MobEffectCategory.HARMFUL)
                    .toList();
            for(Holder<MobEffect> effect : negativeEffects){
                entity.removeEffect(effect);
            }
        }
    }

}
