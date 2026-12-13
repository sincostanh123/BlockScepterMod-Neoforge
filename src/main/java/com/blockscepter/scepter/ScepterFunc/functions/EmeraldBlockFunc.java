package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.sounds.SoundEvents;

public class EmeraldBlockFunc extends ScepterFunc{
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        player.addEffect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE,24000,1));
        Util.playSound(player, SoundEvents.VILLAGER_CELEBRATE);
    }
}
