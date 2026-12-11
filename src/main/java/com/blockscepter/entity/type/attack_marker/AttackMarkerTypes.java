package com.blockscepter.entity.type.attack_marker;

import com.blockscepter.BlockScepter;
import com.blockscepter.Util;
import com.blockscepter.entity.type.AttackMarkerEntity;
import com.blockscepter.entity.type.ItemAttackerEntity;
import com.blockscepter.tags.ModBlockTags;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

public class AttackMarkerTypes {
    public static final Map<ResourceLocation,AttackMarkerType> ATTACK_MARKER_TYPE_REGISTRY = new HashMap<>();

    public static final AttackMarkerType DEFAULT = register("default",CrashDetector.EMPTY,PassAction.EMPTY,CrashAction.REMOVE);
    public static final AttackMarkerType OBSIDIAN_ATTACKER = register(AttackMarkerType.blockAttacker(Blocks.OBSIDIAN,40,false,true,PassAction.EMPTY,CrashAction.EMPTY));
    public static final AttackMarkerType BEDROCK_ATTACKER = register(AttackMarkerType.blockAttacker(Blocks.BEDROCK,70, DamageTypes.FELL_OUT_OF_WORLD,false,true,PassAction.EMPTY,CrashAction.EMPTY));
    public static final AttackMarkerType TRACED_BEDROCK_ATTACKER = register(
            "block_attacker.bedrock.traced",
            Blocks.BEDROCK.defaultBlockState(),
            AttackMarkerType.blockAttacker(Blocks.BEDROCK,70,DamageTypes.FELL_OUT_OF_WORLD,true,true,PassAction.EMPTY,CrashAction.EMPTY).crashDetector,
            AttackMarkerType.blockAttacker(Blocks.BEDROCK,70,DamageTypes.FELL_OUT_OF_WORLD,true,true,PassAction.EMPTY,CrashAction.EMPTY).passAction,
            AttackMarkerType.blockAttacker(Blocks.BEDROCK,70,DamageTypes.FELL_OUT_OF_WORLD,true,true,PassAction.EMPTY,CrashAction.EMPTY).crashAction
    );
    public static final AttackMarkerType WEAPON_MARKER = register("weapon_marker",CrashDetector.CRASH_ON_BLOCK, ItemAttackerEntity.WEAPON_ON_PASSING_FUNC,CrashAction.REMOVE);

