package com.blockscepter.tags;

import com.blockscepter.BlockScepter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class ModBlockTags {
    public static final TagKey<Block> SCEPTER_ENABLED_BLOCK = of("scepter_enabled_block");
    public static final TagKey<Block> UNBREAKABLE_BLOCK = of("unbreakable_block");
    public static final TagKey<Block> AIR = of("air");


    private static TagKey<Block> of(String id) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID,id));
    }

    public static void registerModBlockTags(){
        BlockScepter.LOGGER.info("Mod Block Tags Registered.");
    }
}
