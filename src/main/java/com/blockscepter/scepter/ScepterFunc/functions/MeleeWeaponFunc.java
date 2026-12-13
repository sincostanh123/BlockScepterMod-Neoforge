package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.entity.type.WeaponAttackerEntity;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;

public class MeleeWeaponFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        WeaponAttackerEntity weaponMarker = WeaponAttackerEntity.spawn(
                world,player, player.getEyePosition().add(player.getLookAngle().scale(1)),
                player.getLookAngle(),2,20,player.getOffhandItem()
        );

    }

    @Override
    public int getCd(){return 0;}
}
