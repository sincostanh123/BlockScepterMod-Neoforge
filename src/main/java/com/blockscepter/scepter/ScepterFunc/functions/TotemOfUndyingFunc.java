package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.BlockScepter;
import com.blockscepter.Util;
import com.blockscepter.network.payloads.BlessedPlayerAddPayload;
import com.blockscepter.network.payloads.BlessedPlayerRemovePayload;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TotemOfUndyingFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        BlessedPlayerManager.setPlayer(player,9600);
        ServerLevel world = (ServerLevel) player.level();
        Vec3 eyePos = player.getEyePosition().add(player.getLookAngle().scale(1));
        world.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,eyePos.x,eyePos.y,eyePos.z,20,0.3,0.3,0.3,0.01);
        Util.playSound(player,SoundEvents.TOTEM_USE);
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,200,4));

    }


    public static class BlessedPlayerManager {
        private static final Map<UUID,Long> BLESSED_PLAYER_LIST = new HashMap<>();

        public static void removePlayer(Player player){
            BLESSED_PLAYER_LIST.remove(player.getUUID());
            if(!player.level().isClientSide){
                PacketDistributor.sendToPlayer((ServerPlayer) player,new BlessedPlayerRemovePayload());
            }
        }
        public static void setPlayer(Player player,long durationTick){
            BLESSED_PLAYER_LIST.put(player.getUUID(),durationTick);
            if(!player.level().isClientSide){
                PacketDistributor.sendToPlayer((ServerPlayer) player,new BlessedPlayerAddPayload(durationTick));
            }
        }
        public static boolean isBlessed(Player player){
            return getPlayer(player)>=0;
        }
        public static boolean isBlessed(UUID playerID){
            return BLESSED_PLAYER_LIST.getOrDefault(playerID,-1L)>=0;
        }
        public static long getPlayer(Player player){
            return BLESSED_PLAYER_LIST.getOrDefault(player.getUUID(),-1L);
        }

        public static void updateTick(MinecraftServer server){
            for(UUID uuid : BLESSED_PLAYER_LIST.keySet()){
                ServerPlayer player = server.getPlayerList().getPlayer(uuid);
                BLESSED_PLAYER_LIST.put(uuid, BLESSED_PLAYER_LIST.get(uuid)-1);
                if (player != null) {
                    Util.clearNegativeEffect(player);
                }
                if(BLESSED_PLAYER_LIST.get(uuid)<=0){
                    BLESSED_PLAYER_LIST.remove(uuid);
                }
            }
        }

        public static void updateTick(ServerPlayer player){
            if(BLESSED_PLAYER_LIST.containsKey(player.getUUID())){
                UUID uuid = player.getUUID();
                BLESSED_PLAYER_LIST.put(uuid, BLESSED_PLAYER_LIST.get(uuid)-1);
                Util.clearNegativeEffect(player);
                if(BLESSED_PLAYER_LIST.get(uuid)<=0){
                    BLESSED_PLAYER_LIST.remove(uuid);
                }
            }
        }


    }

    public static void renderIcon(GuiGraphics context, Gui hud, UUID playerId){
        if(!BlessedPlayerManager.isBlessed(playerId))return;
        context.blit(ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID,"textures/gui/blessed_icon.png"),
                10,10,0,0f,0f,24,24,24,24);
    }

}
