package com.blockscepter.entity.renderer;

import com.blockscepter.BlockScepter;
import com.blockscepter.entity.ModModelLayers;
import com.blockscepter.entity.model.TestEntityModel;
import com.blockscepter.entity.type.TestEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class TestEntityRenderer extends EntityRenderer<TestEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID,"textures/entity/test_entity.png");
    private TestEntityModel model;
    public TestEntityRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        model = new TestEntityModel(ctx.bakeLayer(ModModelLayers.TEST_ENTITY));
    }

    @Override
    public void render(TestEntity entity, float yaw, float tickDelta,
                       PoseStack matrices, MultiBufferSource vertexConsumers, int light){
        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(this.model.renderType(this.getTextureLocation(entity)));
        this.model.setupAnim(entity,0,0,0, entity.getYRot(), entity.getXRot());
        this.model.renderToBuffer(matrices,vertexConsumer,light, OverlayTexture.NO_OVERLAY);
        super.render(entity,yaw,tickDelta,matrices,vertexConsumers,light);
    }

    @Override
    public ResourceLocation getTextureLocation(TestEntity entity) {
        return TEXTURE;
    }
}
