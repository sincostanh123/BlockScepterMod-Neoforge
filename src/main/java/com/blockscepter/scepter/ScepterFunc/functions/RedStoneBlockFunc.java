package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.entity.type.AttackMarkerEntity;
import com.blockscepter.entity.type.attack_marker.AttackMarkerTypes;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import com.blockscepter.sound.ModSoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public class RedStoneBlockFunc extends ScepterFunc {
    public static final int cd = 20;

    public void execute(Player player){
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        Vec3 pos = player.position();
        AttackMarkerEntity attackMarker = AttackMarkerEntity.spawn(
                world, player.getEyePosition().add(player.getLookAngle()), player.getLookAngle(),4, 30,
                player, AttackMarkerTypes.REDSTONE_LASER
        );

//        attackMarker.setCrashDetector((attackMarker1 -> {
//            Level world1 = attackMarker1.level();
//            Vec3 nextPos = attackMarker1.position().add(attackMarker1.getLookAngle().normalize());
//            BlockPos nextBlockPos = new BlockPos(Mth.floor(nextPos.x),Mth.floor(nextPos.y),Mth.floor(nextPos.z));
//            BlockState nextBlock = world1.getBlockState(nextBlockPos);
//            BlockState block = world1.getBlockState(attackMarker1.blockPosition());
//            return (nextBlock.is(ModBlockTags.UNBREAKABLE_BLOCK) || nextBlock.getBlock().getHardness()>2
//                    ||block.is(ModBlockTags.UNBREAKABLE_BLOCK) || block.getBlock().getHardness()>2 );
//        }));
//
//        attackMarker.setCrashAction((user, attackMarker1, world1)->{
//            attackMarker1.discard();
//        });
//        attackMarker.setPassAction((user, attackMarker1, world1)->{
//            ParticleOptions particle = new DustParticleOptions(new Vector3f(1,0,0),2);
//            world1.sendParticles(
//                    particle,
//                    attackMarker1.getX(),attackMarker1.getY(),attackMarker1.getZ(),
//                    1,0,0,0,0
//            );
//            AABB box = new AABB(
//                    attackMarker1.blockPosition().getX(),attackMarker1.blockPosition().getY(),attackMarker1.blockPosition().getZ(),
//                    attackMarker1.blockPosition().getX()+1,
//                    attackMarker1.blockPosition().getY()+1,
//                    attackMarker1.blockPosition().getZ()+1);
//            for(Entity entity:world1.getEntities(attackMarker1,box)){
//                if(entity.getUUID().equals(attackMarker1.getUserID()))continue;
//                entity.hurt(world1.damageSources().indirectMagic(user,user),30);
//            }
//            world1.setBlock(attackMarker1.blockPosition(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
//
//        });
        Util.playSound(player, ModSoundEvents.ITEM_BLOCKSCEPTER_LASER);
        //Util.executeCommand(player,"playsound blockscepter:item.blockscepter.laser");
    }

    @Override
    public int getCd() {
        return 10;
    }
}
