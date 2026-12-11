package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import com.blockscepter.tags.ModBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

public class EnderPearlMainFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        BlockPos staringBlock = Util.getStaringBlock(player,40);
        ServerLevel world = (ServerLevel) player.level();
        Vec3 targetPos;
        Vec3 partilePos = player.getEyePosition().add(player.getLookAngle().scale(1));
        if(world.getBlockState(staringBlock).is(ModBlockTags.AIR)){
            Util.tell(player,"Out of Range!");
        }else {
            targetPos = Util.vecFromBlockPos(staringBlock.above()).add(0.5,0.1,0.5);
            player.teleportTo(world,targetPos.x,targetPos.y,targetPos.z, RelativeMovement.ALL,player.getYRot(),player.getXRot());
            Util.playSound(player, SoundEvents.PLAYER_TELEPORT);
            //Util.executeCommand(player,"particle portal ^ ^ ^1 0.8 0.8 0.8 0 80");
            world.sendParticles(ParticleTypes.PORTAL,partilePos.x,partilePos.y,partilePos.z,
                    80,0.8,0.8,0.8,0);
            player.fallDistance = 0;
        }
    }

    @Override
    public int getCd(){return 10;}
}
