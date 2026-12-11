package com.blockscepter.entity.renderer;

import com.blockscepter.BlockScepter;
import com.blockscepter.Util;
import com.blockscepter.entity.type.ShieldEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * 护盾渲染器：绘制 3-8 张 shield_model.png 图标围绕主人水平公转。
 * <p>
 * 公转数量：count = clamp(3 + floor(radius - 1.5), 3, 8)，半径 1.5 时 3 张，
 * 每 +1 格半径加一张，8 张封顶。
 * <p>
 * Billboard：每张图标只绕 Y 轴旋转到正对相机，保持竖直不倒（环绕飞盘观感），
 * 避免上下倾斜时看起来像乱飞。
 * <p>
 * 平滑跟随：ShieldEntity 只在服务端 20 Hz 同步位置，客户端直接用实体插值位置
 * 会与主人（玩家）lerped 曲线错相。这里在 render 入口把 matrices 平移到主人的
 * lerped 中心，视觉零延迟。
 * <p>
 * 生命周期效果：剩余寿命小于 FADE_OUT_TICKS tick 时 alpha 线性淡出；
 * 常态带正负 PULSE_AMPLITUDE 呼吸脉冲。
 */
public class ShieldEntityRenderer extends EntityRenderer<ShieldEntity> {

    /** 单个图标半尺寸相对护盾半径的比例（图标尺寸随护盾大小自动伸缩） */
    private static final float SPRITE_SIZE_RATIO = 0.5F;
    /** 图标半尺寸下限 / 上限，防止极端半径下观感失衡 */
    private static final float SPRITE_HALF_MIN = 0.35F;
    private static final float SPRITE_HALF_MAX = 1.20F;
    /** 公转轨道相对护盾半径的系数（图标位于护罩球壳内侧一点） */
    private static final float ORBIT_RADIUS_RATIO = 0.75F;
    /** 公转角速度（每 tick 弧度） */
    private static final float ORBIT_SPEED = 0.08F;
    /** 淡出窗口（最后 N tick 内 alpha 线性递减） */
    private static final int FADE_OUT_TICKS = 20;
    /** 呼吸脉冲幅度 */
    private static final float PULSE_AMPLITUDE = 0.03F;
    /** 呼吸脉冲角速度 */
    private static final float PULSE_SPEED = 0.15F;
    /** 常态 alpha（图标本体接近不透明；淡出时按剩余寿命线性） */
    private static final float ALPHA_BASE = 0.95F;
    /** 图标数量上下限 */
    private static final int COUNT_MIN = 3;
    private static final int COUNT_MAX = 8;

