package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;

public class BeaconFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        //Util.executeCommand(player,"playsound block.beacon.activate");
        Util.playSound(player,SoundEvents.BEACON_ACTIVATE);
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION,2400,1));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST,2400,1));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,2400,1));
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED,2400,1));
        player.addEffect(new MobEffectInstance(MobEffects.JUMP,2400,1));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,2400,1));
    }
}
