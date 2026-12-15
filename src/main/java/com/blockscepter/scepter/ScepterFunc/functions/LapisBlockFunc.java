package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.entity.type.AttackMarkerEntity;
import com.blockscepter.entity.type.attack_marker.AttackMarkerTypes;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import com.blockscepter.Util;
import com.blockscepter.sound.ModSoundEvents;
import net.minecraft.world.entity.player.Player;

public class LapisBlockFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        Util.playSound(player, ModSoundEvents.ITEM_BLOCKSCEPTER_LASER);
        AttackMarkerEntity.spawn(player,1,4,30, AttackMarkerTypes.LAPIS_LASER);
    }

    @Override
    public int getCd(){return 5;}
}