    /** 护盾物品图标纹理 */
    private static final ResourceLocation SHIELD_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID, "textures/item/shield_model.png");

    public ShieldEntityRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(ShieldEntity entity, float yaw, float tickDelta,
                       PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
        // 将绘制位置对齐到主人的 lerped 中心，消除 20 Hz 网络同步带来的抖动/拖尾
        Vec3 followOffset = computeFollowOffset(entity, tickDelta);
        if (!entity.isInvisible()) {
            matrices.pushPose();
            if (followOffset != null) {
                matrices.translate(followOffset.x, followOffset.y, followOffset.z);
            }
            renderOrbit(matrices, vertexConsumers, entity, light, tickDelta, followOffset);
            matrices.popPose();
        }
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    /** 主人中心 - 护盾自身的 lerped 位置。找不到主人时返回 null（走默认位置渲染）。 */
    private Vec3 computeFollowOffset(ShieldEntity entity, float tickDelta) {
        Entity owner = entity.getOwnerEntity();
        if (owner == null || owner.isRemoved()) return null;
        Vec3 ownerCenter = Util.lerpedPos(owner, tickDelta).add(0.0, owner.getBbHeight() / 2.0, 0.0);
        Vec3 shieldPos = Util.lerpedPos(entity, tickDelta);
        return ownerCenter.subtract(shieldPos);
    }

    private void renderOrbit(PoseStack matrices, MultiBufferSource vertexConsumers,
                             ShieldEntity entity, int light,
                             float tickDelta, Vec3 followOffset) {
        float radius = entity.getRadius();
        if (radius <= 0F) return;

        // 剩余寿命淡出
        int remaining = entity.getLifeTime() - entity.tickCount;
        float fade = Mth.clamp(remaining / (float) FADE_OUT_TICKS, 0.0F, 1.0F);
        float alpha = ALPHA_BASE * fade;
        if (alpha <= 0.01F) return;

        // 呼吸脉冲（公转轨道半径随主人呼吸起伏）
        float pulse = 1.0F + PULSE_AMPLITUDE * Mth.sin(entity.tickCount * PULSE_SPEED);
        float orbitRadius = radius * ORBIT_RADIUS_RATIO * pulse;

        // 数量随半径阶梯式增加：3 起步，每 +1 格 +1 张，封顶 8
        int count = 3 + Mth.floor(Mth.clamp(radius - 1.5F, 0F, COUNT_MAX - COUNT_MIN));
        count = Mth.clamp(count, COUNT_MIN, COUNT_MAX);

        // 图标尺寸随护盾半径自动缩放，同时钉在合理区间
        float spriteHalf = Mth.clamp(radius * SPRITE_SIZE_RATIO, SPRITE_HALF_MIN, SPRITE_HALF_MAX);

        // 公转相位（age + tickDelta 保证跨帧平滑）
        float phase = (entity.tickCount + tickDelta) * ORBIT_SPEED;

        // 相机世界坐标（水平 billboard 需要）
        Minecraft client = Minecraft.getInstance();
        Vec3 camPos = (client.gameRenderer != null)
                ? client.gameRenderer.getMainCamera().getPosition()
                : Util.lerpedPos(entity, tickDelta).add(0, 2, 0); // fallback

        // 护盾中心的世界坐标（跟随偏移后）
        Vec3 shieldPos = Util.lerpedPos(entity, tickDelta);
        Vec3 centerWorldPos = followOffset != null ? shieldPos.add(followOffset) : shieldPos;

        VertexConsumer vc = vertexConsumers.getBuffer(RenderType.entityTranslucent(SHIELD_TEXTURE));

        for (int k = 0; k < count; k++) {
            matrices.pushPose();
            float angle = phase + (float) k / count * (float) (Math.PI * 2.0);
            float dx = Mth.cos(angle) * orbitRadius;
            float dz = Mth.sin(angle) * orbitRadius;
            matrices.translate(dx, 0.0F, dz);

            // 水平 billboard：绕 Y 轴旋转到正对相机（保持竖直不倒）
            double toCamX = camPos.x - (centerWorldPos.x + dx);
            double toCamZ = camPos.z - (centerWorldPos.z + dz);
            float yawDeg = (float) Math.toDegrees(Mth.atan2(toCamX, toCamZ));
            matrices.mulPose(Axis.YP.rotationDegrees(yawDeg));

            submitSprite(vc, matrices.last(), spriteHalf, alpha, light);
            matrices.popPose();
        }
    }

    /**
     * 在当前 matrices 顶端提交一张 XY 平面内的正方形图标（4 顶点 QUADS，
     * 实体顶点格式），纹理完整覆盖 0-1 UV。
     */
    private void submitSprite(VertexConsumer vc, PoseStack.Pose entry,
                              float hs, float alpha, int light) {
        // 逆时针：TL TR BR BL；法向 +Z（billboard 后即指向相机）
        vc.addVertex(entry, -hs, hs, 0F).setColor(1F, 1F, 1F, alpha).setUv(0F, 0F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >>> 16).setNormal(0F, 0F, 1F);
        vc.addVertex(entry,  hs, hs, 0F).setColor(1F, 1F, 1F, alpha).setUv(1F, 0F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >>> 16).setNormal(0F, 0F, 1F);
        vc.addVertex(entry,  hs, -hs, 0F).setColor(1F, 1F, 1F, alpha).setUv(1F, 1F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >>> 16).setNormal(0F, 0F, 1F);
        vc.addVertex(entry, -hs, -hs, 0F).setColor(1F, 1F, 1F, alpha).setUv(0F, 1F).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >>> 16).setNormal(0F, 0F, 1F);
    }

    @Override
    public ResourceLocation getTextureLocation(ShieldEntity entity) {
        return SHIELD_TEXTURE;
    }
}