    public static final AttackMarkerType BEDROCK_BALL_ATTACK_CENTER = register(
            "bedrock_ball_attack_center", CrashDetector.EMPTY, PassAction.EMPTY,
            (user, centerMarker1, world1) -> {
                for(int i=-2;i<=2;i++){
                    for(int j=-2;j<=2;j++){
                        for(int k=-2;k<=2;k++){
                            double r=Math.sqrt(i*i+j*j+k*k);
                            if(r>2.3||r<1.7)continue;
                            AttackMarkerEntity.spawn(
                                    world1,centerMarker1.position().add(i,j,k),new Vec3(i,j,k),
                                    3,4,user,AttackMarkerTypes.TRACED_BEDROCK_ATTACKER
                            );
                        }
                    }
                }
            });
    public static final AttackMarkerType TNT_ATTACKER = register(
            AttackMarkerType.blockAttacker(
                    Blocks.TNT,0,false,false,
                    PassAction.EMPTY,
                    ((user, attackMarker1, world1) -> {
                        PrimedTnt tnt =  new PrimedTnt(world1,attackMarker1.getX(),attackMarker1.getY(),attackMarker1.getZ(),user);
                        tnt.setNoGravity(true);
                        tnt.setFuse(10);
                        tnt.setDeltaMovement(0,0,0);
                        world1.addFreshEntity(tnt);
                    })
            ).setCrashDetector(
                    CrashDetector.crashOnBlockHarderThan(0.1)
                            .and(CrashDetector.crashOnBlockOf(Blocks.WATER).negate())
                            .or(CrashDetector.CRASH_ON_ENTITY)
            )
    );
    public static final AttackMarkerType LIGHTNING_ATTACKER = register(
            "lightning_attacker",
            CrashDetector.EMPTY,
            ((user, attackMarker1, world1) -> {
                if(attackMarker1.getRemainingTick()%6==0) {
                    EntityType.LIGHTNING_BOLT.spawn(world1, attackMarker1.blockPosition(), MobSpawnType.EVENT);
                }
            }),
            CrashAction.REMOVE
    );
    public static final AttackMarkerType FLAME_ATTACKER = register(
            "flame_attacker",
            CrashDetector.crashOnBlockHarderThan(2.01),
            ((user, attackMarker1, world1)->{
                int pastTick = 15 - attackMarker1.getRemainingTick();
                world1.sendParticles(ParticleTypes.FLAME,attackMarker1.getX(),attackMarker1.getY(),attackMarker1.getZ()
                        ,50+pastTick*10,1.5+pastTick*0.1,1.5+pastTick*0.1,1.5+pastTick*0.1,0.07
                );
                for(Entity entity:Util.getNearEntitiesInCube(attackMarker1,2+pastTick*0.1)){
                    if(entity.getUUID().equals(attackMarker1.getUserID()))continue;
                    entity.hurt(new DamageSource(world1.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DamageTypes.GENERIC),user),25-pastTick);
                    entity.setRemainingFireTicks(1200);
                    Vec3 motion = (entity.position().subtract(user.position())).normalize().scale(1);
                    entity.setDeltaMovement(motion);
                }
                for(int i=-1;i<=1;i++){
                    for(int j=-1;j<=1;j++){
                        for(int k=-1;k<=1;k++){
                            if(world1.getBlockState(attackMarker1.blockPosition().offset(i,j,k)).is(ModBlockTags.AIR)){
                                world1.setBlockAndUpdate(attackMarker1.blockPosition().offset(i,j,k),Blocks.FIRE.defaultBlockState());
                            }
                        }
                    }
                }
            }),
            CrashAction.REMOVE
    );
    public static final AttackMarkerType LIGHTNING_ROD_ATTACKER = register(
            "lightning_rod_attacker",Blocks.LIGHTNING_ROD.defaultBlockState(),CrashDetector.CRASH_ON_BLOCK,
            ((user1, attackMarker1, world1) -> {
                for(Entity entity:Util.getNearEntitiesInCube(attackMarker1,1.6)){
                    if(!entity.getUUID().equals(attackMarker1.getUserID())){
                        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(world1);
                        if (lightning != null) {
                            lightning.setPos(entity.position());
                            world1.addFreshEntity(lightning);
                        }
                    }
                }
            }),
            ((user1, attackMarker1, world1) -> {
                LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(world1);
                if (lightning != null) {
                    lightning.setPos(attackMarker1.position());
                    world1.addFreshEntity(lightning);
                }
                attackMarker1.discard();
            })
    );
    public static final AttackMarkerType REDSTONE_LASER = register(
            "redstone_laser",
            CrashDetector.crashOnBlockHarderThan(2),
            (user, attackMarker1, world1)->{
                ParticleOptions particle = new DustParticleOptions(new Vector3f(1,0,0),2);
                world1.sendParticles(
                        particle,
                        attackMarker1.getX(),attackMarker1.getY(),attackMarker1.getZ(),
                        1,0,0,0,0
                );
                for(Entity entity:Util.getNearEntitiesInCube(attackMarker1,1)){
                    if(entity.getUUID().equals(attackMarker1.getUserID()))continue;
                    entity.hurt(world1.damageSources().indirectMagic(user,user),30);
                }
                world1.setBlockAndUpdate(attackMarker1.blockPosition(), Blocks.AIR.defaultBlockState());

            },
            CrashAction.REMOVE
    );

    public static final AttackMarkerType HEROBRINE_HEAD_ATTACKER = register(
            "herobrine_head_attacker",
            CrashDetector.CRASH_ON_BLOCK,
            PassAction.EMPTY,
            (user, attacker, world) -> {
                world.explode(attacker,attacker.getX(),attacker.getY(),attacker.getZ(),3, Level.ExplosionInteraction.MOB);
                attacker.discard();
            }
    );




    private static AttackMarkerType register(String name, BlockState blockState, CrashDetector crashDetector, PassAction passAction, CrashAction crashAction){
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID,name);
        AttackMarkerType type = new AttackMarkerType(id,blockState,crashDetector,passAction,crashAction);
        ATTACK_MARKER_TYPE_REGISTRY.put(id,type);
        return type;
    }
    public static AttackMarkerType register(String name, CrashDetector crashDetector, PassAction passAction, CrashAction crashAction){
        return register(name,Blocks.AIR.defaultBlockState(),crashDetector,passAction,crashAction);
    }
    private static AttackMarkerType register(AttackMarkerType type){
        ATTACK_MARKER_TYPE_REGISTRY.put(type.id,type);
        return type;
    }

    public static AttackMarkerType getTypeOf(String name){
        return ATTACK_MARKER_TYPE_REGISTRY.getOrDefault(Util.idOf(name),DEFAULT);
    }

    public static AttackMarkerType getTypeOf(ResourceLocation id){
        return ATTACK_MARKER_TYPE_REGISTRY.getOrDefault(id,DEFAULT);
    }

    public static void registerAttackerTypes(){
        BlockScepter.LOGGER.info("Mod Attack Marker Types Registered.");
    }
}
