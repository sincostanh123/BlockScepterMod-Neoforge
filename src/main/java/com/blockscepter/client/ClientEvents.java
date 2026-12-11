package com.blockscepter.client;

import com.blockscepter.BlockScepter;
import com.blockscepter.scepter.CreatorFunc.CreatorModeManager;
import com.blockscepter.scepter.CreatorFunc.auxiliary.FlightManager;
import com.blockscepter.scepter.ScepterFunc.ScepterSubFuncs;
import com.blockscepter.scepter.ScepterFunc.functions.TotemOfUndyingFunc;
import com.blockscepter.server.ServerEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.common.NeoForge;

public class ClientEvents {
    public static void register(IEventBus modEventBus) {
        // 创世神模式飞行管理
        FlightManager flightManager = new FlightManager();
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Pre event) -> {
            Minecraft client = Minecraft.getInstance();
            flightManager.tick(client);
            // 权杖副功能时间监测
            ScepterSubFuncs.clientKeyEvent(client);
            // 创世权杖功能处理
            CreatorModeManager.clientKeyEvent(client);
            ServerEvents.ServerEventProfiler.clientEvent(client);
        });
        BlockScepter.LOGGER.info("Client Events Registered.");

        // HUD 渲染：注册为最顶层 GUI Layer。
        // 注意不能用 RenderGuiEvent.Post——1.21.1 的 GUI 是 LayeredDraw 分层渲染，
        // 每层之间推进 Z_SEPARATION 深度；Post 事件在 popPose 后 Z=0 绘制，
        // 已绘制在更高 Z 的快捷栏会把它盖住。registerAboveAll 才是等价于
        // Fabric HudRenderCallback 的"最上层"语义。
        modEventBus.addListener(ClientEvents::registerHudLayer);
        BlockScepter.LOGGER.info("UI/HUD Renderer Registered.");
    }

    private static void registerHudLayer(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID, "hud_overlay"),
                (graphics, deltaTracker) -> {
                    Minecraft client = Minecraft.getInstance();
                    Player player = client.player;
                    if (player == null) return;

                    CreatorModeManager.renderHUD(graphics, client.gui, player.getUUID());
                    TotemOfUndyingFunc.renderIcon(graphics, client.gui, player.getUUID());
                });
    }
}
