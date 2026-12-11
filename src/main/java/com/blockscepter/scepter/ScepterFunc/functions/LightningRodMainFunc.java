package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;

public class LightningRodMainFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        BlockPos staringBlock = Util.getStaringBlock(player,40);
        EntityType.LIGHTNING_BOLT.spawn(world,staringBlock, MobSpawnType.EVENT);
    }

    @Override
    public int getCd(){return 2;}
}
