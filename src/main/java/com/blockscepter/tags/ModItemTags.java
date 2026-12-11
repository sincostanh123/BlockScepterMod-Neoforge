package com.blockscepter.tags;

import com.blockscepter.BlockScepter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModItemTags {
    public static final TagKey<Item> SNOW = of("snow");
    public static final TagKey<Item> ICE = of("ice");
    public static final TagKey<Item> MELEE_WEAPON = of("melee_weapon");
    public static final TagKey<Item> SCEPTER = of("scepter");


    private static TagKey<Item> of(String id) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID,id));
    }

    public static void registerModItemTags(){
        BlockScepter.LOGGER.info("Mod Item Tags Registered.");
    }
}
