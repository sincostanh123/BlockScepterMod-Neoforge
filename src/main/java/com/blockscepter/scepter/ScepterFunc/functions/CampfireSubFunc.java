package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.server.level.ServerLevel;

public class CampfireSubFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        LargeFireball fireball = EntityType.FIREBALL.create(world);
        if (fireball != null) {
            Util.setPosAndV(fireball,player,2,2);
            fireball.setOwner(player);
            world.addFreshEntity(fireball);
        }
    }
}
