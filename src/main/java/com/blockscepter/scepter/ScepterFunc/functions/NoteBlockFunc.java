package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.entity.type.AttackMarkerEntity;
import com.blockscepter.entity.type.attack_marker.AttackMarkerTypes;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;

//对应数据包 scepter_drop/note_block：音符粒子激光（7 魔法伤害）
public class NoteBlockFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null,player.getX(),player.getY(),player.getZ(),
                SoundEvents.NOTE_BLOCK_BANJO, SoundSource.PLAYERS,0.5f,1);
        AttackMarkerEntity.spawn(player,1,3,20, AttackMarkerTypes.NOTE_LASER);
    }

    @Override
    public int getCd(){return 10;}
}
