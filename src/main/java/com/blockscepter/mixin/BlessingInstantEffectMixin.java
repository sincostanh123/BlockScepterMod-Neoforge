package com.blockscepter.mixin;


import com.blockscepter.effect.ModStatusEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 目标类 net.minecraft.world.effect.HealOrHarmMobEffect（= yarn 的
 * InstantHealthOrDamageStatusEffect）是包私有（非 public）类，
 * 无法用 @Mixin(X.class) 直接引用，只能用 @Mixin(targets="全限定名") 以字符串定位。
 *
 * 关键点：喷溅药水 / 滞留药水的瞬间伤害并不走 applyEffectTick（= yarn applyUpdateEffect），
 * 而是由 ThrownPotion / AreaEffectCloudEntity / PotionItem 调用
 * applyInstantenousEffect（= yarn applyInstantEffect）直接结算，
 * 因此只注入 applyEffectTick 不会生效，必须同时注入 applyInstantenousEffect。
 *
 * 同一类被 instant_damage(HARMFUL, isHarm=true) 与 instant_health(BENEFICIAL, isHarm=false) 复用，
 * 用 getCategory()==HARMFUL 区分，只免疫"瞬间伤害"，不误伤"瞬间治疗"。
 */
@Mixin(targets = "net.minecraft.world.effect.HealOrHarmMobEffect")
public class BlessingInstantEffectMixin {
    @Inject(method = "applyInstantenousEffect", at = @At("HEAD"), cancellable = true)
    public void blockscepter$applyInstantEffect(
            Entity source, Entity areaEffectCloud, LivingEntity target,
            int amplifier, double saturation, CallbackInfo ci) {
        MobEffect self = (MobEffect) (Object) this;
        if (self.getCategory() == MobEffectCategory.HARMFUL
                && target.hasEffect(ModStatusEffects.BLESSING)) {
            ci.cancel();
        }
    }

    /**
     * 兜底：当瞬间效果以状态效果实例形式被 tick 施加时（applyEffectTick 路径），
     * 同样在目标带有祝福时跳过伤害结算。
     */
    @Inject(method = "applyEffectTick", at = @At("HEAD"), cancellable = true)
    public void blockscepter$applyUpdateEffect(
            LivingEntity entity, int amplifier, CallbackInfoReturnable<Boolean> cir) {
        MobEffect self = (MobEffect) (Object) this;
        if (self.getCategory() == MobEffectCategory.HARMFUL
                && entity.hasEffect(ModStatusEffects.BLESSING)) {
            cir.setReturnValue(false);
        }
    }

}
