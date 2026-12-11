package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvents;

public class GoldenCarrotFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        player.addEffect(new MobEffectInstance(MobEffects.SATURATION,3600));
        Util.executeCommand(player,"particle item{item:{id:golden_carrot}} ^ ^1.2 ^0.3 0.1 0.1 0.1 0.07 10");
        Util.playSound(player, SoundEvents.PLAYER_BURP);
    }
}
