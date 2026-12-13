package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class WindChargeMainFunc extends ScepterFunc {

    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        Vec3 rotation = player.getLookAngle();
        Vec3 v0 = player.getDeltaMovement();
        Vec3 v1 = v0.scale(0.5).add(rotation.scale(0.85));
        player.setDeltaMovement(v1);
        // Yarn velocityModified ↔ Mojang hurtMarked（注意不是 hasImpulse！）：
        // hurtMarked 会经 ServerEntity#broadcastAndSend 把运动包发回玩家自己的连接；
        // hasImpulse 只广播给追踪者，玩家自己的客户端收不到速度变化（风弹无效果的原因）
        player.hurtMarked = true;

        Util.playSound(player, SoundEvents.WIND_CHARGE_BURST);
        world.sendParticles(ParticleTypes.GUST_EMITTER_SMALL,player.getX(),player.getY(),player.getZ(),1,0,0,0,0.1);


    }


}
