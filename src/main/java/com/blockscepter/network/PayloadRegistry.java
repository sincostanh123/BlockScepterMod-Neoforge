package com.blockscepter.network;

import com.blockscepter.BlockScepter;
import com.blockscepter.network.handlers.ClientPayloadHandlers;
import com.blockscepter.network.handlers.ServerPayloadHandlers;
import com.blockscepter.network.payloads.*;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class PayloadRegistry {

    @SubscribeEvent
    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");

        // 创世功能执行请求包（C2S）
        registrar.playToServer(
                CreatorFuncExePayload.TYPE, CreatorFuncExePayload.STREAM_CODEC,
                ServerPayloadHandlers::handleCreatorFuncExe);

        // 创世神状态同步（双向：按接收侧分发到 Server/Client 处理器）
        registrar.playBidirectional(
                CreatorStateSyncPayload.TYPE, CreatorStateSyncPayload.STREAM_CODEC,
                (payload, context) -> {
                    if (context.player() instanceof ServerPlayer) {
                        ServerPayloadHandlers.handleCreatorStateSync(payload, context);
                    } else {
                        ClientPayloadHandlers.handleCreatorStateSync(payload, context);
                    }
                });

        // 创世神飞行开启（C2S）
        registrar.playToServer(
                CreatorFlightSyncPayload.TYPE, CreatorFlightSyncPayload.STREAM_CODEC,
                ServerPayloadHandlers::handleCreatorFlightSync);

        // 不死图腾祝福玩家同步（S2C）
        registrar.playToClient(
                BlessedPlayerAddPayload.TYPE, BlessedPlayerAddPayload.STREAM_CODEC,
                ClientPayloadHandlers::handleBlessedPlayerAdd);
        registrar.playToClient(
                BlessedPlayerRemovePayload.TYPE, BlessedPlayerRemovePayload.STREAM_CODEC,
                ClientPayloadHandlers::handleBlessedPlayerRemove);

        // 权杖副功能执行请求（C2S）
        registrar.playToServer(
                ScepterSubFuncExePayload.TYPE, ScepterSubFuncExePayload.STREAM_CODEC,
                ServerPayloadHandlers::handleScepterSubFuncExe);

        // 服务器事务性能分析同步（C2S）
        registrar.playToServer(
                ServerProfilerSyncPayload.TYPE, ServerProfilerSyncPayload.STREAM_CODEC,
                ServerPayloadHandlers::handleServerProfilerSync);

        BlockScepter.LOGGER.info("Mod Networking Payloads Registered.");
    }
}
