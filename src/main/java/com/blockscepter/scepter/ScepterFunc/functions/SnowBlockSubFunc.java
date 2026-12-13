package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

//对应数据包 scepter_drop/snow_block：向前发射一颗归属玩家的雪球
public class SnowBlockSubFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        Vec3 eyePos = player.getEyePosition();
        Vec3 rotation = player.getLookAngle();
        Vec3 pos = Util.absVecFromRelativeVec(eyePos,rotation,new Vec3(0,0,2));
        Snowball snowball = new Snowball(world,pos.x,pos.y,pos.z);
        snowball.setOwner(player);
        Util.setPosAndV(snowball, player, 1,1.5);
        world.addFreshEntity(snowball);
    }
}