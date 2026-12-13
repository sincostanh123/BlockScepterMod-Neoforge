package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.entity.type.AttackMarkerEntity;
import com.blockscepter.entity.type.attack_marker.AttackMarkerTypes;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

//对应数据包 scepter_drop/ice：射出一团 1 格半径的冰块弹（留冰轨，17 冰冻伤害 + 冰冻值）
public class IceSubFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        Vec3 eyePos = player.getEyePosition();
        Vec3 rotation = player.getLookAngle();
        for(int i=-1;i<=1;i++){
            for(int j=-1;j<=1;j++){
                for(int k=-1;k<=1;k++){
                    double r = Math.sqrt(i*i+j*j+k*k);
                    if(r>1.5)continue;
                    Vec3 pos = Util.absVecFromRelativeVec(Util.frontOfEyes(player,2),rotation,new Vec3(i,j,k));
                    AttackMarkerEntity.spawn(world,pos,rotation,1,15,player, AttackMarkerTypes.ICE_BALL_ATTACKER);
                }
            }
        }
    }

    @Override
    public int getCd(){return 25;}
}