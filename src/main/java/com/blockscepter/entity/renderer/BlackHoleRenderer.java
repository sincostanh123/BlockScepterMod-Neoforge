package com.blockscepter.entity.renderer;

import com.blockscepter.entity.type.BlackHoleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * 黑洞渲染器：程序化 UV 球体，纯黑不透明（事件视界观感）。
 * <p>
 * 不再使用 {@code BlackHoleModel} 的 7 层 cuboid 堆叠与 black_hole.png 贴图，
 * 直接向 {@link RenderType#entitySolid(ResourceLocation)}（DrawMode.QUADS、写深度、
 * 启用背面剔除）提交球面四边形；MC 内置 1×1 白贴图 × 顶点色 (0,0,0) = 纯黑。
 * <p>
 * 顶点顺序 LL → UL → UR → LR 为外接视向逆时针（front-facing），背面剔除只画
 * 朝向相机的一侧半球。纯黑均匀球体下自转/翻滚不可见，已移除旧版的两段旋转动画。
 */
public class BlackHoleRenderer extends EntityRenderer<BlackHoleEntity> {

    /** 经度分割段数 */
    private static final int SEG_H = 24;
    /** 纬度分割段数 */
    private static final int SEG_V = 16;

    /** MC 内置 1×1 白色贴图，顶点色相乘即为最终颜色 */
    private static final ResourceLocation WHITE_PIXEL = ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    public BlackHoleRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(BlackHoleEntity entity, float yaw, float tickDelta,
                       PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
        matrices.pushPose();
        // 与旧 cuboid 模型视觉尺寸一致：模型半径 8px（0.5 block）× getRadius() 缩放
        float scale = entity.getRadius() * 0.5F;
        if (scale > 0F) {
            matrices.scale(scale, scale, scale);
            renderBlackSphere(matrices, vertexConsumers, light);
        }
        matrices.popPose();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    /** 单位球（半径 1）经纬细分，逐格提交一张完整 QUAD */
    private void renderBlackSphere(PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
        PoseStack.Pose entry = matrices.last();
        VertexConsumer vc = vertexConsumers.getBuffer(RenderType.entitySolid(WHITE_PIXEL));

        final float halfPi = (float) (Math.PI / 2.0);
        final float twoPi = (float) (Math.PI * 2.0);

        for (int j = 0; j < SEG_V; j++) {
            // 纬度角 φ ∈ [-π/2, π/2]
            float phi0 = (float) j / SEG_V * (float) Math.PI - halfPi;
            float phi1 = (float) (j + 1) / SEG_V * (float) Math.PI - halfPi;
            float cosPhi0 = Mth.cos(phi0), sinPhi0 = Mth.sin(phi0);
            float cosPhi1 = Mth.cos(phi1), sinPhi1 = Mth.sin(phi1);

            for (int i = 0; i < SEG_H; i++) {
                // 经度角 θ ∈ [0, 2π]
                float theta0 = (float) i / SEG_H * twoPi;
                float theta1 = (float) (i + 1) / SEG_H * twoPi;
                float cosT0 = Mth.cos(theta0), sinT0 = Mth.sin(theta0);
                float cosT1 = Mth.cos(theta1), sinT1 = Mth.sin(theta1);

                // 4 角点（单位球面，法向 = 位置本身）
                submitVertex(vc, entry, cosPhi0 * cosT0, sinPhi0, cosPhi0 * sinT0, light); // LL
                submitVertex(vc, entry, cosPhi1 * cosT0, sinPhi1, cosPhi1 * sinT0, light); // UL
                submitVertex(vc, entry, cosPhi1 * cosT1, sinPhi1, cosPhi1 * sinT1, light); // UR
                submitVertex(vc, entry, cosPhi0 * cosT1, sinPhi0, cosPhi0 * sinT1, light); // LR
            }
        }
    }

    private void submitVertex(VertexConsumer vc, PoseStack.Pose entry,
                              float x, float y, float z, int light) {
        vc.addVertex(entry, x, y, z)
                .setColor(0F, 0F, 0F, 1F)        // 纯黑不透明
                .setUv(0.5F, 0.5F)               // 白贴图任意位置
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setUv2(light & 0xFFFF, light >>> 16)                   // 黑色不受光照影响，保持全黑
                .setNormal(x, y, z);             // 单位球面法向 = 位置
    }

    @Override
    public ResourceLocation getTextureLocation(BlackHoleEntity entity) {
        return WHITE_PIXEL;
    }
}
