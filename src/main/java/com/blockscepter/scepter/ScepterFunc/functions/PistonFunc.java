package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvents;

//对应数据包 scepter_use/piston：把准星对准的实体朝玩家方向击退 5 格
public class PistonFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        double range = player.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE);
        //1.21.1 的 Entity.raycast 只检测方块（对准实体也返回 BlockHitResult），
        //要用含实体检测的 Util.raycastEntity 才能拿到准星对准的实体；过滤掉物品实体（同数据包 @e[type=!item]）
        Entity target = Util.raycastEntity(player, range, 0, entity -> !(entity instanceof ItemEntity));
        if(target != null){
            //Yarn addVelocity(velocityModified=true) → Mojang push(...)（内部 setDeltaMovement+hasImpulse）+ hurtMarked 同步客户端
            target.push(player.getLookAngle().scale(5));
            target.hurtMarked = true;
        }
        Util.playSound(player, SoundEvents.PISTON_EXTEND);
    }
}