package com.blockscepter.scepter.CreatorFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.entity.type.LightBeamEntity;
import com.blockscepter.scepter.CreatorFunc.CreatorFunc;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * 定向光束功能。
 * 从玩家主手沿视线方向射出光束。
 */
public class LightBeamFunc extends CreatorFunc {

    /** 光束长度（方块） */
    private static final float BEAM_LENGTH = 30.0F;
    /** 光束半径 */
    private static final float BEAM_RADIUS = 1.5F;

    public LightBeamFunc(ResourceLocation iconTexture) {
        super(iconTexture);
    }

    @Override
    public void execute(Player player) {
        if (player.level().isClientSide) return;
        ServerLevel world = (ServerLevel) player.level();

        // 主手发射点：玩家视线前方略偏右，模拟手持权杖发射
        Vec3 spawnPos = Util.absVecFromRelativeVec(
                player.getEyePosition(),
                player.getLookAngle(),
                new Vec3(-0.3, -0.15, 0.8)
        );

        float yaw = player.getYRot();
        float pitch = player.getXRot();

        LightBeamEntity beam = LightBeamEntity.spawn(world, spawnPos, BEAM_RADIUS, yaw, pitch, BEAM_LENGTH, player);
    }

    @Override
    public void renderIcon(GuiGraphics context, int x, int y) {
        if (this.iconTexture == null) return;
        context.blit(this.iconTexture, x, y, 0, 0f, 0f, 16, 16, 16, 16);
    }
}
