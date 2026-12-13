package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import com.blockscepter.tags.ModBlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

//对应数据包 scepter_use/cobweb：在目标点附近实体身上生成两格高蜘蛛网
public class CobwebFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        Vec3 center = Util.absVecFromRelativeVec(player.position(), player.getLookAngle(), new Vec3(0,0,2.5));
        AABB box = Util.Box(center,2.4,2.4,2.4);
        for(Entity entity:world.getEntities((Entity) null,box, entity1 -> !(entity1 instanceof ItemEntity))){
            if(entity.distanceToSqr(center)>2.4*2.4)continue;
            BlockPos feetPos = Util.blockPosFromVec(entity.position());
            for(int j=0;j<=1;j++){
                BlockPos pos = feetPos.above(j);
                //Yarn Block#getHardness() → Mojang BlockBehaviour#defaultDestroyTime()（即 properties.destroyTime，硬度）
                if(world.getBlockState(pos).getBlock().defaultDestroyTime()!=0)continue;
                world.setBlockAndUpdate(pos,Blocks.COBWEB.defaultBlockState());
            }
        }
    }
}