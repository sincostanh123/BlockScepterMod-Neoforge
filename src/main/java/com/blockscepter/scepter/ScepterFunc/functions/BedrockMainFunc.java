package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.entity.type.AttackMarkerEntity;
import com.blockscepter.entity.type.attack_marker.AttackMarkerTypes;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import com.blockscepter.sound.ModSoundEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class BedrockMainFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        int explosionTick = 15;

        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        Util.playSound(player,ModSoundEvents.ITEM_BLOCKSCEPTER_HIT);
        Vec3 centerPos = player.position().add(player.getLookAngle().scale(4));
        for(int i=-2;i<=2;i++){
            for(int j=-2;j<=2;j++){
                for(int k=-2;k<=2;k++){
                    double r=Math.sqrt(i*i+j*j+k*k);
                    if(r>2.3||r<1.7)continue;
                    AttackMarkerEntity attackMarker = AttackMarkerEntity.spawn(
                            world,centerPos.add(i,j,k),player.getLookAngle(),3,12,
                            player,AttackMarkerTypes.BEDROCK_ATTACKER
                    );
                }
            }
        }
        AttackMarkerEntity centerMarker = AttackMarkerEntity.spawn(
                player,4,3,12, AttackMarkerTypes.BEDROCK_BALL_ATTACK_CENTER
        );
        centerMarker.addTag("center");

    }

    @Override
    public int getCd(){return 20;}

}
