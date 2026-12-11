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
        AttackMarkerEntity attackMarker = AttackMarkerEntity.spawn(
                (ServerLevel) world, player.getEyePosition(), player.getLookAngle().scale(4),2, life, player, AttackMarkerTypes.FLAME_ATTACKER
        );

//        attackMarker.setCrashDetector(CrashDetector.crashOnBlockOf(2.01));

//        attackMarker.setCrashAction(CrashAction.REMOVE);
//        attackMarker.setPassAction((user, attackMarker1, world1)->{
//            int pastTick = life - attackMarker1.getRemainingTick();
//            world1.sendParticles(ParticleTypes.FLAME,attackMarker1.getX(),attackMarker1.getY(),attackMarker1.getZ()
//                    ,50+pastTick*10,1.5+pastTick*0.1,1.5+pastTick*0.1,1.5+pastTick*0.1,0.07
//            );
//            for(Entity entity:Util.getNearEntitiesInCube(attackMarker1,2+pastTick*0.1)){
//                if(entity.getUUID().equals(attackMarker1.getUserID()))continue;
//                entity.hurt(world1.damageSources().create(DamageTypes.GENERIC,user),25-pastTick);
//                entity.setRemainingFireTicks(1200);
//                Vec3 motion = (entity.position().subtract(user.position())).normalize().multiply(0.5);
//                entity.setDeltaMovement(motion);
//            }
//            for(int i=-1;i<=1;i++){
//                for(int j=-1;j<=1;j++){
//                    for(int k=-1;k<=1;k++){
//                        if(world1.getBlockState(attackMarker1.blockPosition().offset(i,j,k)).is(ModBlockTags.AIR)){
//                            world1.setBlock(attackMarker1.blockPosition().offset(i,j,k),Blocks.FIRE.defaultBlockState(), Block.UPDATE_ALL);
//                        }
//                    }
//                }
//            }
//        });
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
