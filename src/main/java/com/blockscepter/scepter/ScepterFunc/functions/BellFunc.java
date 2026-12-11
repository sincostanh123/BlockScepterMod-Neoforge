package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;

public class BellFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        //Util.executeFunction(player,"playsound block.bell.use");
        Util.playSound(player, SoundEvents.BELL_BLOCK);
        for(Entity entity : Util.getNearEntitiesInCube(player,4)){
            if(entity instanceof LivingEntity livingEntity){
                livingEntity.addEffect(new MobEffectInstance(MobEffects.CONFUSION,600,1));
                livingEntity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,600,1));
                livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,600,1));
            }
        }
    }

    @Override
    public int getCd() {
        return 15;
    }
}
