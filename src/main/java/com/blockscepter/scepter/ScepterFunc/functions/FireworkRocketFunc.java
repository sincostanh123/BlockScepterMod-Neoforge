package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;

public class FireworkRocketFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        if(player.isFallFlying()){
            player.setDeltaMovement(player.getLookAngle().scale(1.7));
            player.hurtMarked = true;
        }
        Util.playSound(player, SoundEvents.FIREWORK_ROCKET_LAUNCH);

    }

}
