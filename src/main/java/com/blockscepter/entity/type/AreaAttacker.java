package com.blockscepter.entity.type;

import com.blockscepter.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class AreaAttacker extends Entity {
    private int age = 0;
    private int lifeTime = 80;
    private Player user = null;
    private static final EntityDataAccessor<Float> MAX_RADIUS =
            SynchedEntityData.defineId(AreaAttacker.class, EntityDataSerializers.FLOAT);
    protected Random randomSeed = new Random(this.uuid.getMostSignificantBits()-this.uuid.getLeastSignificantBits());
    private static final int waitingTicks=80;
    public static final String AGE_NBT_KEY = "age";
    public static final String LIFE_TIME_NBT_KEY = "lifeTime";
    public static final String MAX_RADIUS_NBT_KEY = "maxRadius";

    public int getAge() {return age;}
    public void setAge(int age) {this.age = age;}

    public int getLifeTime() {return lifeTime;}
    public void setLifeTime(int lifeTime) {this.lifeTime = lifeTime;}

    public float getMaxRadius() {return this.entityData.get(MAX_RADIUS);}
    public void setMaxRadius(float radius) {this.entityData.set(MAX_RADIUS,radius);}

    public Player getUser(){return this.user;}
    public void setUser(Player player){this.user = player;}

    public AreaAttacker(EntityType<?> type, Level world) {
        super(type, world);
        this.setMaxRadius(50F);
    }

    @Override
    public void tick(){
        if(this.level().isClientSide)return;
        if(this.age%15==0 && this.age >= 15 && this.age<lifeTime){
            for(int i=0;i<10;i++){
                AttackEntities.spawnTnt((ServerLevel) this.level(),this.user,randomPos());
            }
            for(int i=0;i<20;i++){
                AttackEntities.spawnTrident((ServerLevel) this.level(),this.user,randomPos(),this.attackerCmdTag());
                AttackEntities.spawnPotion((ServerLevel) this.level(),this.user,randomPos());
                AttackEntities.spawnWitherSkull((ServerLevel) this.level(),this.user,randomPos(),false);
            }
            for(int i=0;i<30;i++){
                AttackEntities.spawnArrow((ServerLevel) this.level(),this.user,randomPos(),this.attackerCmdTag());
            }
            for(int i=0;i<10;i++){
                AttackEntities.spawnWitherSkull((ServerLevel) this.level(),this.user,randomPos(),true);
                AttackEntities.spawnAnvil((ServerLevel) this.level(),this.user,randomPos());
                AttackEntities.spawnFireBall((ServerLevel) this.level(),this.user,randomPos());
            }
            for(int i=0;i<3;i++){
                AttackEntities.spawnLightning((ServerLevel) this.level(),this.user,randomPos());
            }

        }
        this.age++;
        if(age>=this.lifeTime+waitingTicks){
            Util.executeCommand(this.getServer(), String.format("kill @e[type=!player,tag=%s]", this.attackerCmdTag()));
            this.discard();
        }
    }


    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(MAX_RADIUS,50F);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        this.setAge(nbt.getInt(AGE_NBT_KEY));
        this.setLifeTime(nbt.getInt(LIFE_TIME_NBT_KEY));
        this.setMaxRadius(nbt.getFloat(MAX_RADIUS_NBT_KEY));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        nbt.putInt(AGE_NBT_KEY,this.getAge());
        nbt.putInt(LIFE_TIME_NBT_KEY,this.getLifeTime());
        nbt.putFloat(MAX_RADIUS_NBT_KEY,this.getMaxRadius());
    }

    private Vec3 randomPos(){
        double radius = this.getMaxRadius();
        Random random1 = new Random();
        Random random2 = new Random();
        double r = random1.nextDouble(0,1) * radius;
        double angle = random2.nextDouble(0,1)*360;
        double h = random1.nextDouble(-5,5);
        return new Vec3(this.getX()+r*Math.cos(angle),this.getY()+h,this.getZ()+r*Math.sin(angle));


    }

    public String attackerCmdTag(){
        return "blockscepter.creation_func.area_attack."+this.getStringUUID();
    }

    public static class AttackEntities{
        private static final ItemStack potionItem = new ItemStack(Items.SPLASH_POTION);
        static{
            List<MobEffectInstance> customEffects = new ArrayList<>();
            for(Holder<MobEffect> effect : Util.NEGATIVE_EFFECTS){
                if(effect == MobEffects.LEVITATION){
                    //customEffects.add(new MobEffectInstance(effect,80,1));
                    continue;
                }
                customEffects.add(new MobEffectInstance(effect,3600,2));
            }
            PotionContents component = new PotionContents(
                    Optional.empty(),
                    Optional.of(0xFFFFFF),
                    customEffects
            );
            potionItem.set(DataComponents.POTION_CONTENTS, component);
        }


        public static void spawnPotion(ServerLevel world,Player user,Vec3 pos){
            ThrownPotion potion = EntityType.POTION.create(world);
            if (potion != null) {
                potion.setItem(potionItem);
                potion.setPos(pos);
                if(user!=null) potion.setOwner(user);
                potion.setDeltaMovement(0,-2,0);
            }
            world.addFreshEntity(potion);
        }
        public static void spawnTnt(ServerLevel world, Player user, Vec3 pos){
            PrimedTnt tnt;
            if(user!=null) {
                tnt = new PrimedTnt(world, pos.x(), pos.y(), pos.z(), user);
            }else {
                tnt = EntityType.TNT.create(world);
            }
            if (tnt != null) {
                tnt.setDeltaMovement(0,-1,0);
                tnt.setFuse(45);
            }
            world.addFreshEntity(tnt);
        }
        public static void spawnFireBall(ServerLevel world, Player user, Vec3 pos){
            LargeFireball fireball;
            if(user!=null){
                fireball = new LargeFireball(world,user,new Vec3(0,-2,0),4);
                fireball.setPos(pos);
            }else {
                fireball = EntityType.FIREBALL.create(world);
                CompoundTag nbt = new CompoundTag();
                nbt.putByte("ExplosionPower", (byte) 4);
                if (fireball != null) {
                    fireball.readAdditionalSaveData(nbt);
                    fireball.setPos(pos);
                    fireball.setDeltaMovement(0,-2,0);
                }
            }
            world.addFreshEntity(fireball);
        }
        public static void spawnWitherSkull(ServerLevel world,Player user,Vec3 pos,boolean isBlue){
            WitherSkull skull = EntityType.WITHER_SKULL.create(world);
            if (skull != null) {
                skull.setPos(pos);
                if(isBlue){
                    skull.setDangerous(true);
                    skull.setDeltaMovement(0,-15,0);
                }
                else {
                    skull.setDeltaMovement(0,-5,0);
                }
                if(user!=null) skull.setOwner(user);
                world.addFreshEntity(skull);
            }
        }
        public static void spawnLightning(ServerLevel world, Player user, Vec3 pos){
            for(int i=0;i<50;i++){
                if(!world.getBlockState(Util.blockPosFromVec(pos).below(i)).is(Blocks.AIR)){
                    EntityType.LIGHTNING_BOLT.spawn(world, Util.blockPosFromVec(pos).below(i), MobSpawnType.EVENT);
                    break;
                }
            }
        }
        public static void spawnAnvil(ServerLevel world, Player user, Vec3 pos){
            BlockPos blockPos = Util.blockPosFromVec(pos);
            for(int i=-1;i<=1;i++){
                for(int j=-1;j<=1;j++){
                    FallingBlockEntity fallingBlock = FallingBlockEntity.fall(
                            world,blockPos.offset(i,0,j), Blocks.DAMAGED_ANVIL.defaultBlockState()
                    );
                    fallingBlock.setHurtsEntities(40,40);
                    //fallingBlock.setVelocity(0,-2,0);
                    world.addFreshEntity(fallingBlock);
                }
            }
        }
        public static void spawnArrow(ServerLevel world, Player user, Vec3 pos, String cmdTag){
            Arrow arrow = EntityType.ARROW.create(world);
            if(arrow!=null){
                arrow.setDeltaMovement(0,-5,0);
                arrow.setPos(pos);
                if(user!=null) arrow.setOwner(user);
                arrow.addTag(cmdTag);
                arrow.igniteForTicks(100);
                arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
//                NbtCompound nbt = new NbtCompound();
//                nbt.putBoolean("pickup",false);
//                arrow.readNbt(nbt);
            }
            world.addFreshEntity(arrow);
        }
        public static void spawnTrident(ServerLevel world, Player user, Vec3 pos, String cmdTag){
            ThrownTrident trident;
            if(user!=null) {
                trident = new ThrownTrident(world,user,new ItemStack(Items.TRIDENT));
            }else {
                trident = new ThrownTrident(world,pos.x(),pos.y(),pos.z(),new ItemStack(Items.TRIDENT));
            }
            trident.setPos(pos);
            trident.setDeltaMovement(0, -4, 0);
            if (user != null) trident.setOwner(user);
            trident.addTag(cmdTag);
            //trident.pickupType = PersistentProjectileEntity.PickupPermission.DISALLOWED;
            CompoundTag nbt = new CompoundTag();
            nbt.putBoolean("pickup",false);
            trident.readAdditionalSaveData(nbt);
            world.addFreshEntity(trident);
        }

    }
}
