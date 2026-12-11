package com.blockscepter.item.custom;

import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import com.blockscepter.scepter.ScepterFunc.ScepterMainFuncs;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ScepterItem extends Item {
    public ScepterItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand){
        Item holdingScepter = user.getItemInHand(InteractionHand.MAIN_HAND).getItem();
        // 副手物品（可能为空 -> AIR，由 ScepterMainFuncs 分派 EmptyFunc/VoidFunc）
        ItemStack offHandStack = user.getOffhandItem();
        ScepterFunc function = ScepterMainFuncs.getFunc(offHandStack);
        function.execute(user);
        user.getCooldowns().addCooldown(holdingScepter, function.getCd());

        return InteractionResultHolder.success(user.getItemInHand(hand));
    }
}
