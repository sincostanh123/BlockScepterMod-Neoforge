package com.blockscepter.entity.type;

import com.blockscepter.Util;
import com.blockscepter.entity.ModEntityTypes;
import com.blockscepter.entity.type.attack_marker.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;


public class AttackMarkerEntity extends Entity {
    protected int remainingTick = -1;
    protected int v = 0;
    protected AttackMarkerType attackerType = AttackMarkerTypes.DEFAULT;
    protected UUID userID;
    protected Player user;
    public int pastDistance=0;
    private static final EntityDataAccessor<BlockState> BLOCK_STATE =
            SynchedEntityData.defineId(AttackMarkerEntity.class, EntityDataSerializers.BLOCK_STATE);

    protected static final String REMAINING_TICK_NBT_KEY = "remainingTick";
    protected static final String OWNER_NBT_KEY = "Owner";
    protected static final String V_NBT_KEY = "v";
    protected static final String ATTACKER_TYPE_NBT_KEY = "attacker_type";



    public AttackMarkerEntity(EntityType<?> entityType, Level world) {
        super(entityType, world);
    }

    public BlockState getBlockState() {
        return this.entityData.get(BLOCK_STATE);
    }
    public void setBlockState(BlockState blockState) {
        this.entityData.set(BLOCK_STATE,blockState);
        //this.blockState = blockState;
    }
    public void setBlockState(Block block){
        this.entityData.set(BLOCK_STATE,block.defaultBlockState());
    }

    public CrashDetector getCrashDetector(){return this.attackerType.crashDetector;}
    public void setCrashDetector(CrashDetector isCrashed){this.attackerType.crashDetector = isCrashed;}

    public PassAction getPassAction(){return this.attackerType.passAction;}
    public void setPassAction(PassAction onPassing){this.attackerType.passAction = onPassing;}

    public CrashAction getCrashAction(){return this.attackerType.crashAction;}
    public void setCrashAction(CrashAction onCrashing){this.attackerType.crashAction = onCrashing;}

    public int getRemainingTick(){return this.remainingTick;}
    public void setRemainingTick(int remainingTick){this.remainingTick = remainingTick;}

    public UUID getUserID(){return this.userID;}
    public void setUserID(UUID userID){this.userID = userID;}
    public void setUserID(Player user){this.userID = user.getUUID();}

    public int getV(){return this.v;}
    public void setV(int v){this.v = v;}

    public Player getUser() {return user;}
    public void setUser(Player user) {
        this.user = user;
        this.userID=user.getUUID();
    }

    public int getPastDistance() {return this.pastDistance;}

    public void setRotation(Vec3 rotationVec3d){
        this.setRot((float) Util.getYawDeg(rotationVec3d), (float) Util.getPitchDeg(rotationVec3d));
    }

    public static AttackMarkerEntity spawn(
            ServerLevel world, Vec3 Pos, Vec3 rotation,int v,int remainingTick, Player user,AttackMarkerType type
    ){
        AttackMarkerEntity attackMarker =
                ModEntityTypes.ATTACK_MARKER.create(world);
        if (attackMarker != null) {
            attackMarker.userID = user.getUUID();
            attackMarker.setUser(user);
            attackMarker.remainingTick = remainingTick;
            attackMarker.setPos(Pos.x(),Pos.y(),Pos.z());
            attackMarker.setRot((float) Util.getYawDeg(rotation), (float) Util.getPitchDeg(rotation));
            attackMarker.v = v;
            attackMarker.attackerType = type;
            attackMarker.entityData.set(BLOCK_STATE,type.blockState);
        }
        world.addFreshEntity(attackMarker);
        return attackMarker;
    }
    public static AttackMarkerEntity spawn(
            ServerLevel world, Vec3 Pos, Vec3 rotation, int v, int remainingTick, Player user, BlockState blockState,
            CrashDetector isCrashed, PassAction onPassing, CrashAction onCrashing
    ) {
        return spawn(world,Pos,rotation,v,remainingTick,user,new AttackMarkerType(blockState,isCrashed,onPassing,onCrashing));
    }
    public static AttackMarkerEntity spawn(
            ServerLevel world, Vec3 Pos, Vec3 rotation,int v,int remainingTick, Player user,BlockState blockState
            ) {
        return spawn(world, Pos, rotation, v, remainingTick, user,blockState, CrashDetector.EMPTY, PassAction.EMPTY, CrashAction.EMPTY);
    }
    public static AttackMarkerEntity spawn(
            ServerLevel world, Vec3 Pos, Vec3 rotation,int v,int remainingTick, Player user,Block block
    ) {
        return spawn(world, Pos, rotation, v, remainingTick, user,block.defaultBlockState());
    }


