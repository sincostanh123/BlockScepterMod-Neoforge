package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.entity.type.AttackMarkerEntity;
import com.blockscepter.entity.type.attack_marker.AttackMarkerTypes;
import com.blockscepter.item.custom.ScepterItem;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import com.blockscepter.sound.ModSoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;

public class CampfireMainFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        int life = 15;

        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        Vec3 pos = player.position();
        Util.playSound(player, ModSoundEvents.ITEM_BLOCKSCEPTER_FIRE);
        AttackMarkerEntity attackMarker = AttackMarkerEntity.spawn(player,1.5,2,15, AttackMarkerTypes.FLAME_ATTACKER);
    }

    @Override
    public int getCd(){return 20;}

    public static void holdingEffect(Player player){
        if(player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof ScepterItem
            && player.getOffhandItem().is(Items.CAMPFIRE)){
            player.setRemainingFireTicks(-1);
            if(player.level().getGameTime()%10==0){
                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE,20,0));
            }
        }
    }

    // TODO(port): Yarn AttackEntityCallback(player, world, hand, target, hitResult) + ActionResult.PASS
    //  → NeoForge AttackEntityEvent：原逻辑从不取消事件，故无 setCanceled，仅保留点燃逻辑；
    //  原 hand == Hand.MAIN_HAND 判断在 AttackEntityEvent（仅主手攻击触发）下天然成立。
    //  lead 在事件总线以 NeoForge.EVENT_BUS.addListener(CampfireMainFunc::attackingEntity) 注册。
    public static void attackingEntity(AttackEntityEvent event){
        Player player = event.getEntity();
        Entity entity = event.getTarget();
        if(!player.level().isClientSide
            && (player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof ScepterItem)
            && player.getOffhandItem().is(Items.CAMPFIRE)) {
            entity.setRemainingFireTicks(600);
        }
    }
}
