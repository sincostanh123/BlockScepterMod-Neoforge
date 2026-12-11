package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;

public class BrewingStandMainFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION,9600,2));
        addEffect(player,MobEffects.DAMAGE_RESISTANCE);
        addEffect(player,MobEffects.MOVEMENT_SPEED);
        addEffect(player,MobEffects.JUMP);
        player.addEffect(new MobEffectInstance(MobEffects.HEAL,1,1));
        addEffect(player,MobEffects.WATER_BREATHING);
        addEffect(player,MobEffects.FIRE_RESISTANCE);
        addEffect(player,MobEffects.NIGHT_VISION);
        addEffect(player,MobEffects.DAMAGE_BOOST);
        addEffect(player,MobEffects.INVISIBILITY);

        Util.playSound(player,SoundEvents.BREWING_STAND_BREW);
    }

    private static void addEffect(Player player, Holder<MobEffect> effect){
        player.addEffect(new MobEffectInstance(effect,9600,1));
    }
}
