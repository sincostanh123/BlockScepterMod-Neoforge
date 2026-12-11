package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;

import java.util.Collection;

public class CauldronFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        Collection<MobEffectInstance> effects = player.getActiveEffects();
        for(MobEffectInstance effect : effects){
            player.removeEffect(effect.getEffect());
        }
    }
}
