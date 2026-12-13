package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.sounds.SoundEvents;

public class EnchantedGoldenAppleFunc extends ScepterFunc{
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 400, 1));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 2400, 3));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 6000, 0));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 6000, 0));
        Util.executeCommand(player,"particle item{item:{id:enchanted_golden_apple}} ^ ^1.2 ^0.3 0.1 0.1 0.1 0.07 10");
        Util.playSound(player, SoundEvents.PLAYER_BURP);
    }
}
