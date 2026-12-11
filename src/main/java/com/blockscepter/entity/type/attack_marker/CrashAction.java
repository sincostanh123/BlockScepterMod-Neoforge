package com.blockscepter.entity.type.attack_marker;

import com.blockscepter.entity.type.AttackMarkerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

@FunctionalInterface
public interface CrashAction {
    void run(Player user, AttackMarkerEntity attackMarker, ServerLevel world);

    CrashAction EMPTY = ((user1, attackMarker, world) -> {});
    CrashAction REMOVE = ((user1, attackMarker, world) -> attackMarker.discard());
}
