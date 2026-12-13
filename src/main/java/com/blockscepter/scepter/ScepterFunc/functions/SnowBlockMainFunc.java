package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import com.blockscepter.tags.ModBlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

//对应数据包 scepter_use/snow_block：目标点附近实体被埋入 3x3x3 细雪并冰冻 50 秒
public class SnowBlockMainFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        Vec3 center = Util.absVecFromRelativeVec(player.position(),player.getLookAngle(),new Vec3(0,0,3));
        AABB box = Util.Box(center,2.9,2.9,2.9);
        for(Entity entity:world.getEntities((Entity) null,box, entity1 -> !(entity1 instanceof ItemEntity))){
            if(entity.distanceToSqr(center)>2.9*2.9)continue;
            BlockPos feetPos = Util.blockPosFromVec(entity.position());
            for(int i=-1;i<=1;i++){
                for(int j=-1;j<=1;j++){
                    for(int k=-1;k<=1;k++){
                        BlockPos pos = feetPos.offset(i,j,k);
                        if(!world.getBlockState(pos).is(ModBlockTags.AIR))continue;
                        world.setBlockAndUpdate(pos,Blocks.POWDER_SNOW.defaultBlockState());
                    }
                }
            }
            if(entity instanceof LivingEntity livingEntity)livingEntity.setTicksFrozen(1000);
        }
    }
}