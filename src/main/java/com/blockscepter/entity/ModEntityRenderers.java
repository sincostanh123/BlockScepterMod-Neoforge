package com.blockscepter.entity;

import com.blockscepter.BlockScepter;
import com.blockscepter.entity.renderer.*;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public class ModEntityRenderers {

    public static void register(EntityRenderersEvent.RegisterRenderers event){
        event.registerEntityRenderer(ModEntityTypes.BLACK_HOLE, BlackHoleRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.ATTACK_MARKER, AttackMarkerRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.GIANT_SWORD, GiantSwordRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.WEAPON_MARKER_ENTITY, WeaponMarkerRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.TEST_ENTITY, TestEntityRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.AREA_ATTACKER, AreaAttackerRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.SHIELD_ENTITY, ShieldEntityRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.LIGHT_BEAM, LightBeamRenderer::new);
        BlockScepter.LOGGER.info("Mod Entity Renderers Registered.");
    }
}
