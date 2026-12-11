package com.blockscepter.item;

import com.blockscepter.BlockScepter;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class ModItemGroups {

    public static final ResourceKey<CreativeModeTab> BLOCKSCEPTER_GROUP = register("blockscepter_group");


    //注册新物品页面
    private static ResourceKey<CreativeModeTab> register(String id) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID,id));
    }

    //物品页面设置
    public static void registerModItemGroup() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,BLOCKSCEPTER_GROUP,
                CreativeModeTab.builder(CreativeModeTab.Row.TOP,7)
                        .title(Component.translatable("itemGroup.blockscepter_group"))
                        .icon(()->new ItemStack(ModItems.BLOCKSCEPTER))
                        .displayItems((displayParameters, output) -> {
                            output.accept(ModItems.BLOCKSCEPTER);
                            output.accept(ModItems.CREATION_SCEPTER);
                            output.accept(ModItems.CREATION_CORE);
                            output.accept(ModItems.NETHERITE_SPEAR);
                        }).build());
        BlockScepter.LOGGER.info("Mod Item Groups Registered.");
    }

}
