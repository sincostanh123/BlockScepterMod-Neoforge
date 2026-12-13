package com.blockscepter.entity.type;

import com.blockscepter.Util;
import com.blockscepter.entity.ModEntityTypes;
import com.blockscepter.entity.type.attack_marker.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class WeaponAttackerEntity extends AttackMarkerEntity{
    private static final EntityDataAccessor<ItemStack> ITEM_STACK =
            SynchedEntityData.defineId(WeaponAttackerEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final String ITEM_NBT_KEY = "Item";

    public static final PassAction WEAPON_ON_PASSING_FUNC = ((user1, attackMarker, world) -> {
        WeaponAttackerEntity weaponMarker = (WeaponAttackerEntity) attackMarker;
        for(Entity entity : Util.getNearEntitiesInCube(attackMarker,0.5)){
            if(!(entity instanceof LivingEntity livingEntity)) continue;
            entity.hurt(new DamageSource(world.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DamageTypes.GENERIC),user1),
                    Util.calculateDamage(user1,weaponMarker.getItemStack(),livingEntity,false));
        }
    });


    public ItemStack getItemStack(){return this.entityData.get(ITEM_STACK);}
    public void setItemStack(ItemStack itemStack){this.entityData.set(ITEM_STACK,itemStack);}
    public void setItemStack(Item item){this.entityData.set(ITEM_STACK,item.getDefaultInstance());}

    public static WeaponAttackerEntity spawn(
            ServerLevel world, Player user, Vec3 pos,Vec3 rotationVec,int v,int remainingTick,
            ItemStack itemStack, AttackMarkerType attackerType
            ){
        WeaponAttackerEntity weaponMarker = ModEntityTypes.WEAPON_MARKER_ENTITY.create(world);
        if(weaponMarker!=null){
            weaponMarker.userID = user.getUUID();
            weaponMarker.setUser(user);
            weaponMarker.remainingTick = remainingTick;
            weaponMarker.setPos(pos.x(),pos.y(),pos.z());
            weaponMarker.setRot((float) Util.getYawDeg(rotationVec), (float) Util.getPitchDeg(rotationVec));
            weaponMarker.v = v;
            weaponMarker.setBlockState(Blocks.AIR);
            weaponMarker.attackerType = attackerType;
            weaponMarker.setItemStack(itemStack);
        }
        world.addFreshEntity(weaponMarker);
        return weaponMarker;
    }
    public static WeaponAttackerEntity spawn(
            ServerLevel world, Player user, Vec3 pos,Vec3 rotationVec,int v,int remainingTick,ItemStack itemStack
            ){
        WeaponAttackerEntity weaponMarker = ModEntityTypes.WEAPON_MARKER_ENTITY.create(world);
        if(weaponMarker!=null){
            weaponMarker.userID = user.getUUID();
            weaponMarker.setUser(user);
            weaponMarker.remainingTick = remainingTick;
            weaponMarker.setPos(pos.x(),pos.y(),pos.z());
            weaponMarker.setRot((float) Util.getYawDeg(rotationVec), (float) Util.getPitchDeg(rotationVec));
            weaponMarker.v = v;
            weaponMarker.setBlockState(Blocks.AIR);
            weaponMarker.attackerType = AttackMarkerTypes.WEAPON_MARKER;
            weaponMarker.setItemStack(itemStack);
        }
        world.addFreshEntity(weaponMarker);
        return weaponMarker;
    }
    public static WeaponAttackerEntity spawn(
            ServerLevel world, Player user, Vec3 pos,Vec3 rotationVec,int v,int remainingTick,Item item
    ){
        return spawn(world,user,pos,rotationVec,v,remainingTick,item.getDefaultInstance());
    }

    public WeaponAttackerEntity(EntityType<?> entityType, Level world) {
        super(entityType, world);
        this.setItemStack(Items.WOODEN_SWORD);
        this.attackerType = AttackMarkerTypes.WEAPON_MARKER;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ITEM_STACK,new ItemStack(Items.WOODEN_SWORD));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains(ITEM_NBT_KEY, Tag.TAG_COMPOUND)) {
            CompoundTag nbtCompound = nbt.getCompound(ITEM_NBT_KEY);
            this.setItemStack(ItemStack.parse(this.registryAccess(), nbtCompound).orElse(ItemStack.EMPTY));
        } else {
            this.setItemStack(ItemStack.EMPTY);
        }

    }
    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        if (!this.getItemStack().isEmpty()) {
            nbt.put(ITEM_NBT_KEY, this.getItemStack().saveOptional(this.registryAccess()));
        }
    }

}