    public static AttackMarkerEntity spawn(
            ServerLevel world, Vec3 Pos, Vec3 rotation,int v,int remainingTick, Player user
    ) {
        return spawn(world,Pos,rotation,v,remainingTick,user,Blocks.AIR.defaultBlockState());
    }


    public static AttackMarkerEntity spawn(
            Player player, double distance,int v,int remainingTick, AttackMarkerType type
    ) {
        return spawn(
                (ServerLevel) player.level(),player.getEyePosition().add(player.getLookAngle().scale(distance)),
                player.getLookAngle(),v,remainingTick,player,type
        );
    }

    @Override
    public void tick(){
        if(this.remainingTick>=0)this.remainingTick--;
        boolean isCrashed = false;
        for(int i=1;i<=this.v;i++)
        {
            // discard() 只是打标记，本 tick 结束才真正移除；不加这个守卫时，
            // crash 后循环剩余迭代仍会重复执行 crashAction
            // （TNT_ATTACKER 曾一次撞击叠出最多 v 个同点 TNT）。
            if (this.isRemoved()) break;
            if (this.getCrashDetector() != null) {
                isCrashed = this.getCrashDetector().test(this) || this.remainingTick==0;
                //Util.tell(user,"now is "+(isCrashed?"crashed.":"not crashed."));
            }
            if (!isCrashed && this.getPassAction() != null) {
                this.setPos(this.position().add(this.getLookAngle().normalize()));
                this.pastDistance++;
                this.getPassAction().run(this.user, this, (ServerLevel) this.level());
            } else if (isCrashed && this.getCrashAction() != null) {
                this.getCrashAction().run(this.user, this, (ServerLevel) this.level());
            }
        }
        if(this.remainingTick == 0)this.discard();
    }
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(BLOCK_STATE,Blocks.AIR.defaultBlockState());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        this.setRemainingTick(nbt.getInt(REMAINING_TICK_NBT_KEY));
        this.setV(nbt.getInt(V_NBT_KEY));
        if(nbt.contains(OWNER_NBT_KEY)) {
            this.setUserID(nbt.getUUID(OWNER_NBT_KEY));
            this.user = this.level().getPlayerByUUID(this.userID);
            if(this.user==null)this.discard();
        }
        this.attackerType = AttackMarkerTypes.getTypeOf(ResourceLocation.tryParse(nbt.getString(ATTACKER_TYPE_NBT_KEY)));
        this.entityData.set(BLOCK_STATE,this.attackerType.blockState);
    }
    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        nbt.putInt(REMAINING_TICK_NBT_KEY,this.getRemainingTick());
        nbt.putInt(V_NBT_KEY,this.getV());
        if(this.user!=null) {
            nbt.putUUID(OWNER_NBT_KEY, this.getUserID());
        }
        nbt.putString(ATTACKER_TYPE_NBT_KEY,this.attackerType.id.toString());
    }

    public static AttackMarkerEntity spawnBlockAttacker(
            Player player, double distance,int v,int remainingTick,Block block,float damage,
            boolean hasTrace, boolean isRemain, PassAction besideDamage, CrashAction besideRemove
    ){
        BlockState setBlock = (hasTrace ? block.defaultBlockState() : Blocks.AIR.defaultBlockState());
        AttackMarkerEntity attackMarker = spawn(
                (ServerLevel) player.level(),player.getEyePosition().add(player.getLookAngle().scale(distance)),
                player.getLookAngle(),v,remainingTick,player,block.defaultBlockState()
        );
        attackMarker.setCrashDetector(CrashDetector.crashOnBlockHarderThan(block));
        attackMarker.setPassAction((user1, attackMarker1, world1) -> {
            for(Entity entity : Util.getNearEntitiesInCube(attackMarker1,1)){
                if(entity.getUUID().equals(attackMarker1.getUserID()))continue;
                entity.hurt(new DamageSource(world1.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DamageTypes.GENERIC), user1), damage);
            }
            BlockPos lastBlockPos =
                    Util.blockPosFromVec(attackMarker1.position().add(attackMarker1.getLookAngle().scale(-1)));

            world1.setBlockAndUpdate(attackMarker1.blockPosition(),setBlock);
            world1.setBlockAndUpdate(lastBlockPos,setBlock);
            besideDamage.run(user1,attackMarker1,world1);
        });
        attackMarker.setCrashAction((user1, attackMarker1, world1) -> {
            besideRemove.run(user1,attackMarker1,world1);
            if(isRemain) world1.setBlockAndUpdate(attackMarker1.blockPosition(),block.defaultBlockState());
            attackMarker1.discard();
        });
        return attackMarker;
    }

}
