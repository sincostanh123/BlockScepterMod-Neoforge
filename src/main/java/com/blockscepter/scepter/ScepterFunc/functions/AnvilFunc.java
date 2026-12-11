package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;


public class AnvilFunc extends ScepterFunc {

    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();

        //Util.executeCommand(player,"playsound block.anvil.land");
        Util.playSound(player,SoundEvents.ANVIL_LAND);
        Marker marker = EntityType.MARKER.create(world);
        if(marker==null)return;
        marker.setPos(player.getEyePosition().add(player.getLookAngle().scale(3)));
        world.addFreshEntity(marker);

        for(Entity entity:Util.getNearEntitiesInCube(marker,2)){
            if(entity==player)continue;
            FallingBlockEntity anvil = FallingBlockEntity.fall(
                    world,entity.blockPosition().above(3), Blocks.ANVIL.defaultBlockState()
            );
            anvil.setHurtsEntities(40,40);
        }
        marker.discard();
    }

    @Override
    public int getCd(){return 30;}
}
