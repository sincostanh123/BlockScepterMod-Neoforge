package com.blockscepter.mixin;

import com.blockscepter.api.TntPowerHolder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// 移植自 Fabric 端同名 mixin（yarn→mojmap：TntEntity→PrimedTnt、
// teleported→usedPortal、TELEPORTED_EXPLOSION_BEHAVIOR→USED_PORTAL_DAMAGE_CALCULATOR、
// write/readCustomDataToNbt→add/readAdditionalSaveData）。
@Mixin(PrimedTnt.class)
public class TntPowerFix implements TntPowerHolder {

    @Shadow
    private boolean usedPortal;

    @Final
    @Shadow
    private static ExplosionDamageCalculator USED_PORTAL_DAMAGE_CALCULATOR;

    @Unique
    protected int power = 4;

    @Override
    public int getPower() {
        return power;
    }

    @Override
    public void setPower(int power) {
        this.power = power;
    }

    @Inject(method = "explode", at = @At("HEAD"), cancellable = true)
    public void explode(CallbackInfo ci) {
        PrimedTnt tntEntity = (PrimedTnt) (Object) this;
        tntEntity.level().explode(
                tntEntity,
                Explosion.getDefaultDamageSource(tntEntity.level(), tntEntity),
                this.usedPortal ? USED_PORTAL_DAMAGE_CALCULATOR : null,
                tntEntity.getX(),
                tntEntity.getY(0.0625),
                tntEntity.getZ(),
                this.getPower(),
                false,
                Level.ExplosionInteraction.TNT
        );
        ci.cancel();
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    public void writeCustomDataToNbtMixin(CompoundTag nbt, CallbackInfo ci) {
        nbt.putInt("power", this.power);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    public void readCustomDataFromNbtMixin(CompoundTag nbt, CallbackInfo ci) {
        // 与 Fabric 端对齐：仅在存在 power 标签时读取，避免旧 TNT 被重置为 power=0
        if(nbt.contains("power")){
            this.power = nbt.getInt("power");
        }
    }
}
