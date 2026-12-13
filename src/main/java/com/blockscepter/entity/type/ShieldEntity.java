package com.blockscepter.entity.type;

import com.blockscepter.Util;
import com.blockscepter.entity.ModEntityTypes;
import com.blockscepter.item.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public class ShieldEntity extends Entity {
    public static final EntityDataAccessor<Float> RADIUS =
            SynchedEntityData.defineId(ShieldEntity.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Boolean> VISIBLE =
            SynchedEntityData.defineId(ShieldEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Integer> LIFE_TIME =
            SynchedEntityData.defineId(ShieldEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<ItemStack> STACK =
            SynchedEntityData.defineId(ShieldEntity.class, EntityDataSerializers.ITEM_STACK);
    /** 主人 UUID 走 TrackedData，客户端渲染器可查询主人实体做位置跟随覆盖 */
    public static final EntityDataAccessor<Optional<UUID>> OWNER_UUID =
            SynchedEntityData.defineId(ShieldEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    /** 跟随插值系数：每 tick 向主人中心靠近的比例，1.0 为完全同步 */
    private static final double FOLLOW_LERP = 0.75;
    /** 适配主人瞬移（如末影珍珠、紫颂果）的容差半径平方，超过则直接同步 */
    private static final double SNAP_DISTANCE_SQ = 36.0;
    /** 弹反射射物时额外保留的动能比例（>1 时更有反弹视觉张力） */
    private static final double PROJECTILE_REFLECT_BOOST = 1.15;

    private Entity owner;
    /** 仅服务端使用的私有缓存；客户端一律通过 {@link #getOwnerID()} / {@link #getOwnerEntity()} 走 TrackedData */
    private UUID ownerID;

    public UUID getOwnerID() {
        // 优先读 TrackedData（客户端 & 服务端都同步），fallback 到私有字段
        UUID synced = this.entityData.get(OWNER_UUID).orElse(null);
        return synced != null ? synced : this.ownerID;
    }

    /** 服务端：直接返回缓存的 owner；客户端：从 TrackedData 中的 UUID 解析，供渲染器做平滑跟随 */
    public Entity getOwnerEntity() {
        if (this.owner != null && !this.owner.isRemoved()) return this.owner;
        UUID id = this.getOwnerID();
        if (id == null) return null;
        Entity resolved = Util.getEntityByUuid(this.level(), id);
        if (resolved != null) this.owner = resolved;
        return resolved;
    }

    public Entity getOwner() { return this.getOwnerEntity(); }

    public void setOwner(Entity owner) {
        this.owner = owner;
        this.ownerID = owner.getUUID();
        this.entityData.set(OWNER_UUID, Optional.of(owner.getUUID()));
    }
    public boolean setOwner(UUID ownerID) {
        this.ownerID = ownerID;
        this.entityData.set(OWNER_UUID, Optional.ofNullable(ownerID));
        this.owner = Util.getEntityByUuid(this.level(), ownerID);
        return this.owner != null;
    }
    public static final String RADIUS_NBT_KEY = "radius";

    public static final String OWNER_NBT_KEY = "Owner";
    public static final String VISIBLE_NBT_KEY = "visible";
    public static final String LIFE_TIME_NBT_KEY = "lifeTime";

    public float getRadius() { return this.entityData.get(RADIUS); }
    public void setRadius(float radius) { this.entityData.set(RADIUS, radius); }
    public boolean visible() { return this.entityData.get(VISIBLE); }
    public void setVisible(boolean visible) { this.entityData.set(VISIBLE, visible); }
    public int getLifeTime() { return this.entityData.get(LIFE_TIME); }
    public void setLifeTime(int lifeTime) { this.entityData.set(LIFE_TIME, lifeTime); }
    public ItemStack getStack() { return this.entityData.get(STACK); }

    public static ShieldEntity spawn(ServerLevel world, Entity owner, float radius, int lifeTime) {
        ShieldEntity shield = ModEntityTypes.SHIELD_ENTITY.create(world);
        if (shield != null) {
            shield.setOwner(owner);
            shield.setRadius(radius);
            shield.setVisible(true);
            // 初始就落在主人中心，避免首 tick 从主人脚下拉到中心的抽猛拖动
            shield.setPos(owner.position().add(0, owner.getBbHeight() / 2.0, 0));
            shield.setLifeTime(lifeTime);
        }
        world.addFreshEntity(shield);
        return shield;
    }

    public ShieldEntity(EntityType<?> type, Level world) {
        super(type, world);
        this.entityData.set(STACK, ModItems.SHIELD_MODEL.getDefaultInstance());
    }

    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;
        ServerLevel world = (ServerLevel) this.level();

        if (!checkOwner()) {
            this.discard();
            return;
        }

        // 跟随主人中心，平滑插值；距离过大（瞬移）时直接同步
        Vec3 target = owner.position().add(0, owner.getBbHeight() / 2.0, 0);
        Vec3 current = this.position();
        if (current.distanceToSqr(target) > SNAP_DISTANCE_SQ) {
            this.setPos(target);
        } else {
            // MC 1.21.1 Yarn 的 Vec3d#lerp 只提供 (double, Vec3d) 重载，这里直接用 MathHelper
            this.setPos(
                    Mth.lerp(FOLLOW_LERP, current.x(), target.x()),
                    Mth.lerp(FOLLOW_LERP, current.y(), target.y()),
                    Mth.lerp(FOLLOW_LERP, current.z(), target.z())
            );
        }

        handleReflection(world);

        if (this.tickCount >= this.getLifeTime()) this.discard();
    }

    /**
     * 弹反与拦截：
     *  - 对所有“向护盾飞来”的实体做完全弹性反射（delta = -2(v·n)n）
     *  - 投射物额外保留 115% 动能，反弹更有视觉冲击力
     *  - AttackMarkerEntity 碰撞时触发已有的 crashAction
     */
    private void handleReflection(ServerLevel world) {
        // 循环外缓存，避免每 tick 重复读取
        final Vec3 ownerVel = this.owner.getDeltaMovement();
        final double shieldRadius = this.getRadius() * 1.5;

        for (Entity entity : Util.getNearEntitiesInBall(this, shieldRadius)) {
            if (entity.getUUID().equals(this.ownerID)) continue;

            Vec3 director = entity.position().subtract(this.position()).normalize();
            Vec3 relativeVel = entity.getDeltaMovement().subtract(ownerVel);
            double towards = director.dot(relativeVel);
            if (towards >= 0) continue; // 背向护盾运动的实体不处理

            Vec3 reflectedDelta = director.scale(towards * -2);
            if (entity instanceof Projectile) {
                // 投射物：反射后适度加速，并转回世界坐标
                Vec3 reflectedVel = relativeVel.add(reflectedDelta).scale(PROJECTILE_REFLECT_BOOST);
                entity.setDeltaMovement(reflectedVel.add(ownerVel));
            } else {
                entity.addDeltaMovement(reflectedDelta);
            }
            // Yarn velocityModified ↔ Mojang hurtMarked（broadcastAndSend 会发回玩家自己的连接；
            // hasImpulse 只广播给追踪者，被反射的玩家/生物自己的客户端收不到新速度）
            entity.hurtMarked = true;

            if (entity instanceof AttackMarkerEntity attackMarkerEntity) {
                attackMarkerEntity.getCrashAction().run(
                        attackMarkerEntity.getUser(), attackMarkerEntity, world);
            }
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(RADIUS, 1F);
        builder.define(VISIBLE, true);
        builder.define(LIFE_TIME, 200);
        builder.define(STACK, ModItems.SHIELD_MODEL.getDefaultInstance());
        builder.define(OWNER_UUID, Optional.empty());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        this.setRadius(nbt.getFloat(RADIUS_NBT_KEY));
        this.entityData.set(VISIBLE, nbt.getBoolean(VISIBLE_NBT_KEY));
        this.setLifeTime(nbt.getInt(LIFE_TIME_NBT_KEY));
        if (nbt.contains(OWNER_NBT_KEY)) {
            this.setOwner(nbt.getUUID(OWNER_NBT_KEY));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        nbt.putFloat(RADIUS_NBT_KEY, this.getRadius());
        nbt.putBoolean(VISIBLE_NBT_KEY, this.entityData.get(VISIBLE));
        nbt.putInt(LIFE_TIME_NBT_KEY, this.getLifeTime());
        if (this.ownerID != null) {
            nbt.putUUID(OWNER_NBT_KEY, this.getOwnerID());
        }
    }

    public boolean checkOwner() {
        // 统一走 TrackedData + 惰性解析，避免只依赖服务端缓存
        if (this.owner != null && !this.owner.isRemoved() && this.owner.isAlive()) return true;
        UUID id = this.getOwnerID();
        if (id == null) return false;
        this.owner = Util.getEntityByUuid(this.level(), id);
        return this.owner != null && !this.owner.isRemoved() && this.owner.isAlive();
    }

    /** 判断实体是否有护盾保护（修了原代码错误将护盾自身 UUID 与 ownerID 对比的 bug） */
    public static boolean hasShield(Entity entity) {
        for (Entity entity1 : Util.getNearEntitiesInCube(entity, 2, e -> e instanceof ShieldEntity)) {
            ShieldEntity shield = (ShieldEntity) entity1;
            if (entity.getUUID().equals(shield.getOwnerID())) {
                return true;
            }
        }
        return false;
    }

    public static Collection<ShieldEntity> getShields(Entity entity) {
        ArrayList<ShieldEntity> shields = new ArrayList<>();
        for (Entity entity1 : Util.getNearEntitiesInCube(entity, 2, e -> e instanceof ShieldEntity)) {
            ShieldEntity shield = (ShieldEntity) entity1;
            if (entity.getUUID().equals(shield.getOwnerID())) {
                shields.add(shield);
            }
        }
        return shields;
    }
}
