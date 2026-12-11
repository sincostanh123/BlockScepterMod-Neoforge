package com.blockscepter.entity.type;

import com.blockscepter.Util;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.UUID;

/**
 * 定向光束实体。
 * 从玩家主手沿视线方向射出的光柱，在落点产生冲击效果。
 * 光束方向由实体的 yaw/pitch 决定。
 */
public class LightBeamEntity extends Entity {

    // ---- 常量 ----
    public static final int TOTAL_LIFETIME = 3600;       // 总存活 tick 数
    public static final int FADE_IN_TICKS = 8;         // 淡入阶段
    public static final int FADE_OUT_TICKS = 12;       // 淡出阶段
    public static final int DAMAGE_INTERVAL = 4;       // 伤害间隔 tick
    public static final float BASE_DAMAGE = 12F;       // 每次伤害基数

    // ---- 跟踪数据 ----
    private static final EntityDataAccessor<Float> RADIUS =
            SynchedEntityData.defineId(LightBeamEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> BEAM_LENGTH =
            SynchedEntityData.defineId(LightBeamEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> INTENSITY =
            SynchedEntityData.defineId(LightBeamEntity.class, EntityDataSerializers.FLOAT);
    /** 发射者 UUID 走 TrackedData，服务端设置后会自动同步到客户端，供渲染器判断第一人称视角 */
    private static final EntityDataAccessor<Optional<UUID>> USER_ID =
            SynchedEntityData.defineId(LightBeamEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    // ---- NBT keys ----
    private static final String USER_ID_NBT_KEY = "UserId";
    private static final String RADIUS_NBT_KEY = "Radius";
    private static final String LENGTH_NBT_KEY = "BeamLength";

    private Entity user;

    public LightBeamEntity(EntityType<? extends LightBeamEntity> type, Level world) {
        super(type, world);
        this.setNoGravity(true);
        this.setInvulnerable(true);
        this.setRemainingFireTicks(0);
    }

    // ---- Getter / Setter ----
    public float getBeamRadius() { return this.entityData.get(RADIUS); }
    public void setBeamRadius(float r) { this.entityData.set(RADIUS, r); }

    public float getBeamLength() { return this.entityData.get(BEAM_LENGTH); }
    public void setBeamLength(float l) { this.entityData.set(BEAM_LENGTH, l); }

    /** 兼容旧接口 */
    public float getBeamHeight() { return getBeamLength(); }
    public void setBeamHeight(float h) { setBeamLength(h); }

    public float getIntensity() { return this.entityData.get(INTENSITY); }
    public void setIntensity(float i) { this.entityData.set(INTENSITY, i); }

    public UUID getUserId() {
        return this.entityData.get(USER_ID).orElse(null);
    }
    public void setUserId(UUID id) {
        this.entityData.set(USER_ID, Optional.ofNullable(id));
        this.user = Util.getEntityByUuid(this.level(), id);
    }

    /** 发射者实体引用缓存；避免渲染器每帧在 ClientWorld 中做 O(n) UUID 查找 */

    public Entity getUser() {
        if (this.user != null && !this.user.isRemoved()) return this.user;
        UUID id = this.getUserId();
        if (id == null) return null;
        Entity resolved = Util.getEntityByUuid(this.level(), id);
        if (resolved != null) this.user = resolved;
        return resolved;
    }
    public void setUser(Entity entity) {
        this.user = entity;
        this.setUserId(entity == null ? null : entity.getUUID());
    }
    public void updateUser(){
        if(this.user == null){
            this.user = this.getUser();
        } else if(this.user.isRemoved()){
            this.discard();
        }
    }

    /**
     * 光束方向单位向量（由实体 yaw/pitch 决定）
     */
    public Vec3 getBeamDirection() {
        return this.getLookAngle();
    }

    /**
     * 光束落点世界坐标 = 实体位置 + 方向 × 长度
     */
    public Vec3 getImpactPos() {
        return getImpactBlockResult().getLocation();
    }

    public BlockHitResult getImpactBlockResult() {
        return this.level().clip(new ClipContext(
                this.position(),
                this.position().add(getBeamDirection().scale(getBeamLength())),
                ClipContext.Block.OUTLINE,
                ClipContext.Fluid.WATER,
                this
        ));
    }

    // ---- 生命周期 ----
    @Override
    public void tick() {
        super.tick();
        this.updateUser();
        this.setPos(this.user.getEyePosition());
        this.setXRot(this.user.getXRot());
        this.setYRot(this.user.getYRot());
        // 计算当前强度 (0→1→0)
        float intensity = calculateIntensity(this.tickCount);
        this.setIntensity(intensity);

        if (this.level().isClientSide) return;

        // 服务端逻辑
        ServerLevel world = (ServerLevel) this.level();

        // 首次生成：冲击波音效 + 落点粒子爆发
        if (this.tickCount == 0) {
            Vec3 impact = getImpactPos();
            world.playSound(null, impact.x(), impact.y(), impact.z(),
                    SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER,
                    2.0F, 1.4F);
            spawnImpactBurst(world, impact);
        }

        // 持续粒子效果
        if (intensity > 0.1F) {
            spawnBeamParticles(world, intensity);
        }

        // 周期性伤害（在落点区域）
        if (this.tickCount % DAMAGE_INTERVAL == 0 && intensity > 0.3F) {
            applyDamage(world, intensity);
        }

        // 超时销毁
        if (this.tickCount >= TOTAL_LIFETIME) {
            this.discard();
        }
    }

    /**
     * 计算当前强度：淡入 → 满强度 → 淡出
     */
    private float calculateIntensity(int age) {
        if (age < FADE_IN_TICKS) {
            return (float) age / FADE_IN_TICKS;
        } else if (age >= TOTAL_LIFETIME - FADE_OUT_TICKS) {
            return (float) (TOTAL_LIFETIME - age) / FADE_OUT_TICKS;
        }
        return 1.0F;
    }

    /**
     * 落点冲击波粒子爆发
     */
    private void spawnImpactBurst(ServerLevel world, Vec3 impact) {
        float radius = this.getBeamRadius();

        // 落点扩散球
        for (int i = 0; i < 80; i++) {
            double theta = this.random.nextDouble() * Math.PI * 2;
            double phi = this.random.nextDouble() * Math.PI;
            double dist = this.random.nextDouble() * radius * 2.5;
            double dx = Math.sin(phi) * Math.cos(theta) * dist;
            double dy = Math.cos(phi) * dist * 0.5;
            double dz = Math.sin(phi) * Math.sin(theta) * dist;
            world.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    impact.x() + dx, impact.y() + dy, impact.z() + dz,
                    1, 0, 0.05, 0, 0.3);
        }

        // 中心闪光
        world.sendParticles(ParticleTypes.FLASH, impact.x(), impact.y(), impact.z(), 1, 0, 0, 0, 0);
        // 爆炸粒子
        world.sendParticles(ParticleTypes.EXPLOSION_EMITTER, impact.x(), impact.y(), impact.z(), 1, 0, 0, 0, 0);
        // 火焰扩散
        world.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                impact.x(), impact.y(), impact.z(), 30, radius, radius * 0.5, radius, 0.1);
    }

    /**
     * 沿光束路径的持续粒子
     */
    private void spawnBeamParticles(ServerLevel world, float intensity) {
        Vec3 origin = this.position();
        Vec3 dir = getBeamDirection();
        float radius = this.getBeamRadius();
        float length = this.getBeamLength();
        int count = (int) (8 * intensity);

        // 沿光束路径散布粒子
        for (int i = 0; i < count; i++) {
            double t = this.random.nextDouble()*0.9+0.1; // 路径参数 [0,1]
            double angle = this.random.nextDouble() * Math.PI * 2;
            double r = this.random.nextDouble() * radius * 0.5;
            // 在光束轴线上取点，然后加径向偏移
            double px = origin.x() + dir.x() * length * t + Math.cos(angle) * r;
            double py = origin.y() + dir.y() * length * t + Math.sin(angle) * r;
            double pz = origin.z() + dir.z() * length * t + Math.cos(angle + 1.0) * r;
            world.sendParticles(ParticleTypes.END_ROD,
                    px, py, pz, 1, 0, 0.1, 0, 0.01);
        }

        // 落点环绕火花
        if (this.tickCount % 2 == 0) {
            Vec3 impact = getImpactPos();
            for (int i = 0; i < (int) (6 * intensity); i++) {
                double angle = this.random.nextDouble() * Math.PI * 2;
                double r = radius * (0.8 + this.random.nextDouble() * 0.5);
                world.sendParticles(ParticleTypes.DRAGON_BREATH,
                        impact.x() + Math.cos(angle) * r,
                        impact.y() + (this.random.nextDouble() - 0.5) * r,
                        impact.z() + Math.sin(angle) * r,
                        1, 0.05, 0.05, 0.05, 0.02);
            }
        }
    }

    /**
     * 在光束落点区域对实体造成伤害
     */
    private void applyDamage(ServerLevel world, float intensity) {
        float radius = this.getBeamRadius();
        Vec3 impact = getImpactPos();
        AABB box = new AABB(
                impact.x() - radius, impact.y() - radius, impact.z() - radius,
                impact.x() + radius, impact.y() + radius, impact.z() + radius
        );
        float damage = BASE_DAMAGE * intensity;

        for (Entity entity : world.getEntities(this, box)) {
            if (entity instanceof Player player && player.getUUID().equals(this.getUserId())) continue;
            if (entity instanceof LivingEntity) {
                entity.hurt(new DamageSource(world.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DamageTypes.LIGHTNING_BOLT), this), damage);
            }
        }
    }

