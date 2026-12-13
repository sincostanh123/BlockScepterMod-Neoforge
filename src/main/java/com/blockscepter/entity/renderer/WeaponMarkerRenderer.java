package com.blockscepter.entity.renderer;

import com.blockscepter.entity.type.WeaponAttackerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class WeaponMarkerRenderer extends EntityRenderer<WeaponAttackerEntity> {
    private final ItemRenderer itemRenderer;

    public WeaponMarkerRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.itemRenderer = ctx.getItemRenderer();
    }

    @Override
    public void render(WeaponAttackerEntity entity, float yaw, float tickDelta,
                       PoseStack matrices, MultiBufferSource vertexConsumers, int light){
        matrices.pushPose();
        ItemStack itemStack = entity.getItemStack();
        matrices.mulPose(Axis.YP.rotationDegrees(-entity.getYRot()));
        matrices.mulPose(Axis.XP.rotationDegrees(entity.getXRot()+90));
        itemRenderer.render(itemStack,ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,false,matrices,vertexConsumers,light,
                OverlayTexture.NO_OVERLAY, itemRenderer.getModel(itemStack, entity.level(), null, 0));
        matrices.popPose();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(WeaponAttackerEntity entity) {
        return ResourceLocation.withDefaultNamespace("textures/block/stone.png");
    }

}
