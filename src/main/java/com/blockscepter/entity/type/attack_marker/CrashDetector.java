package com.blockscepter.entity.type.attack_marker;

import com.blockscepter.Util;
import com.blockscepter.entity.type.AttackMarkerEntity;
import com.blockscepter.tags.ModBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

@FunctionalInterface
public interface CrashDetector {
    boolean test(AttackMarkerEntity attackMarker);

    default CrashDetector and(CrashDetector other) {
        return (attackMarker -> this.test(attackMarker) && other.test(attackMarker));
    }

    default CrashDetector or(CrashDetector other) {
        return (attackMarker -> this.test(attackMarker) || other.test(attackMarker));
    }

    default CrashDetector negate() {
        return (attackMarker -> !this.test(attackMarker));
    }

    CrashDetector EMPTY = (attackMarker -> false);
    CrashDetector CRASH_ON_BLOCK = crashOnBlockHarderThan(0);

    static CrashDetector crashOnBlockHarderThan(double hardness) {
        return (attackMarker -> {
            if (hardness < 0) return false;
            Level world1 = attackMarker.level();
            Vec3 nextPos = attackMarker.position().add(attackMarker.getLookAngle().normalize());
            BlockPos nextBlockPos = Util.blockPosFromVec(nextPos);
            BlockState nextBlock = world1.getBlockState(nextBlockPos);
            BlockState block = world1.getBlockState(attackMarker.blockPosition());
            // 硬度：mojmap 的 BlockBehaviour#defaultDestroyTime()（= yarn 的 Block#getHardness()）
            // 注意不是 getExplosionResistance()，那个是爆炸抗性，和硬度是两个不同的值。
            return harderThan(nextBlock, hardness) || harderThan(block, hardness);
        });
    }

    static CrashDetector crashOnBlockHarderThan(Block block) {
        return crashOnBlockHarderThan(block.defaultDestroyTime());
    }

    static CrashDetector crashOnBlockHarderThan(BlockState blockState) {
        return crashOnBlockHarderThan(blockState.getBlock());
    }

    static CrashDetector crashOnBlockOf(Block block){
        return attackMarker -> {
            Level world1 = attackMarker.level();
            BlockPos nextBlockPos = Util.blockPosFromVec(attackMarker.position().add(attackMarker.getLookAngle().normalize()));
            BlockState nextBlock = world1.getBlockState(nextBlockPos);
            return nextBlock.getBlock() == block;
        };
    }
    static CrashDetector crashOnBlockOf(BlockState block){
        return attackMarker -> {
            Level world1 = attackMarker.level();
            BlockPos nextBlockPos = Util.blockPosFromVec(attackMarker.position().add(attackMarker.getLookAngle().normalize()));
            BlockState nextBlock = world1.getBlockState(nextBlockPos);
            return nextBlock.is(block.getBlock());
        };
    }


    CrashDetector CRASH_ON_ENTITY = (attackMarker -> !Util.getNearEntitiesInCube(attackMarker, 1, entity -> !entity.getUUID().equals(attackMarker.getUserID())).isEmpty());

    static boolean harderThan(BlockState block, double hardness){
        return block.is(ModBlockTags.UNBREAKABLE_BLOCK)
                || block.getBlock().defaultDestroyTime() > hardness && !block.is(ModBlockTags.FLUID_BLOCK);
    }
}
