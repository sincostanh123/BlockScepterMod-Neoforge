package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.entity.type.AttackMarkerEntity;
import com.blockscepter.entity.type.attack_marker.AttackMarkerTypes;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public class TntSubFunc extends ScepterFunc {
    public static final int cd = 5;

    public void execute(Player player){
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        Vec3 pos = player.position();
        AttackMarkerEntity.spawn(player,2,4,15, AttackMarkerTypes.TNT_ATTACKER);
    }

    @Override
    public int getCd() {
        return 2;
    }
}
