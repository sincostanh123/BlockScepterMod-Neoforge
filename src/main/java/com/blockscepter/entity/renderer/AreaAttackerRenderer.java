package com.blockscepter.entity.renderer;

import com.blockscepter.Util;
import com.blockscepter.entity.type.AreaAttacker;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class AreaAttackerRenderer extends EntityRenderer<AreaAttacker> {
    public AreaAttackerRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(AreaAttacker entity, float yaw, float tickDelta,
                       PoseStack matrices, MultiBufferSource vertexConsumers, int light){}

    @Override
    public ResourceLocation getTextureLocation(AreaAttacker entity) {
        return Util.USELESS_ID;
    }
}
