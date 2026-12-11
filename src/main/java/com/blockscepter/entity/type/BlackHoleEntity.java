package com.blockscepter.entity.type;

import com.blockscepter.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;


public class BlackHoleEntity extends Entity {

    private static final float attractionEntityRangeRatio = 8;
    private static final float attractionBlockRangeBonus = 10;
    private static final float attractionForceRatio = 0.5F;
    private static final float radiusEntityRatio = 0.05F;
    private static final float radiusBlockRatio = 0.0005F;
    public static final float MAX_RADIUS=40;
    private static final EntityDataAccessor<Float> RADIUS =
            SynchedEntityData.defineId(BlackHoleEntity.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Boolean> ACTIVE =
            SynchedEntityData.defineId(BlackHoleEntity.class,EntityDataSerializers.BOOLEAN);
    //public long age = 0;
    public long swallowedEntities = 0;
    public long swallowedBlocks = 0;


    public static final String SWALLOWED_ENTITIES_NBT_KEY = "swallowedEntities";
    public static final String SWALLOWED_BLOCKS_NBT_KEY = "swallowedBlocks";
    private static final String RADIUS_NBT_KEY = "radius";
    private static final String ACTIVE_NBT_KEY = "active";


    public BlackHoleEntity(EntityType<? extends BlackHoleEntity> type, Level world) {
        super(type, world);
        this.setNoGravity(true);
        this.setInvulnerable(true);
        this.setRadius(1);
        this.setActive(true);
        this.setActive(false);

    }

    public float getRadius(){return this.entityData.get(RADIUS);}
    public void setRadius(float newRadius){this.entityData.set(RADIUS,Math.min(newRadius,MAX_RADIUS));}

    public boolean isActive(){return this.entityData.get(ACTIVE);}
    public void setActive(boolean active){this.entityData.set(ACTIVE,active);}

    // 重要：设置碰撞箱尺寸
    @Override
    protected AABB makeBoundingBox(){
        float halfSize = getRadius() / 2;
        return new AABB(
                getX() - halfSize, getY() - halfSize, getZ() - halfSize,
                getX() + halfSize, getY() + halfSize, getZ() + halfSize
        );
    }



    @Override
    public boolean shouldRender(double x, double y, double z){return true;}

    /**
     * 原版 Entity#canHit() 基类默认返回 false，准星 raycast 选不中实体
     * 就不会发送攻击包，AttackEntityCallback 也就永远不会触发。
     * 创世神模式需要左键黑洞使其消散（CreatorFuncs#attackingEntity），
     * 这里放开选中判定；伤害层面仍由 setInvulnerable(true) 保护。
     */
    @Override
    public boolean isPickable(){return true;}

    @Override
    public void tick(){
        if(!this.isActive())return;
        super.tick();
        this.setRemainingFireTicks(-1);
        attractEntities();
        if(this.level().isClientSide)return;
        this.setPos(this.position().add(this.getDeltaMovement()));

        if(this.tickCount%20==0){
            attractBlocks();
        }
    }

    @Override
    public boolean updateFluidHeightAndDoFluidPushing(TagKey<Fluid> tag, double speed){
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        this.setRadius(nbt.getFloat(RADIUS_NBT_KEY));
        this.swallowedBlocks = nbt.getLong(SWALLOWED_BLOCKS_NBT_KEY);
        this.swallowedEntities = nbt.getLong(SWALLOWED_ENTITIES_NBT_KEY);
        this.setActive(nbt.getBoolean(ACTIVE_NBT_KEY));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        nbt.putFloat(RADIUS_NBT_KEY,this.getRadius());
        nbt.putLong(SWALLOWED_ENTITIES_NBT_KEY,this.swallowedEntities);
        nbt.putLong(SWALLOWED_BLOCKS_NBT_KEY,this.swallowedBlocks);
        nbt.putBoolean(ACTIVE_NBT_KEY,this.isActive());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(RADIUS,1.0F);
        builder.define(ACTIVE,true);
    }


    public void grow(float bonus){
        float r = this.getRadius();
        double pow = 2;
        if(r<10)pow=1;
        else if(r<30) pow=1.5;
        float newRadius = (float) Math.pow(Math.pow(this.getRadius(),pow)+bonus,1.0/pow);
        this.setRadius(newRadius);
    }

    private void attractEntities(){
        final float radius = getRadius();
        final float attractionRange = radius * attractionEntityRangeRatio;
        // 预计算平方，范围判定无需 sqrt
        final double attractionRangeSq = (double) attractionRange * attractionRange;
        final double radiusSq = (double) radius * radius;

        AABB area = new AABB(
                getX() - attractionRange, getY() - attractionRange, getZ() - attractionRange,
                getX() + attractionRange, getY() + attractionRange, getZ() + attractionRange
        );
        for (Entity entity : level().getEntities(this, area)) {
            double distSq = entity.distanceToSqr(this);
            if (distSq > attractionRangeSq) continue;

            float health = 1F;
            if (entity instanceof LivingEntity living) health = living.getHealth();

            if (entity instanceof Player player) {
                if (player.isCreative()) continue;
                if (player.getItemInHand(InteractionHand.MAIN_HAND).is(ModItems.CREATION_SCEPTER)) continue;
            }

            // 只在力计算时调用一次 sqrt
            double d = Math.sqrt(distSq);
            Vec3 direction = this.position().subtract(entity.position());
            double forceScale = attractionForceRatio * radius / Math.max(d, radius);
            entity.setDeltaMovement(entity.getDeltaMovement().add(direction.scale(forceScale)));

            // 吞噬判定：直接用平方距离，无需重复 sqrt
            if (distSq < radiusSq) {
                switch (entity) {
                    case Player player -> {
                        entity.hurt(damageSources().fellOutOfWorld(), 5);
                        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 400));
                    }
                    case BlackHoleEntity blackHoleEntity -> {
                        if (radius >= blackHoleEntity.getRadius()) {
                            this.grow(blackHoleEntity.getRadius());
                            this.swallowedEntities += blackHoleEntity.swallowedEntities;
                            this.swallowedBlocks += blackHoleEntity.swallowedBlocks;
                            Vec3 velocity = this.getDeltaMovement()
                                    .scale(radius)
                                    .add(blackHoleEntity.getDeltaMovement().scale(blackHoleEntity.getRadius()))
                                    .scale(1 / (radius + blackHoleEntity.getRadius()));
                            this.setDeltaMovement(velocity);
                            blackHoleEntity.discard();
                        }
                    }
                    case FallingBlockEntity blockEntity -> {
                        float hardness = blockEntity.getBlockState().getBlock().getExplosionResistance();
                        this.grow((hardness >= 0 ? hardness : 80F) * radiusBlockRatio);
                        blockEntity.discard();
                        this.swallowedBlocks++;
                    }
                    default -> {
                        entity.discard();
                        this.grow(health * radiusEntityRatio);
                        this.swallowedEntities++;
                    }
                }
            }
        }
    }

    private void attractBlocks() {
        final float radius = this.getRadius();
        final double radiusSq = (double) radius * radius;
        final int range = Mth.floor(radius + attractionBlockRangeBonus * (1 + radius / MAX_RADIUS));
        final double rangeSq = (double) range * range;
        final BlockPos center = this.blockPosition();
        final ServerLevel world = (ServerLevel) this.level();
        final int minY = world.getMinBuildHeight();
        final int maxY = minY + world.getHeight();

        for (int i = -range; i <= range; i++) {
            final long i2 = (long) i * i;
            for (int k = -range; k <= range; k++) {
                final long xzSq = i2 + (long) k * k;
                // XZ 平面剪枝：整条 Y 柱都在球外，直接跳过
                if (xzSq > rangeSq) continue;

                for (int j = -range; j <= range; j++) {
                    final double distSq = xzSq + (long) j * j;
                    if (distSq > rangeSq) continue;

                    final BlockPos pos = center.offset(i, j, k);
                    final int py = pos.getY();
                    if (py < minY || py >= maxY) continue;

                    final BlockState state = world.getBlockState(pos);
                    if (state.isAir()) continue;
                    if(state.getBlock() instanceof LiquidBlock){
                        // TODO(port): 原版流体 API 变更——yarn 的 getLevel()!=15（满源方块）在本版本对应 isSource()。
                        if(!state.getFluidState().isSource())continue;
                    }

                    if (distSq < radiusSq) {
                        // 球心内：20% 概率逐块吸收
//                        if (this.random.nextDouble() >= 0.2) continue;
                        world.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                        this.grow(state.getBlock().getExplosionResistance() * radiusBlockRatio);
                        this.swallowedBlocks++;
                    } else {
                        // 球壳外层：距离越远吸收率越低
                        final double r = Math.sqrt(distSq);
                        if (this.random.nextDouble() >= 0.2 / r) continue;
                        world.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                        // 小黑洞优先产生坠落方块，增加视觉效果
                        float fallingChance = Math.min(1.0F, Math.max(0.5F, 2.0F / radius));
                        if (radius < 20 && this.random.nextDouble() < fallingChance) {
                            world.addFreshEntity(FallingBlockEntity.fall(world, pos, state));
                            continue;
                        }
                        this.grow(state.getBlock().getExplosionResistance() * radiusBlockRatio);
                    }
                }
            }
        }
    }
}
