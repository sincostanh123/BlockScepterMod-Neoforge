package com.blockscepter.network.handlers;

import com.blockscepter.BlockScepter;
import com.blockscepter.network.payloads.CreatorStateSyncPayload;
import com.blockscepter.network.payloads.LapisFuncParticlePayload;
import com.blockscepter.scepter.CreatorFunc.CreatorModeManager;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.FireworkExplosion;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/**
 * 客户端网络包处理器。注册见 {@link com.blockscepter.network.PayloadRegistry}。
 * （原 handleBlessedPlayerAdd/Remove 已随 Fabric 端移除 BlessedPlayerManager 一并删除。）
 */
public class ClientPayloadHandlers {

    public static void handleCreatorStateSync(CreatorStateSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            CreatorModeManager.setActive(player, payload.activate());
        });
    }

    public static void handleLapisFuncParticle(LapisFuncParticlePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ClientLevel world = (ClientLevel) context.player().level();
            world.createFireworks(
                    payload.x(), payload.y(), payload.z(),
                    0,0,0,
                    List.of(new FireworkExplosion(
                            FireworkExplosion.Shape.LARGE_BALL,
                            IntList.of(0x0000FF),IntList.of(),
                            false,true
                    ))
            );
        });
    }

    static {
        BlockScepter.LOGGER.info("Mod Client Payload Handler Registered.");
    }
}
