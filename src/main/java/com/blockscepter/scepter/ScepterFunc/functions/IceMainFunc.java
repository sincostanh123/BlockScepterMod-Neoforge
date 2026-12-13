package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.entity.type.AttackMarkerEntity;
import com.blockscepter.entity.type.attack_marker.AttackMarkerTypes;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

//对应数据包 scepter_use/ice：扇形发射 5 发冰冻效果弹（17 冰冻伤害 + 冰冻值）
public class IceMainFunc extends ScepterFunc {
    private static final Vec3[] OFFSETS = {
            new Vec3(0,0,2),
            new Vec3(1,0,1),
            new Vec3(0,1,1),
            new Vec3(-1,0,1),
            new Vec3(0,-1,1)
    };

    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        Util.playSound(player, SoundEvents.PLAYER_HURT_FREEZE);
        Vec3 eyePos = player.getEyePosition();
        Vec3 rotation = player.getLookAngle();
        for(Vec3 offset:OFFSETS){
            Vec3 pos = Util.absVecFromRelativeVec(eyePos,rotation,offset);
            AttackMarkerEntity.spawn(world,pos,rotation,2,16,player, AttackMarkerTypes.ICE_EFFECT_ATTACKER);
        }
    }

    @Override
    public int getCd(){return 20;}
}