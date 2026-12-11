package com.blockscepter.entity.renderer;

import com.blockscepter.Util;
import com.blockscepter.entity.ModModelLayers;
import com.blockscepter.entity.model.GiantSwordModel;
import com.blockscepter.entity.type.GiantSwordEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class GiantSwordRenderer extends EntityRenderer<GiantSwordEntity> {
    private static final ResourceLocation TEXTURE = Util.idOf("textures/entity/giant_sword.png");
    private GiantSwordModel<GiantSwordEntity> model;

    public GiantSwordRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        model = new GiantSwordModel<>(ctx.bakeLayer(ModModelLayers.GiANT_SWORD));
    }

    @Override
    public void render(GiantSwordEntity entity, float yaw, float tickDelta,
                       PoseStack matrices, MultiBufferSource vertexConsumers, int light){

        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(this.model.renderType(this.getTextureLocation(entity)));
        this.model.setupAnim(entity,0,0,tickDelta, entity.getYRot(), entity.getXRot());
        this.model.renderToBuffer(matrices,vertexConsumer,light, OverlayTexture.NO_OVERLAY);
        super.render(entity,yaw,tickDelta,matrices,vertexConsumers,light);
    }

    @Override
    public ResourceLocation getTextureLocation(GiantSwordEntity entity) {
        return TEXTURE;
    }

}
