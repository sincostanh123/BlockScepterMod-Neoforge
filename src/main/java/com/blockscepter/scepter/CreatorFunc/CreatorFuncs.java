package com.blockscepter.scepter.CreatorFunc;
import com.blockscepter.BlockScepter;
import com.blockscepter.Util;
import com.blockscepter.entity.type.BlackHoleEntity;
import com.blockscepter.item.ModItems;
import com.blockscepter.scepter.CreatorFunc.auxiliary.AttributeFunc;
import com.blockscepter.scepter.CreatorFunc.auxiliary.FlightManager;
import com.blockscepter.scepter.CreatorFunc.functions.*;
import com.blockscepter.scepter.ScepterFunc.functions.TotemOfUndyingFunc;
import com.blockscepter.server.ServerScheduledEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class CreatorFuncs {
    private static final List<CreatorFunc> FUNCTIONS = new ArrayList<>();
    public static final String EXIT_CREATOR_EVENT_NAME = "exit_creator_mode";

    public static void register() {
        // 注册9个功能
        registerFunction(0, new GiantSwordFunc(Util.idOf("textures/gui/func_icon/giant_sword.png")));
        registerFunction(1, new AreaAttackFunc(Util.idOf("textures/gui/func_icon/area_attack.png")));
        registerFunction(2, new ShieldFunc(Util.idOf("textures/gui/func_icon/shield.png")));
        registerFunction(3,new ThornyBushFunc(Util.USELESS_ID));
        registerFunction(4,new LightBeamFunc(Util.idOf("textures/gui/func_icon/shield.png")));
        registerFunction(5,new VoidFunction(null));
        registerFunction(6,new VoidFunction(null));
        registerFunction(7,new VoidFunction(null));
        registerFunction(8,new BlackHoleFunction(Util.idOf("textures/gui/func_icon/black_hole.png")));
        BlockScepter.LOGGER.info("Creation Scepter Functions Registered.");
    }

    private static void registerFunction(int slot, CreatorFunc function) {
        if (FUNCTIONS.size() <= slot) {
            FUNCTIONS.add(slot, function);
        } else {
            FUNCTIONS.set(slot, function);
        }
    }

    public static CreatorFunc getFunction(int slot) {
        if (slot >= 0 && slot < FUNCTIONS.size()) {
            return FUNCTIONS.get(slot);
        }
        return null;
    }


    public static void enterCreatorMode(ServerPlayer player){
        ServerScheduledEvent.removeEventOfName(EXIT_CREATOR_EVENT_NAME);
        float health;
        // TODO(port): 1.21.1 移除了 AttributeMap#hasModifierForAttribute，改为 getAttribute + hasModifier(id) 组合判断
        AttributeInstance maxHealthInstance = player.getAttribute(Attributes.MAX_HEALTH);
        if(maxHealthInstance != null && maxHealthInstance.hasModifier(AttributeFunc.CREATOR_ATTRIBUTE_MODIFIER_ID)){
            health = player.getHealth()/3;
        } else {
            health = player.getHealth();
        }
        AttributeFunc.addAttributeModifiers(player);
        player.setHealth(3 * health);
        FlightManager.switchFlightAbility(player,true);
    }

    public static void exitCreatorMode(ServerPlayer player){
        ServerScheduledEvent.register(600,EXIT_CREATOR_EVENT_NAME, player.serverLevel(), world -> {
            AttributeInstance attributeInstance = player.getAttribute(Attributes.MAX_HEALTH);
            if(attributeInstance!=null){
                if(attributeInstance.hasModifier(AttributeFunc.CREATOR_ATTRIBUTE_MODIFIER_ID)){
                    player.setHealth(player.getHealth() / 3);
                }
            }
            AttributeFunc.removeAttributeModifiers(player);
        });
        FlightManager.switchFlightAbility(player,false);
        FlightManager.switchFlightState(player,false);
    }
    public static void inCreatorMode(ServerPlayer player){
        if(CreatorModeManager.isActive(player.getUUID())) {
            if(player.level().getGameTime()%5==0){
                TotemOfUndyingFunc.BlessedPlayerManager.setPlayer(player,600);
                for(Holder<MobEffect> effect : Util.POSITIVE_EFFECTS){
                    if(effect == MobEffects.SLOW_FALLING)continue;
                    if(effect == MobEffects.HEAL)continue;
                    if(effect == MobEffects.HEALTH_BOOST)continue;
                    if(effect == MobEffects.ABSORPTION)continue;
                    player.addEffect(new MobEffectInstance(effect,600,1));
                }
            }
            if(!player.getAbilities().mayfly){
                FlightManager.switchFlightAbility(player,true);
            }
            player.setRemainingFireTicks(-1);
            player.setTicksFrozen(-1);
        }
    }

    // TODO(port): Yarn AttackEntityCallback(player, world, hand, target, hitResult) → NeoForge AttackEntityEvent；
    //  原返回 ActionResult.SUCCESS 表示已处理→event.setCanceled(true)；ActionResult.PASS→直接 return。
    //  AttackEntityEvent 仅在主手攻击时触发，原 hand==Hand.MAIN_HAND 判断天然成立。
    public static void attackingEntity(AttackEntityEvent event){
        Player player = event.getEntity();
        Level world = player.level();
        Entity entity = event.getTarget();
        if(!world.isClientSide
                && player.getItemInHand(InteractionHand.MAIN_HAND).is(ModItems.CREATION_SCEPTER)
                && CreatorModeManager.isActive(player)
        ) {
            ServerLevel world1 = (ServerLevel) world;
            world1.sendParticles(ParticleTypes.ENCHANT,entity.getX(),entity.getY(),entity.getZ(),40,0.5,0.5,0.5,0.7);
            DustParticleOptions dust = new DustParticleOptions(new Vector3f(0,0,0),1);
            if(entity instanceof BlackHoleEntity blackHole){
                // 黑洞本体是 invulnerable 的，damage 走不进；这里直接移除并记录半径供粒子参考
                float radius = blackHole.getRadius();
                blackHole.discard();
                world1.sendParticles(dust,entity.getX(),entity.getY(),entity.getZ(),
                        40,radius / 2,radius / 2,radius / 2,0.7);
                // setCanceled：事件已处理，取消原版攻击后续逻辑（伤害/击退/统计）
                event.setCanceled(true);
                return;
            }
            world1.sendParticles(dust,entity.getX(),entity.getY(),entity.getZ(),40,0.5,0.5,0.5,0.7);
        }
    }


}
