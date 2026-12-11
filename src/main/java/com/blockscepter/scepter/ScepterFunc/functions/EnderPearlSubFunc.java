package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.server.level.ServerLevel;

public class EnderPearlSubFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        ThrownEnderpearl enderPearl = EntityType.ENDER_PEARL.create(world);
        if (enderPearl != null) {
            Util.setPosAndV(enderPearl,player,2,2);
            enderPearl.setOwner(player);
        }
        world.addFreshEntity(enderPearl);
    }

    @Override
    public int getCd(){return 5;}
}
