package com.blockscepter.network.handlers;

import com.blockscepter.BlockScepter;
import com.blockscepter.network.payloads.BlessedPlayerAddPayload;
import com.blockscepter.network.payloads.BlessedPlayerRemovePayload;
import com.blockscepter.network.payloads.CreatorStateSyncPayload;
import com.blockscepter.scepter.CreatorFunc.CreatorModeManager;
import com.blockscepter.scepter.ScepterFunc.functions.TotemOfUndyingFunc;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 客户端网络包处理器。注册见 {@link com.blockscepter.network.PayloadRegistry}。
 */
public class ClientPayloadHandlers {

    public static void handleCreatorStateSync(CreatorStateSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            CreatorModeManager.setActive(player, payload.activate());
        });
    }

    public static void handleBlessedPlayerAdd(BlessedPlayerAddPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            TotemOfUndyingFunc.BlessedPlayerManager.setPlayer(player, payload.durationTick());
        });
    }

    public static void handleBlessedPlayerRemove(BlessedPlayerRemovePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            TotemOfUndyingFunc.BlessedPlayerManager.removePlayer(player);
        });
    }

    static {
        BlockScepter.LOGGER.info("Mod Client Payload Handler Registered.");
    }
}
