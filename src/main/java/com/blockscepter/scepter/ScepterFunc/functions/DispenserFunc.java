package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

//对应数据包 scepter_use/dispenser：交替模式，先三连发箭矢，再发射一枚烟花，循环切换
public class DispenserFunc extends ScepterFunc {

    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        UUID uuid = player.getUUID();
        Vec3 eyePos = player.getEyePosition();
        Vec3 rotation = player.getLookAngle();
        for(double right:new double[]{0,0.7,-0.7}){
            Vec3 pos = Util.absVecFromRelativeVec(eyePos,rotation,new Vec3(right,0,1));
            Arrow arrow = new Arrow(EntityType.ARROW,world);
            arrow.setPos(pos);
            arrow.setOwner(player);
            arrow.setGlowingTag(true);
            arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
            arrow.setDeltaMovement(rotation.scale(5));
            world.addFreshEntity(arrow);
        }
    }
}