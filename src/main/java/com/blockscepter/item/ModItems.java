package com.blockscepter.item;
import com.blockscepter.BlockScepter;
import com.blockscepter.item.custom.ScepterItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

public class ModItems {
    public static final ResourceLocation CREATION_SCEPTER_ATTRIBUTE_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID,"creation_scepter");

    public static final Item BLOCKSCEPTER = registerItem("blockscepter",new ScepterItem(new Item.Properties().rarity(Rarity.RARE).stacksTo(1).durability(500)));
    public static final Item CREATION_SCEPTER = registerItem("creation_scepter", new ScepterItem(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant()));
    public static final Item CREATION_CORE = registerItem("creation_core",new Item(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1)));
    public static final Item NETHERITE_SPEAR = registerItem(
            "netherite_spear",
            new SwordItem(
                    Tiers.NETHERITE,
                    new Item.Properties()
                            .rarity(Rarity.UNCOMMON)
                            .stacksTo(1)
                            .attributes( SwordItem.createAttributes(
                                    Tiers.NETHERITE, 20, 2.0F
                            ))

            )
    );
    public static final Item SHIELD_MODEL = registerItem("shield_model",new Item(new Item.Properties()));

    private static Item registerItem(String id, Item item){
        return net.minecraft.core.Registry.register(BuiltInRegistries.ITEM,ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID,id),item);
    }

    //整合进原版物品栏
    public static void onBuildContents(BuildCreativeModeTabContentsEvent event){
        if(event.getTabKey() == CreativeModeTabs.COMBAT){
            event.accept(BLOCKSCEPTER);
            event.accept(CREATION_SCEPTER);
            event.accept(CREATION_CORE);
            event.accept(NETHERITE_SPEAR);
        }
    }

    public static void registerModItems(){
        BlockScepter.LOGGER.info("Mod Items Registered.");
    }
}
