package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public class CauldronFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        // getActiveEffects() 返回的是 activeEffects.values() 这个活视图，
        // 直接边遍历边 removeEffect 会 ConcurrentModificationException，先拷一份。
        List<MobEffectInstance> effects = new ArrayList<>(player.getActiveEffects());
        for(MobEffectInstance effect : effects){
            // 同样只移除身上还在的效果，避免 MobEffectEvent.Remove 的 effectInstance 为 null
            if(!player.hasEffect(effect.getEffect()))continue;
            player.removeEffect(effect.getEffect());
        }
    }
}
