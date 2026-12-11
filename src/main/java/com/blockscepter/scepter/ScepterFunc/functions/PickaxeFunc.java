package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import com.blockscepter.tags.ModBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;

import java.util.List;

public class PickaxeFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        BlockPos staringBlock = Util.getStaringBlock(player,6);
        if(!world.getBlockState(staringBlock).is(Blocks.AIR)
            && !world.getBlockState(staringBlock).is(ModBlockTags.UNBREAKABLE_BLOCK)){
            //
            List<ItemStack> items = Block.getDrops(
                    world.getBlockState(staringBlock),
                    world,
                    staringBlock,
                    world.getBlockEntity(staringBlock),
                    player,
                    player.getOffhandItem()
            );
            for(ItemStack item : items){
                Containers.dropItemStack(world,staringBlock.getX(),staringBlock.getY(),staringBlock.getZ(),item);
            }

            boolean isBroken = world.destroyBlock(staringBlock,false,null, Block.UPDATE_ALL);

        }

    }
}
