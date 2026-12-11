package com.blockscepter.sound;

import com.blockscepter.BlockScepter;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public class ModSoundEvents {
    public static final SoundEvent ITEM_BLOCKSCEPTER_HIT = register("item.blockscepter.hit");
    public static final SoundEvent ITEM_BLOCKSCEPTER_FILL = register("item.blockscepter.fill");
    public static final SoundEvent ITEM_BLOCKSCEPTER_FIRE = register("item.blockscepter.fire");
    public static final SoundEvent ITEM_BLOCKSCEPTER_LASER = register("item.blockscepter.laser");
    public static final SoundEvent ITEM_BLOCKSCEPTER_BGM = register("item.blockscepter.bgm");


    private static SoundEvent register(String id) {
        ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID,id);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, ID, SoundEvent.createVariableRangeEvent(ID));
    }

    public static void registerSound(){
        BlockScepter.LOGGER.info("Mod Sound Events Registered.");
    }
}
