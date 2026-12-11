package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.item.ModItems;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import com.blockscepter.sound.ModSoundEvents;
import com.blockscepter.tags.ModBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class EmptyFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        BlockPos staringPos = Util.getStaringBlock(player,15);
        BlockState staringBlock = world.getBlockState(staringPos);
        if(staringBlock.is(ModBlockTags.SCEPTER_ENABLED_BLOCK)){
            if((staringBlock.is(ModBlockTags.UNBREAKABLE_BLOCK) && player.getItemInHand(InteractionHand.MAIN_HAND).is(ModItems.CREATION_SCEPTER))
                || !staringBlock.is(ModBlockTags.UNBREAKABLE_BLOCK)
            ){
                world.setBlock(staringPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                player.getInventory().setItem(Inventory.SLOT_OFFHAND,new ItemStack(staringBlock.getBlock().asItem()));
                Util.playSound(player, ModSoundEvents.ITEM_BLOCKSCEPTER_FILL);
            }
        }
    }
}
