package com.blockscepter.network.handlers;

import com.blockscepter.BlockScepter;
import com.blockscepter.item.ModItems;
import com.blockscepter.network.payloads.*;
import com.blockscepter.scepter.CreatorFunc.CreatorFunc;
import com.blockscepter.scepter.CreatorFunc.CreatorFuncs;
import com.blockscepter.scepter.CreatorFunc.CreatorModeManager;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import com.blockscepter.scepter.ScepterFunc.ScepterSubFuncs;
import com.blockscepter.server.ServerEvents;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 服务端网络包处理器。注册见 {@link com.blockscepter.network.PayloadRegistry}。
 * NeoForge 的 play 阶段处理器在主线程调度，这里仍统一 enqueueWork 保证时序。
 */
public class ServerPayloadHandlers {

    // 创世神状态同步处理器
    public static void handleCreatorStateSync(CreatorStateSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            CreatorModeManager.setActive(player, payload.activate());
            if (payload.activate()) {
                CreatorFuncs.enterCreatorMode(player);
            } else {
                CreatorFuncs.exitCreatorMode(player);
            }
        });
    }

    // 创世权杖功能处理器
    public static void handleCreatorFuncExe(CreatorFuncExePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            if (CreatorModeManager.isActive(player.getUUID()) &&
                    isPlayerHoldingCreationScepter(player)) {
                CreatorFunc function = CreatorFuncs.getFunction(payload.slot());
                if (function != null) {
                    function.execute(player);
                    player.getCooldowns().addCooldown(ModItems.CREATION_SCEPTER, 10);
                }
            }
        });
    }

    // 创世神开启飞行处理器
    public static void handleCreatorFlightSync(CreatorFlightSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            player.getAbilities().flying = payload.isFlying();
            player.onUpdateAbilities();
        });
    }

    // 权杖副功能处理器
    public static void handleScepterSubFuncExe(ScepterSubFuncExePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            if (player != null) {
                ScepterFunc function = ScepterSubFuncs.getFunc(payload.id());
                function.execute(player);
                player.getCooldowns().addCooldown(player.getItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND).getItem(), function.getCd());
            }
        });
    }

    // 服务器事务性能同步
    public static void handleServerProfilerSync(ServerProfilerSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() ->
                ServerEvents.ServerEventProfiler.isEnabled = payload.isEnabled());
    }

    private static boolean isPlayerHoldingCreationScepter(ServerPlayer player) {
        return player.getItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND).getItem() == ModItems.CREATION_SCEPTER;
    }

    static {
        BlockScepter.LOGGER.info("Mod Server Payload Handler Registered.");
    }
}