    // ---- 碰撞箱 ----
    /**
     * 包围盒覆盖从发射点到落点的完整光柱路径，
     * 确保视锥检测能正确判断光束是否与视野交叉。
     */
    @Override
    protected AABB makeBoundingBox() {
        float half = this.getBeamRadius();
        Vec3 origin = this.position();
        Vec3 impact = getImpactPos();
        double minX = Math.min(origin.x(), impact.x()) - half;
        double minY = Math.min(origin.y(), impact.y()) - half;
        double minZ = Math.min(origin.z(), impact.z()) - half;
        double maxX = Math.max(origin.x(), impact.x()) + half;
        double maxY = Math.max(origin.y(), impact.y()) + half;
        double maxZ = Math.max(origin.z(), impact.z()) + half;
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    /**
     * 跳过基于距离的渲染剔除，配合扩展的包围盒使光束只要进入视锥就渲染。
     */
    @Override
    public boolean shouldRender(double x, double y, double z) { return true; }

    // ---- 数据跟踪 ----
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(RADIUS, 2.0F);
        builder.define(BEAM_LENGTH, 30.0F);
        builder.define(INTENSITY, 0.0F);
        builder.define(USER_ID, Optional.empty());
    }

    // ---- NBT ----
    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        if (nbt.hasUUID(USER_ID_NBT_KEY)) {
            this.setUserId(nbt.getUUID(USER_ID_NBT_KEY));
        }
        this.setBeamRadius(nbt.getFloat(RADIUS_NBT_KEY));
        this.setBeamLength(nbt.getFloat(LENGTH_NBT_KEY));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        UUID id = this.getUserId();
        if (id != null) nbt.putUUID(USER_ID_NBT_KEY, id);
        nbt.putFloat(RADIUS_NBT_KEY, this.getBeamRadius());
        nbt.putFloat(LENGTH_NBT_KEY, this.getBeamLength());
    }

    // ---- 静态生成方法 ----
    public static LightBeamEntity spawn(ServerLevel world, Vec3 pos, float radius,
                                        float yaw, float pitch, float length, Player user) {
        LightBeamEntity beam = new LightBeamEntity(
                com.blockscepter.entity.ModEntityTypes.LIGHT_BEAM, world);
        beam.setPos(pos.x(), pos.y(), pos.z());
        beam.setYRot(yaw);
        beam.setXRot(pitch);
        beam.setBeamRadius(radius);
        beam.setBeamLength(length);
        beam.setUserId(user.getUUID());
        world.addFreshEntity(beam);
        return beam;
    }

    /** 兼容旧调用 */
    public static LightBeamEntity spawn(ServerLevel world, Vec3 pos, float radius, Player user) {
        return spawn(world, pos, radius, user.getYRot(), user.getXRot(), 30.0F, user);
    }
}
