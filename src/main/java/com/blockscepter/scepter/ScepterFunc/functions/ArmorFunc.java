package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.effect.ModStatusEffects;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;

//对应数据包 scepter_use/armor：8 分钟内护甲 +20、护甲韧性 +12，并用 Boss 栏显示剩余时间
public class ArmorFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        player.addEffect(new MobEffectInstance(ModStatusEffects.ARMOR, 9600, 1));
        Util.playSound(player, SoundEvents.ARMOR_EQUIP_NETHERITE);
    }
}