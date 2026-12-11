package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;

public class ExperienceBottleFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();

        ExperienceOrb.award(world,player.getEyePosition().add(player.getLookAngle().scale(1)),3);
        ExperienceOrb.award(world,player.getEyePosition().add(player.getLookAngle().scale(1)),3);
        ExperienceOrb.award(world,player.getEyePosition().add(player.getLookAngle().scale(1)),3);
    }
}
