package com.blockscepter.entity.renderer;

import com.blockscepter.entity.type.DarkLightningEntity;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class DarkLightningEntityRenderer extends EntityRenderer<DarkLightningEntity> {
    public DarkLightningEntityRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public ResourceLocation getTextureLocation(DarkLightningEntity entity) {
        return null;
    }
}
