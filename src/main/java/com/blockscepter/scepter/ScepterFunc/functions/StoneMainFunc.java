package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.entity.type.AttackMarkerEntity;
import com.blockscepter.entity.type.attack_marker.CrashAction;
import com.blockscepter.entity.type.attack_marker.PassAction;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.player.Player;

public class StoneMainFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        AttackMarkerEntity.spawnBlockAttacker(
                player,2,2,15, Blocks.STONE,5, true,true,
                PassAction.EMPTY, CrashAction.EMPTY
        );
    }

    @Override
    public int getCd(){return 10;}
}
