package com.blockscepter.entity.model;

import com.blockscepter.entity.type.TestEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;

public class TestEntityModel extends EntityModel<TestEntity> {
    private final ModelPart block;
    public TestEntityModel(ModelPart root) {
        this.block = root.getChild("block");
    }
    public static LayerDefinition getTexturedModelData() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition modelPartData = modelData.getRoot();
        modelPartData.addOrReplaceChild("block", CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-8.0F, 0F, -8.0F, 16.0F, 16.0F, 16.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(modelData, 64, 32);
    }
    @Override
    public void setupAnim(TestEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw, float headPitch) {
        this.block.xRot = (headPitch) * (float) (Math.PI / 180.0);
        this.block.yRot = headYaw * (float) (Math.PI / 180.0);
    }
    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color){
        block.render(matrices,vertices,light,overlay,color);
    }
}
