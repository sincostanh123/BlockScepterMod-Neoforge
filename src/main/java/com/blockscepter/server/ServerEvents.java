package com.blockscepter.server;

import com.blockscepter.BlockScepter;
import com.blockscepter.Util;
import com.blockscepter.scepter.CreatorFunc.CreatorFuncs;
import com.blockscepter.scepter.ScepterFunc.functions.CampfireMainFunc;
import com.blockscepter.scepter.ScepterFunc.functions.NetheriteBlockFunc;
import com.blockscepter.scepter.ScepterFunc.functions.PlayerHeadFunc;
import com.blockscepter.scepter.ScepterFunc.functions.TotemOfUndyingFunc;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public class ServerEvents {

    public static void register(){
        NeoForge.EVENT_BUS.addListener(ServerEvents::onServerTickStart);

        NeoForge.EVENT_BUS.addListener(CampfireMainFunc::attackingEntity);
        NeoForge.EVENT_BUS.addListener(CreatorFuncs::attackingEntity);

        BlockScepter.LOGGER.info("Mod Server Events Registered.");
    }

    private static void onServerTickStart(ServerTickEvent.Pre event){
        MinecraftServer server = event.getServer();
        ServerEventProfiler.currentNanoTime = System.nanoTime();
        ServerScheduledEvent.tick(server);
        for(ServerPlayer player : server.getPlayerList().getPlayers()){
            TotemOfUndyingFunc.BlessedPlayerManager.updateTick(player);
            CampfireMainFunc.holdingEffect(player);
            NetheriteBlockFunc.AttributeFunc.updateTick(player);
            CreatorFuncs.inCreatorMode(player);
            PlayerHeadFunc.tick(player);
        }
        ServerEventProfiler.eventMilliTime = (System.nanoTime() - ServerEventProfiler.currentNanoTime)/1e6;
        ServerEventProfiler.report(server);
    }

    public static class ServerEventProfiler{
        public static boolean isEnabled = false;
        public static double eventMilliTime = 0;
        public static long currentNanoTime = 0;

        public static void report(MinecraftServer server){
            if(isEnabled && server!=null && server.getTickCount()%20==0){
                server.getPlayerList().getPlayers().forEach(player ->
                        Util.tell(player, "server event consumed "+eventMilliTime+" ms"));
            }
        }

        public static void toggle(){
            isEnabled = !isEnabled;
        }

        public static void clientEvent(Minecraft client){
        }
    }
}
