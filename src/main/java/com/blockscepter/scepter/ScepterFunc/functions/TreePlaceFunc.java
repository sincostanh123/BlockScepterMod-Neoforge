package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import com.blockscepter.tags.ModBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

//对应数据包 scepter_use/oak_log 与 scepter_use/jungle_log：
//向注视点（15 格内）执行 place feature 放置树，撒肥粒子并把附近实体抬走防止埋入树中
public abstract class TreePlaceFunc extends ScepterFunc {
    protected abstract String featureId();
    protected abstract double liftHeight();

    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        MinecraftServer server = player.getServer();
        if(server == null)return;
        BlockPos staringPos = Util.getStaringBlock(player,15);
        if(!world.getBlockState(staringPos).is(ModBlockTags.AIR)
                && !world.getBlockState(staringPos).is(ModBlockTags.UNBREAKABLE_BLOCK)){
            //与数据包一致：place feature minecraft:<id> ~ ~1 ~（以注视方块上方为原点）
            Util.executeCommand(server,"place feature minecraft:"+featureId()
                    +" "+staringPos.getX()+" "+(staringPos.getY()+1)+" "+staringPos.getZ());
            world.sendParticles(ParticleTypes.COMPOSTER,
                    staringPos.getX()+0.5,staringPos.getY()+0.5,staringPos.getZ()+0.5,40,1,1,1,0);
            //Yarn new Box(staringPos).expand(1.6)：方块 AABB 每边外扩 1.6 → 以方块中心为中心、半径 0.5+1.6=2.1
            AABB box = Util.Box(staringPos.getCenter(),2.1,2.1,2.1);
            for(Entity entity:world.getEntities((Entity) null,box, entity1 -> true)){
                if(entity.distanceToSqr(Util.vecFromBlockPos(staringPos).add(0.5,0.5,0.5)) <= 1.6*1.6){
                    Vec3 target = entity.position().add(0,liftHeight(),0);
                    entity.teleportTo(world,target.x,target.y,target.z,java.util.Set.of(),entity.getYRot(),entity.getXRot());
                    entity.push(0,1,0);
                }
            }
        }
        Util.playSound(player, SoundEvents.BONE_MEAL_USE);
    }

    @Override
    public int getCd(){return 15;}
}