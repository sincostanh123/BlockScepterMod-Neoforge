package com.blockscepter.entity.type;

import com.blockscepter.Util;
import com.blockscepter.tags.ModBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class GiantSwordEntity extends Entity {

    private Player user;
    private UUID userID;
    private final RelativeCoordinateSystem relativeCoordinate = new RelativeCoordinateSystem();
    private float presetPitch;
    public static final double LIFE_TIME = 15;

    public static final String USER_NBT_KEY = "Owner";


    public UUID getUserID() {return userID;}
    public Player getUser(){return this.user;}
    public void setUser(Player player) {
        this.user = player;
        this.userID = player.getUUID();
    }

    public void setPresetRotation(Vec3 rotationVec){
        this.setRot((float) Util.getYawDeg(rotationVec), (float) Util.getPitchDeg(rotationVec) - 90);
        this.presetPitch = (float) Util.getPitchDeg(rotationVec);
    }

    @Override
    public void tick(){
        if(this.level().isClientSide)return;
        ServerLevel world = (ServerLevel) level();
        for(int i=0;i<3;i++){
            this.setXRot(this.rotatePitch((this.tickCount + i/3.0) / LIFE_TIME));
            this.updateRelativeCoordinate();
            destroyBlockAndEntity();
        }
        if(this.tickCount>=LIFE_TIME)this.discard();
    }


    public GiantSwordEntity(EntityType<?> type, Level world) {
        super(type, world);
    }

    @Override
    protected AABB makeBoundingBox(){
        return new AABB(getX()-SwordModel.HALF_THICKNESS,getY()-SwordModel.HALF_WIDTH,getZ()-SwordModel.BACK_LENGTH,
                getX()+SwordModel.HALF_THICKNESS,getY()+SwordModel.HALF_WIDTH,getZ()+SwordModel.FORMER_LENGTH);
    }

    @Override
    public boolean shouldRender(double x, double y, double z){return true;}


    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        this.userID = nbt.getUUID(USER_NBT_KEY);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        nbt.putUUID(USER_NBT_KEY,this.userID);
    }



    public void updateRelativeCoordinate(){
        this.relativeCoordinate.origin = Util.absVecFromRelativeVec(this.position(),this.getLookAngle(),
                new Vec3(-SwordModel.HALF_THICKNESS,-SwordModel.HALF_WIDTH,-SwordModel.BACK_LENGTH));
        this.relativeCoordinate.relativeX = Util.absVecFromRelativeVec(Vec3.ZERO,this.getLookAngle(), new Vec3(1,0,0));
        this.relativeCoordinate.relativeY = Util.absVecFromRelativeVec(Vec3.ZERO,this.getLookAngle(), new Vec3(0,1,0));
        this.relativeCoordinate.relativeZ = Util.absVecFromRelativeVec(Vec3.ZERO,this.getLookAngle(), new Vec3(0,0,1));
    }

    public void destroyBlockAndEntity(){
        BlockPos corner1 = Util.blockPosFromVec(this.position().add(-SwordModel.FORMER_LENGTH-1,-SwordModel.FORMER_LENGTH-1,-SwordModel.FORMER_LENGTH-1));
        BlockPos corner2 = Util.blockPosFromVec(this.position().add(SwordModel.FORMER_LENGTH+1,SwordModel.FORMER_LENGTH+1,SwordModel.FORMER_LENGTH+1));
        AABB box = new AABB(corner1.getX(),corner1.getY(),corner1.getZ(),corner2.getX(),corner2.getY(),corner2.getZ());

        int counter=0;
        for(BlockPos blockPos : BlockPos.betweenClosed(corner1,corner2)){
            BlockState blockState = this.level().getBlockState(blockPos);
            if(blockState.isAir() || blockState.is(ModBlockTags.UNBREAKABLE_BLOCK))continue;
            if(this.isInModel(blockPos.getCenter(),true)) {
                level().destroyBlock(blockPos,true,this.user,3);
                counter++;
            }
        }

        for(Entity entity : level().getEntities(this,box)){
            if(entity.getUUID().equals(this.userID))continue;
            if(this.isInModel(entity.position(),false) || this.isInModel(entity.getEyePosition(),false)) {
                entity.hurt(new DamageSource(level().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DamageTypes.GENERIC),this.user),100);
            }
        }

    }

    public boolean isInModel(Vec3 point, boolean isBlock){
        Vec3 distance = point.subtract(this.relativeCoordinate.origin);
        double x = distance.dot(this.relativeCoordinate.relativeX);
        double y = distance.dot(this.relativeCoordinate.relativeY);
        double z = distance.dot(this.relativeCoordinate.relativeZ);
        if(isBlock){
            return (x < SwordModel.THICKNESS+0.5 && x > -0.5)
                    && (y < SwordModel.WIDTH+1.5 && y > -1.5)
                    && (z < SwordModel.LENGTH+0.5 && z > -0.5);
        }else {
            return (x < SwordModel.THICKNESS+1 && x > -1)
                    && (y < SwordModel.WIDTH+1.5 && y > -1.5)
                    && (z < SwordModel.LENGTH+0.5 && z > -0.5);
        }
    }

    public float rotatePitch(double delta){
        double out = ( 1 + Math.sin(Math.PI * (delta - 0.5))) / 2;
        return (float) (out * 270 + this.presetPitch - 90);
    }

    public static class SwordModel{
        public static final double HALF_THICKNESS = 0.5;
        public static final double HALF_WIDTH = 1.5;
        public static final double FORMER_LENGTH = 11;
        public static final double BACK_LENGTH = 2;

        public static final double THICKNESS = 2 * HALF_THICKNESS;
        public static final double WIDTH = 2 * HALF_THICKNESS;
        public static final double LENGTH = FORMER_LENGTH + BACK_LENGTH;
    }

    public static class RelativeCoordinateSystem {
        public Vec3 origin;
        public Vec3 relativeX;
        public Vec3 relativeY;
        public Vec3 relativeZ;

        public Vec3 of(double x, double y, double z) {
            return origin.add(relativeX.scale(x)).add(relativeY.scale(y)).add(relativeZ.scale(z));
        }

        public Vec3 of(Vec3 vec){
            return of(vec.x(),vec.y(),vec.z());
        }

    }

}
