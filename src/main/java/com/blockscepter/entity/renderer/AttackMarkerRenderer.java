package com.blockscepter.entity.renderer;

import com.blockscepter.entity.type.AttackMarkerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class AttackMarkerRenderer extends EntityRenderer<AttackMarkerEntity> {
    private final BlockRenderDispatcher blockRenderDispatcher;

    public AttackMarkerRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.blockRenderDispatcher = ctx.getBlockRenderDispatcher();
    }

    @Override
    public void render(AttackMarkerEntity entity, float yaw, float tickDelta,
                       PoseStack matrices, MultiBufferSource vertexConsumers, int light){

        if(entity.getBlockState()!=null){
            BlockState blockState = entity.getBlockState();
            if (blockState.getRenderShape() == RenderShape.MODEL) {
                Level world = entity.level();
                if (blockState != world.getBlockState(entity.blockPosition()) && blockState.getRenderShape() != RenderShape.INVISIBLE) {
                    matrices.pushPose();
                    BlockPos blockPos = entity.blockPosition();
                    Vec3 offset = entity.position().subtract(blockPos.getX(),blockPos.getY(),blockPos.getZ());
                    matrices.translate(-offset.x,-offset.y,-offset.z);
                    this.blockRenderDispatcher
                            .getModelRenderer()
                            .tesselateBlock(
                                    world,
                                    this.blockRenderDispatcher.getBlockModel(blockState),
                                    blockState,
                                    blockPos,
                                    matrices,
                                    vertexConsumers.getBuffer(ItemBlockRenderTypes.getMovingBlockRenderType(blockState)),
                                    false,
                                    RandomSource.create(),
                                    blockPos.asLong(),
                                    OverlayTexture.NO_OVERLAY
                            );
                    matrices.popPose();
                    super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
                }
            }
        }
    }

    @Override
    public ResourceLocation getTextureLocation(AttackMarkerEntity entity) {
        return ResourceLocation.withDefaultNamespace("textures/block/stone.png");
    }
}
