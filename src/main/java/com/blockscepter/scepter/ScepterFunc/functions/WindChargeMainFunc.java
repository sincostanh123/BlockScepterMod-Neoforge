package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class WindChargeMainFunc extends ScepterFunc {

    public static final double finalSpeed = 2.5;
    public static final double keepRatio = 0.5;
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        Vec3 rotation = player.getLookAngle();
        Vec3 v0 = player.getDeltaMovement();
        Vec3 v1 = v0.scale(keepRatio).add(rotation.scale(finalSpeed*(1-keepRatio)));
        if(v1.length() > finalSpeed){
            v1 = v1.normalize().scale(v0.length());
        }
        player.setDeltaMovement(v1);
        player.hurtMarked = true;

        Util.playSound(player, SoundEvents.WIND_CHARGE_BURST);
        world.sendParticles(ParticleTypes.GUST_EMITTER_SMALL,player.getX(),player.getY(),player.getZ(),1,0,0,0,0.1);


    }


}
