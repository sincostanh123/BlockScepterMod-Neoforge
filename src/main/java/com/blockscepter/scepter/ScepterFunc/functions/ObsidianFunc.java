package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.entity.type.AttackMarkerEntity;
import com.blockscepter.entity.type.attack_marker.AttackMarkerTypes;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import com.blockscepter.sound.ModSoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public class ObsidianFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        Vec3 centerPos = player.position().add(player.getLookAngle().scale(3));
        for(int i=-2;i<=2;i++){
            for(int j=-2;j<=2;j++){
                for(int k=-2;k<=2;k++){
                    double r=Math.sqrt(i*i+j*j+k*k);
                    if(r>2.3||r<1.7)continue;
                    //AttackMarkerEntity attackMarker = spawnObsidianAttackMarker(player,world,centerPos.add(i,j,k));
                    AttackMarkerEntity.spawn(world,centerPos.add(i,j,k),player.getLookAngle(),3,3,player, AttackMarkerTypes.OBSIDIAN_ATTACKER);
                }
            }
        }

        Util.playSound(player,ModSoundEvents.ITEM_BLOCKSCEPTER_HIT);
    }

    public int getCd(){return 20;}

//    public static AttackMarkerEntity spawnObsidianAttackMarker(Player player,ServerLevel world,Vec3 pos){
//        AttackMarkerEntity attackMarker = AttackMarkerEntity.spawn(
//                world, pos, player.getLookAngle(),3, 3, player, Blocks.OBSIDIAN
//        );
//        attackMarker.setCrashDetector(attackMarker1 ->{
//            Level world1 = attackMarker1.level();
//            Vec3 nextPos = attackMarker1.position().add(attackMarker1.getLookAngle().normalize());
//            BlockPos nextBlockPos = new BlockPos(Mth.floor(nextPos.x),Mth.floor(nextPos.y),Mth.floor(nextPos.z));
//            BlockState nextBlock = world1.getBlockState(nextBlockPos);
//            BlockState block = world1.getBlockState(attackMarker1.blockPosition());
//            return (nextBlock.is(ModBlockTags.UNBREAKABLE_BLOCK)
//                    ||block.is(ModBlockTags.UNBREAKABLE_BLOCK));
//        });
//        attackMarker.setCrashAction((user, attackMarker1, world1) ->{
//            if(!world1.getBlockState(attackMarker1.blockPosition()).is(ModBlockTags.UNBREAKABLE_BLOCK)) {
//                world1.setBlock(attackMarker1.blockPosition(), Blocks.OBSIDIAN.defaultBlockState(), Block.UPDATE_ALL);
//            }
//        });
//
//        attackMarker.setPassAction((user, attackMarker1, world1) -> {
//            for(Entity entity : Util.getNearEntitiesInCube(attackMarker1,2)){
//                if(entity.getUUID().equals(attackMarker1.getUserID()))continue;
//                entity.hurt(world1.damageSources().outOfWorld(),40);
//            }
//            BlockPos lastBlockPos = Util.blockPosFromVec(attackMarker1.position().add(attackMarker1.getLookAngle().scale(-1)));
//            world1.setBlock(attackMarker1.blockPosition(),Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
//            world1.setBlock(lastBlockPos,Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
//        });
//        return attackMarker;
//    }


}
