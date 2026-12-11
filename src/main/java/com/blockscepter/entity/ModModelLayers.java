package com.blockscepter.entity;

import com.blockscepter.BlockScepter;
import com.blockscepter.Util;
import com.blockscepter.entity.model.BlackHoleModel;
import com.blockscepter.entity.model.GiantSwordModel;
import com.blockscepter.entity.model.TestEntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public class ModModelLayers {
//    public static final ModelLayerLocation BLACK_HOLE = register("black_hole", BlackHoleModel::getTexturedModelData);
    public static final ModelLayerLocation GiANT_SWORD = register("giant_sword");
    public static final ModelLayerLocation TEST_ENTITY = register("block");

    public static ModelLayerLocation register(String name){
        return new ModelLayerLocation(Util.idOf(name),"main");
    }

    public static void registerAll(EntityRenderersEvent.RegisterLayerDefinitions event){
        event.registerLayerDefinition(GiANT_SWORD, GiantSwordModel::getTexturedModelData);
        event.registerLayerDefinition(TEST_ENTITY, TestEntityModel::getTexturedModelData);
        BlockScepter.LOGGER.info("Mod Entity Model Layers Registered.");
    }

}
