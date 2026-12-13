package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import com.blockscepter.sound.ModSoundEvents;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

//对应数据包 scepter_use/jukebox：切换 BGM 播放（第一次播放，第二次停止）
public class JukeboxFunc extends ScepterFunc {
    private static final Set<UUID> ACTIVE_PLAYERS = new HashSet<>();

    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        UUID uuid = player.getUUID();
        if(!ACTIVE_PLAYERS.contains(uuid)){
            ACTIVE_PLAYERS.add(uuid);
            world.playSound(null,player.getX(),player.getY(),player.getZ(),
                    ModSoundEvents.ITEM_BLOCKSCEPTER_BGM, SoundSource.PLAYERS,1,1);
            Util.tell(player,"正在播放：Pigstep --ScottBuckley Remixed");
        }else {
            ACTIVE_PLAYERS.remove(uuid);
            if(player instanceof ServerPlayer serverPlayer){
                //对应数据包 stopsound @s * item.blockscepter.bgm
                //PacketDistributor.sendToPlayer 只接受 CustomPacketPayload（原版包不适用），原版包直接 connection.send
                serverPlayer.connection.send(new ClientboundStopSoundPacket(
                        ModSoundEvents.ITEM_BLOCKSCEPTER_BGM.getLocation(),null));
            }
            Util.tell(player,"停止播放");
        }
    }
}