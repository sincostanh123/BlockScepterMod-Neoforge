package com.blockscepter.entity;

import com.blockscepter.BlockScepter;
import com.blockscepter.entity.type.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntityTypes {
    public static final EntityType<TestEntity> TEST_ENTITY = register(
            "test_entity",
            EntityType.Builder.of(TestEntity::new, MobCategory.MISC)
                    .sized(1f, 1f) // 宽度和高度
                    .clientTrackingRange(128) // 跟踪范围
                    .updateInterval(1)
    );
    public static final EntityType<BlackHoleEntity> BLACK_HOLE = register(
            "black_hole",
            EntityType.Builder.of(BlackHoleEntity::new, MobCategory.MISC)
                    .sized(1f, 1f) // 宽度和高度
                    .clientTrackingRange(128) // 跟踪范围
                    .updateInterval(1)
    );
    public static final EntityType<AttackMarkerEntity> ATTACK_MARKER = register(
            "attack_marker",
            EntityType.Builder.of(AttackMarkerEntity::new,MobCategory.MISC)
                    .sized(1f,1f)
                    .clientTrackingRange(128).updateInterval(1)
    );
    public static final EntityType<GiantSwordEntity> GIANT_SWORD = register(
            "giant_sword",
            EntityType.Builder.of(GiantSwordEntity::new,MobCategory.MISC)
                    .sized(1f, 1f) // 宽度和高度
                    .clientTrackingRange(128) // 跟踪范围
                    .updateInterval(1)
                    .eyeHeight(0)
    );
    public static final EntityType<WeaponAttackerEntity> WEAPON_MARKER_ENTITY = register(
            "weapon_marker",
            EntityType.Builder.of(WeaponAttackerEntity::new,MobCategory.MISC)
                    .sized(1f,1f)
                    .clientTrackingRange(128).updateInterval(1)
    );
    public static final EntityType<AreaAttacker> AREA_ATTACKER = register(
            "area_attacker",
            EntityType.Builder.of(AreaAttacker::new,MobCategory.MISC)
                    .sized(1f,1f)
                    .clientTrackingRange(128).updateInterval(1)
    );
    public static final EntityType<ShieldEntity> SHIELD_ENTITY = register(
            "shield",
            EntityType.Builder.of(ShieldEntity::new,MobCategory.MISC)
                    .sized(1f,1f)
                    .clientTrackingRange(128).updateInterval(1)
    );
    public static final EntityType<LightBeamEntity> LIGHT_BEAM = register(
            "light_beam",
            EntityType.Builder.of(LightBeamEntity::new,MobCategory.MISC)
                    .sized(1f,1f)
                    .clientTrackingRange(128).updateInterval(1)
    );


    private static <T extends Entity> EntityType<T> register(String id,EntityType.Builder<T> entityType){
        return Registry.register(
                BuiltInRegistries.ENTITY_TYPE,
                ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID,id),
                entityType.build(id)
        );
    }
    public static <T extends Entity> EntityType<T> register(String id, EntityType.EntityFactory<T> entityFactory){
        return Registry.register(
                BuiltInRegistries.ENTITY_TYPE,
                ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID,id),
                EntityType.Builder.of(entityFactory, MobCategory.MISC).build(id)
        );
    }

    public static void registerModEntityTypes(){
        BlockScepter.LOGGER.info("Mod Entity Types Registered.");
    }
    public static void registerModEntityAttributes(){
        BlockScepter.LOGGER.info("Mod Entity Attributes Registered.");
    }


}
