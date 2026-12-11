package com.blockscepter.entity.renderer;

import com.blockscepter.Util;
import com.blockscepter.entity.type.LightBeamEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * 定向光束渲染器。
 * <p>
 * 光束跟随发射者视角：每帧读取 owner 的 prev/current yaw/pitch 与位置，
 * 通过 tickDelta 线性插值实现平滑转动（避免 20Hz 网络同步带来的卡顿感）。
 * <p>
 * 落点：每帧在客户端做一次 raycast，命中方块时用 {@link BlockHitResult#getDirection()}
 * 决定冲击环贴合的面（顶面/底面/侧面），未命中时回退为垂直于光束方向。
 * <p>
 * 第一人称（发射者本人）时光束本体只渲染一个白色半透明圆盘，冲击环仍照常渲染。
 */
public class LightBeamRenderer extends EntityRenderer<LightBeamEntity> {

    /** MC 内置 1×1 白像素，用于纯色渲染 */
    private static final ResourceLocation WHITE_PIXEL = ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    /** 每层渲染的交叉面片数量 */
    private static final int CROSS_PLANES = 3;

    /** 第一人称圆盘的弧线段数 */
    private static final int CIRCLE_SEGMENTS = 20;

    /** 主手发射点相对眼睛的局部偏移（与 LightBeamFunc 保持一致） */
    private static final Vec3 HAND_OFFSET = new Vec3(0.3, -0.15, 0.8);

    /** 冲击环沿面法向的偏移，避免与方块表面 Z-fighting */
    private static final double RING_SURFACE_OFFSET = 0.03;

    public LightBeamRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(LightBeamEntity entity, float entityYaw, float tickDelta,
                       PoseStack matrices, MultiBufferSource vertexConsumers, int light) {

        float intensity = entity.getIntensity();
        if (intensity <= 0.01F) {
            super.render(entity, entityYaw, tickDelta, matrices, vertexConsumers, light);
            return;
        }

        // 计算本帧实际的方向与原点：优先取 owner 的插值状态，实现"跟随视角"
        Vec3 dir;
        Vec3 renderOrigin;
        Entity owner = entity.getUser();
        if (owner != null && !owner.isRemoved()) {
            float yaw = Mth.lerp(tickDelta, owner.yRotO, owner.getYRot());
            float pitch = Mth.lerp(tickDelta, owner.xRotO, owner.getXRot());
            dir = Util.rotVecFromDeg(pitch, yaw);
            Vec3 ownerEye = Util.lerpedPos(owner, tickDelta).add(0, owner.getEyeHeight(owner.getPose()), 0);
            renderOrigin = Util.absVecFromRelativeVec(ownerEye, dir, HAND_OFFSET);
        } else {
            // owner 不在（例如死亡/卸载）——回退到光束实体自身存储的方向
            float yaw = Mth.lerp(tickDelta, entity.yRotO, entity.getYRot());
            float pitch = Mth.lerp(tickDelta, entity.xRotO, entity.getXRot());
            dir = Util.rotVecFromDeg(pitch, yaw);
            renderOrigin = Util.lerpedPos(entity, tickDelta);
        }

        // EntityRenderer 已经把 matrices 的原点放在光束实体的 lerp 位置上；
        // 从这里再平移到"实际渲染原点"（当前玩家手部位置）
        Vec3 entityPos = Util.lerpedPos(entity, tickDelta);
        Vec3 shift = renderOrigin.subtract(entityPos);

        // === 客户端每帧 raycast，找到实际命中点与面法向（跟随视角，不依赖服务端 20Hz 数据） ===
        float maxLength = entity.getBeamLength();
        Vec3 rayEnd = renderOrigin.add(dir.scale(maxLength));
        ClipContext ctx = new ClipContext(
                renderOrigin, rayEnd,
                ClipContext.Block.OUTLINE,
                ClipContext.Fluid.WATER,
                owner != null ? owner : entity);
        HitResult hit = entity.level().clip(ctx);

        Vec3 impactPos;    // 世界坐标下的落点
        Vec3 ringNormal;   // 冲击环平面的法向（外向）
        float beamLength;  // 实际渲染长度
        if (hit instanceof BlockHitResult bhr && bhr.getType() == HitResult.Type.BLOCK) {
            impactPos = bhr.getLocation();
            Direction side = bhr.getDirection();
            ringNormal = Vec3.atLowerCornerOf(side.getNormal());
            beamLength = (float) renderOrigin.distanceTo(impactPos);
        } else {
            // MISS：环面垂直于光束方向，落在最大射程末端
            impactPos = rayEnd;
            ringNormal = dir;
            beamLength = maxLength;
        }

        matrices.pushPose();
        matrices.translate(shift.x, shift.y, shift.z);

        if (isFirstPersonOwner(entity)) {
            renderFirstPersonCircle(matrices, vertexConsumers, intensity);
        } else {
            renderBeam(matrices, vertexConsumers, entity, intensity, dir, beamLength);
        }
        // 冲击环：第一/第三人称都渲染，位置贴合命中面
        renderImpactRing(matrices, vertexConsumers, entity, intensity, renderOrigin, impactPos, ringNormal);

        matrices.popPose();

        super.render(entity, entityYaw, tickDelta, matrices, vertexConsumers, light);
    }

    /**
     * 检查当前观看者是否为光束发射者且处于第一人称视角
     */
    private boolean isFirstPersonOwner(LightBeamEntity entity) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || entity.getUserId() == null) return false;
        return entity.getUserId().equals(client.player.getUUID())
                && client.options.getCameraType().isFirstPerson();
    }

    // ===== 正常光束渲染 =====

    private void renderBeam(PoseStack matrices, MultiBufferSource vertexConsumers,
                            LightBeamEntity entity, float intensity, Vec3 dir, float length) {
        float radius = entity.getBeamRadius();

        matrices.pushPose();
        // 旋转坐标系：从 +Y 方向对齐到光束实际方向
        applyDirectionRotation(matrices, dir);

        // 外层光晕
        float glowWidth = radius * 1.2F;
        float glowAlpha = intensity * 0.3F;
        renderBeamPass(matrices, vertexConsumers, glowWidth, length, 1.0F, 0.92F, 0.6F, glowAlpha);

        // 核心光束
        float coreWidth = radius * 0.4F;
        float coreAlpha = intensity * 0.85F;
        renderBeamPass(matrices, vertexConsumers, coreWidth, length, 1.0F, 1.0F, 0.92F, coreAlpha);

        matrices.popPose();
    }

    /**
     * 将 +Y 轴对齐到给定方向（处理 dir = -Y 时的退化情况）
     */
    private void applyDirectionRotation(PoseStack matrices, Vec3 dir) {
        float dx = (float) dir.x, dy = (float) dir.y, dz = (float) dir.z;
        if (Math.abs(dy + 1.0F) < 1e-5F) {
            // 方向几乎完全向下（0,-1,0），rotationTo 会退化，绕 X 轴 180 度
            matrices.mulPose(Axis.XP.rotationDegrees(180F));
        } else {
            Quaternionf rot = new Quaternionf().rotationTo(new Vector3f(0F, 1F, 0F), new Vector3f(dx, dy, dz));
            matrices.mulPose(rot);
        }
    }

    /**
     * 渲染一层光柱：CROSS_PLANES 片交叉竖直四边形（在当前旋转后的局部坐标系中沿 +Y 延伸）
     */
    private void renderBeamPass(PoseStack matrices, MultiBufferSource vertexConsumers,
                                float halfWidth, float length,
                                float r, float g, float b, float alpha) {
        VertexConsumer vc = vertexConsumers.getBuffer(RenderType.entityTranslucent(WHITE_PIXEL));

        for (int i = 0; i < CROSS_PLANES; i++) {
            matrices.pushPose();
            float angleDeg = (float) i / CROSS_PLANES * 180.0F;
            matrices.mulPose(Axis.YP.rotationDegrees(angleDeg));
            submitVerticalQuad(vc, matrices.last(), halfWidth, length, r, g, b, alpha);
            matrices.popPose();
        }
    }

    /**
     * 提交一片双面竖直四边形（XY 平面，从 y=0 到 y=length）
     */
    private void submitVerticalQuad(VertexConsumer vc, PoseStack.Pose entry,
                                    float hw, float h,
                                    float r, float g, float b, float a) {
        // 正面（法向 +Z）
        vc.addVertex(entry, -hw, 0F, 0F).setColor(r, g, b, a).setUv(0F, 1F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0F, 0F, 1F);
        vc.addVertex(entry, hw, 0F, 0F).setColor(r, g, b, a).setUv(1F, 1F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0F, 0F, 1F);
        vc.addVertex(entry, hw, h, 0F).setColor(r, g, b, a).setUv(1F, 0F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0F, 0F, 1F);
        vc.addVertex(entry, -hw, h, 0F).setColor(r, g, b, a).setUv(0F, 0F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0F, 0F, 1F);

        // 背面（法向 -Z）
        vc.addVertex(entry, hw, 0F, 0F).setColor(r, g, b, a).setUv(1F, 1F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0F, 0F, -1F);
        vc.addVertex(entry, -hw, 0F, 0F).setColor(r, g, b, a).setUv(0F, 1F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0F, 0F, -1F);
        vc.addVertex(entry, -hw, h, 0F).setColor(r, g, b, a).setUv(0F, 0F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0F, 0F, -1F);
        vc.addVertex(entry, hw, h, 0F).setColor(r, g, b, a).setUv(1F, 0F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0F, 0F, -1F);
    }

    // ===== 落点冲击环 =====

    /**
     * 依据 {@link BlockHitResult#getDirection()} 把冲击环贴合到命中方块的面：
     * UP/DOWN 环水平贴在顶/底面；NORTH/SOUTH/EAST/WEST 环竖直贴在侧壁。
     * 未命中方块（raycast MISS）时法向回退为光束方向，视觉上等同于旧版垂直于光束效果。
     *
     * @param renderOrigin 本帧手部世界坐标（当前 matrices 的原点已经位于此）
     * @param impactPos    世界坐标下的落点
     * @param faceNormal   环面外法向（单位向量），来自 BlockHitResult 命中的面
     */
    private void renderImpactRing(PoseStack matrices, MultiBufferSource vertexConsumers,
                                  LightBeamEntity entity, float intensity,
                                  Vec3 renderOrigin, Vec3 impactPos, Vec3 faceNormal) {
        float radius = entity.getBeamRadius();

        // 落点相对当前 matrices 原点（手部）的偏移，再沿法向微微外推防 Z-fighting
        double offX = impactPos.x - renderOrigin.x + faceNormal.x * RING_SURFACE_OFFSET;
        double offY = impactPos.y - renderOrigin.y + faceNormal.y * RING_SURFACE_OFFSET;
        double offZ = impactPos.z - renderOrigin.z + faceNormal.z * RING_SURFACE_OFFSET;

        matrices.pushPose();
        matrices.translate(offX, offY, offZ);

        // 旋转使环面法向对齐 faceNormal（环默认在 XY 平面，法向 +Z）
        orientRingNormalTo(matrices, faceNormal);

        VertexConsumer vc = vertexConsumers.getBuffer(RenderType.entityTranslucent(WHITE_PIXEL));
        PoseStack.Pose entry = matrices.last();

        float alpha = intensity * 0.6F;
        float ringInner = radius * 0.5F;
        float ringOuter = radius * 2.0F;
        int segments = 16;

        for (int i = 0; i < segments; i++) {
            float a0 = (float) i / segments * (float) (Math.PI * 2.0);
            float a1 = (float) (i + 1) / segments * (float) (Math.PI * 2.0);
            float cos0 = Mth.cos(a0), sin0 = Mth.sin(a0);
            float cos1 = Mth.cos(a1), sin1 = Mth.sin(a1);

            // 正面
            vc.addVertex(entry, cos0 * ringInner, sin0 * ringInner, 0F).setColor(1F, 0.95F, 0.7F, alpha).setUv(0F, 0F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0F, 0F, 1F);
            vc.addVertex(entry, cos1 * ringInner, sin1 * ringInner, 0F).setColor(1F, 0.95F, 0.7F, alpha).setUv(1F, 0F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0F, 0F, 1F);
            vc.addVertex(entry, cos1 * ringOuter, sin1 * ringOuter, 0F).setColor(1F, 0.9F, 0.5F, alpha * 0.4F).setUv(1F, 1F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0F, 0F, 1F);
            vc.addVertex(entry, cos0 * ringOuter, sin0 * ringOuter, 0F).setColor(1F, 0.9F, 0.5F, alpha * 0.4F).setUv(0F, 1F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0F, 0F, 1F);

            // 背面
            vc.addVertex(entry, cos1 * ringInner, sin1 * ringInner, 0F).setColor(1F, 0.95F, 0.7F, alpha).setUv(0F, 0F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0F, 0F, -1F);
            vc.addVertex(entry, cos0 * ringInner, sin0 * ringInner, 0F).setColor(1F, 0.95F, 0.7F, alpha).setUv(1F, 0F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0F, 0F, -1F);
            vc.addVertex(entry, cos0 * ringOuter, sin0 * ringOuter, 0F).setColor(1F, 0.9F, 0.5F, alpha * 0.4F).setUv(1F, 1F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0F, 0F, -1F);
            vc.addVertex(entry, cos1 * ringOuter, sin1 * ringOuter, 0F).setColor(1F, 0.9F, 0.5F, alpha * 0.4F).setUv(0F, 1F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0F, 0F, -1F);
        }

        matrices.popPose();
    }

    /**
     * 将 matrices 局部坐标的 +Z 轴对齐到指定的面法向。
     * 处理反平行（法向约等于 (0,0,-1) 即 NORTH 面）时的四元数退化情况。
     */
    private void orientRingNormalTo(PoseStack matrices, Vec3 normal) {
        float nx = (float) normal.x, ny = (float) normal.y, nz = (float) normal.z;
        if (nz < -0.9999F && Math.abs(nx) < 1e-4F && Math.abs(ny) < 1e-4F) {
            // +Z 转到 -Z：绕 X 轴转 180 度（Y 也翻转，但环是圆对称的，无影响）
            matrices.mulPose(Axis.XP.rotationDegrees(180F));
            return;
        }
        Quaternionf q = new Quaternionf().rotationTo(0F, 0F, 1F, nx, ny, nz);
        matrices.mulPose(q);
    }

    // ===== 第一人称白色半透明圆 =====

    /**
     * 第一人称时渲染一个面向相机的白色半透明圆盘（模拟枪口光球）。
     * 使用 camera 的反旋转使圆盘始终朝向玩家。
     */
    private void renderFirstPersonCircle(PoseStack matrices, MultiBufferSource vertexConsumers,
                                         float intensity) {
        Minecraft client = Minecraft.getInstance();
        if (client.gameRenderer == null) return;
        Camera camera = client.gameRenderer.getMainCamera();
        if (camera == null) return;

        matrices.pushPose();
        // 抵消相机的 yaw/pitch，使圆盘面向相机
        matrices.mulPose(Axis.YP.rotationDegrees(-camera.getYRot()));
        matrices.mulPose(Axis.XP.rotationDegrees(camera.getXRot()));

        VertexConsumer vc = vertexConsumers.getBuffer(RenderType.entityTranslucent(WHITE_PIXEL));
        PoseStack.Pose entry = matrices.last();

        float alpha = intensity * 0.5F;
        float radius = 0.15F;

        // 三角形扇：中心 + 边缘
        for (int i = 0; i < CIRCLE_SEGMENTS; i++) {
            float a0 = (float) i / CIRCLE_SEGMENTS * (float) (Math.PI * 2.0);
            float a1 = (float) (i + 1) / CIRCLE_SEGMENTS * (float) (Math.PI * 2.0);

            vc.addVertex(entry, 0F, 0F, 0F).setColor(1F, 1F, 1F, alpha).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0F, 0F, 1F);
            vc.addVertex(entry, Mth.cos(a0) * radius, Mth.sin(a0) * radius, 0F).setColor(1F, 1F, 1F, alpha * 0.6F).setUv(0F, 0F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0F, 0F, 1F);
            vc.addVertex(entry, Mth.cos(a1) * radius, Mth.sin(a1) * radius, 0F).setColor(1F, 1F, 1F, alpha * 0.6F).setUv(1F, 1F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0F, 0F, 1F);
        }

        matrices.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(LightBeamEntity entity) {
        return WHITE_PIXEL;
    }
}
