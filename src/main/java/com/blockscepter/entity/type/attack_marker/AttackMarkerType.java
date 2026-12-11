package com.blockscepter.entity.type.attack_marker;

import com.blockscepter.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class AttackMarkerType {
    public final ResourceLocation id;
    public BlockState blockState;
    public PassAction passAction;
    public CrashAction crashAction;
    public CrashDetector crashDetector;
    public AttackMarkerType(ResourceLocation id, BlockState blockState, CrashDetector crashDetector, PassAction passAction, CrashAction crashAction){
        this.id = id;
        this.blockState = blockState;
        this.crashAction = crashAction;
        this.passAction = passAction;
        this.crashDetector = crashDetector;
    }
    public AttackMarkerType(ResourceLocation id, CrashDetector crashDetector, PassAction passAction, CrashAction crashAction){
        this(id,Blocks.AIR.defaultBlockState(),crashDetector,passAction,crashAction);
    }
    public AttackMarkerType(BlockState blockState, CrashDetector crashDetector, PassAction passAction, CrashAction crashAction){
        this(Util.idOf("custom"),blockState,crashDetector,passAction,crashAction);
    }
    public AttackMarkerType(CrashDetector crashDetector, PassAction passAction, CrashAction crashAction){
        this(Util.idOf("custom"),crashDetector,passAction,crashAction);
    }

    public AttackMarkerType setCrashDetector(CrashDetector crashDetector){
        this.crashDetector = crashDetector;
        return this;
    }
    public AttackMarkerType setPassAction(PassAction passAction){
        this.passAction = passAction;
        return this;
    }
    public AttackMarkerType setCrashAction(CrashAction crashAction){
        this.crashAction = crashAction;
        return this;
    }


    public static AttackMarkerType blockAttacker(
            Block block, float damage, ResourceKey<DamageType> damageType, boolean hasTrace, boolean isRemain, PassAction besideDamage, CrashAction besideRemove
    ){
        BlockState setBlock = (hasTrace ? block.defaultBlockState() : Blocks.AIR.defaultBlockState());
        return new AttackMarkerType(
                Util.idOf("block_attacker."+block.getDescriptionId()),
                block.defaultBlockState(),
                CrashDetector.crashOnBlockHarderThan(block),
                (user1, attackMarker1, world1) -> {
                    for(Entity entity : Util.getNearEntitiesInCube(attackMarker1,1)){
                        if(entity.getUUID().equals(attackMarker1.getUserID()))continue;
                        entity.hurt(new DamageSource(world1.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(damageType),user1), damage);
                    }
                    BlockPos lastBlockPos =
                            Util.blockPosFromVec(attackMarker1.position().add(attackMarker1.getLookAngle().scale(-1)));

                    world1.setBlockAndUpdate(attackMarker1.blockPosition(),setBlock);
                    world1.setBlockAndUpdate(lastBlockPos,setBlock);
                    besideDamage.run(user1,attackMarker1,world1);
                },
                (user1, attackMarker1, world1) -> {
                    besideRemove.run(user1,attackMarker1,world1);
                    if(isRemain) world1.setBlockAndUpdate(attackMarker1.blockPosition(),block.defaultBlockState());
                    attackMarker1.discard();
                }
        );
    }
    public static AttackMarkerType blockAttacker(
            Block block, float damage, boolean hasTrace, boolean isRemain, PassAction besideDamage, CrashAction besideRemove
    ){
        return blockAttacker(block,damage,DamageTypes.GENERIC,hasTrace,isRemain,besideDamage,besideRemove);
    }
}
