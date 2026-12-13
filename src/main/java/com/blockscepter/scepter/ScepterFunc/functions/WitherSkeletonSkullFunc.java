package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

//对应数据包 scepter_use/wither_skeleton_skull：并排发射三枚凋灵骷髅头颅弹
public class WitherSkeletonSkullFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        Util.playSound(player, SoundEvents.WITHER_SHOOT);
        Vec3 eyePos = player.getEyePosition();
        Vec3 rotation = player.getLookAngle();
        for(double right:new double[]{0,0.7,-0.7}){
            Vec3 pos = Util.absVecFromRelativeVec(eyePos,rotation,new Vec3(right,0,1));
            WitherSkull witherSkull =
                    new WitherSkull(world,player,pos);
            witherSkull.setPos(pos);
            witherSkull.setOwner(player);
            witherSkull.setDeltaMovement(rotation.scale(2));
            world.addFreshEntity(witherSkull);
        }
    }
}