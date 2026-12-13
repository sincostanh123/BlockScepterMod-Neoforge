package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.effect.ModStatusEffects;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class TotemOfUndyingFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        Vec3 eyePos = player.getEyePosition().add(player.getLookAngle().scale(1));
        world.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,eyePos.x,eyePos.y,eyePos.z,20,0.3,0.3,0.3,0.01);
        Util.playSound(player,SoundEvents.TOTEM_USE);
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,200,4));
        // 与 Fabric 端对齐：BlessedPlayerManager 已移除，改为直接给予祝福状态效果
        player.addEffect(new MobEffectInstance(ModStatusEffects.BLESSING,3600));

    }


}
