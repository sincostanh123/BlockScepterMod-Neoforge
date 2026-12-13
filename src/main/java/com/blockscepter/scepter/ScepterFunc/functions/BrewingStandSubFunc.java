package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BrewingStandSubFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if (player.level().isClientSide) return;
        ServerLevel world = (ServerLevel) player.level();
        ItemStack potionItem = new ItemStack(Items.SPLASH_POTION);
        List<MobEffectInstance> customEffects = new ArrayList<>();
        customEffects.add(new MobEffectInstance(MobEffects.POISON,3600,1));
        customEffects.add(new MobEffectInstance(MobEffects.WEAKNESS,3600,1));
        customEffects.add(new MobEffectInstance(MobEffects.HARM,1,1));
        customEffects.add(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,3600,1));
        PotionContents component = new PotionContents(
                Optional.empty(),
                Optional.of(0xFFFFFF),
                customEffects
        );
        potionItem.set(DataComponents.POTION_CONTENTS,component);
        ThrownPotion potionEntity = EntityType.POTION.create(world);
        if (potionEntity != null) {
            potionEntity.setOwner(player);
            potionEntity.setItem(potionItem);
            Util.setPosAndV(potionEntity,player,1,1);
            potionEntity.setOwner(player);
        }
        world.addFreshEntity(potionEntity);
    }
}
