package com.blockscepter.entity.type;

// TODO(port): toNbtList(...) 辅助方法在 Fabric 源码中不存在（无处可寻），此处按其调用方式补充一个私有静态实现。
// TODO(port): 保留原代码 bug——writeCustomDataToNbt 中 endPos 也写入了 START_POS_NBT_KEY（与 Fabric 源码一致）。
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class DarkLightningEntity extends Entity {
    private Vec3 startPos;
    private Vec3 endPos;

    public static final String START_POS_NBT_KEY = "start_pos";
    public static final String END_POS_NBT_KEY = "end_pos";

    public DarkLightningEntity(EntityType<?> type, Level world) {
        super(type, world);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        ListTag nbtList1 = nbt.getList(START_POS_NBT_KEY, Tag.TAG_DOUBLE);
        this.startPos = new Vec3(nbtList1.getDouble(0),nbtList1.getDouble(1),nbtList1.getDouble(2));
        ListTag nbtList2 = nbt.getList(END_POS_NBT_KEY, Tag.TAG_DOUBLE);
        this.endPos = new Vec3(nbtList2.getDouble(0),nbtList2.getDouble(1),nbtList2.getDouble(2));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        ListTag nbtList1 = toNbtList(this.startPos.x(),this.startPos.y(),this.startPos.z());
        nbt.put(START_POS_NBT_KEY,nbtList1);
        ListTag nbtList2 = toNbtList(this.endPos.x(),this.endPos.y(),this.endPos.z());
        nbt.put(START_POS_NBT_KEY,nbtList2);
    }

    private static ListTag toNbtList(double x, double y, double z) {
        ListTag nbtList = new ListTag();
        nbtList.add(DoubleTag.valueOf(x));
        nbtList.add(DoubleTag.valueOf(y));
        nbtList.add(DoubleTag.valueOf(z));
        return nbtList;
    }


}
