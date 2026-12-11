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

    CrashDetector EMPTY = (attackMarker -> false);
    CrashDetector CRASH_ON_BLOCK = crashOnBlockOf(0);

    static CrashDetector crashOnBlockOf(double hardness) {
        return (attackMarker -> {
            if (hardness < 0) return false;
            Level world1 = attackMarker.level();
            Vec3 nextPos = attackMarker.position().add(attackMarker.getLookAngle().normalize());
            BlockPos nextBlockPos = Util.blockPosFromVec(nextPos);
            BlockState nextBlock = world1.getBlockState(nextBlockPos);
            BlockState block = world1.getBlockState(attackMarker.blockPosition());
            return (nextBlock.is(ModBlockTags.UNBREAKABLE_BLOCK) || nextBlock.getBlock().getExplosionResistance() > hardness
                    || block.is(ModBlockTags.UNBREAKABLE_BLOCK) || block.getBlock().getExplosionResistance() > hardness);
        });
    }

    static CrashDetector crashOnBlockOf(Block block) {
        return crashOnBlockOf(block.getExplosionResistance());
    }

    static CrashDetector crashOnBlockOf(BlockState blockState) {
        return crashOnBlockOf(blockState.getBlock());
    }

    CrashDetector CRASH_ON_ENTITY = (attackMarker -> !Util.getNearEntitiesInCube(attackMarker, 1, entity -> !entity.getUUID().equals(attackMarker.getUserID())).isEmpty());
}
