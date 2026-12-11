package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.item.custom.ScepterItem;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import com.blockscepter.sound.ModSoundEvents;
import com.blockscepter.tags.ModBlockTags;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.joml.Vector3f;

import java.util.*;

public class NetheriteBlockFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        Vec3 pos = player.getEyePosition().add(player.getLookAngle().scale(3));
        BlockPos blockPos = Util.blockPosFromVec(pos);

        if(isHittingOn(player,pos)){
            player.push(new Vec3(0,Math.max(1,1-player.getDeltaMovement().y),0));
            player.hurtMarked = true;
        }
//        NbtCompound nbt = new NbtCompound();
//        nbt.putInt("current_impulse_context_reset_grace_time",50);
//        player.readCustomDataFromNbt(nbt);

        breakBall(world,pos,3,true);
        breakBall(world,player.getEyePosition().add(player.getLookAngle().scale(2)),3,true);
        breakBall(world,player.getEyePosition().add(player.getLookAngle().scale(4)),3,true);
        world.explode(player,pos.x,pos.y,pos.z,7, Level.ExplosionInteraction.MOB);

        ParticleOptions particle = new DustParticleOptions(new Vector3f(0,0,0),3);
        world.sendParticles(particle,pos.x,pos.y,pos.z,60,2,1,2,0);
        Util.executeCommand(player,"stopsound @s * minecraft:entity.generic.explode");
        Util.playSound(player, ModSoundEvents.ITEM_BLOCKSCEPTER_HIT);


    }

    @Override
    public int getCd(){return 40;}

    private static void breakBall(ServerLevel world, Vec3 center, double range, boolean isDrop){
        BlockPos blockPos = Util.blockPosFromVec(center);
        int intRange = Mth.ceil(range);

        for(int i=-intRange;i<=intRange;i++){
            for(int j=-intRange;j<=intRange;j++){
                for(int k=-intRange;k<=intRange;k++){
                    if(i*i+j*j+k*k>intRange*intRange) continue;
                    if(world.getBlockState(blockPos.offset(i,j,k)).is(ModBlockTags.UNBREAKABLE_BLOCK))continue;
                    world.destroyBlock(blockPos.offset(i,j,k), isDrop, null, Block.UPDATE_ALL);
                }
            }
        }
    }

    public static boolean isHittingOn(Player player, Vec3 center){
        BlockPos centerPos = BlockPos.containing(center);
        for(BlockPos blockPos : BlockPos.betweenClosed(centerPos.offset(-4,-4,-4),centerPos.offset(4,4,4))){
            if(!player.level().getBlockState(blockPos).isAir())return true;
        }
        return !Util.getNearEntitiesInBall(player, 4).isEmpty();
    }

    public static class AttributeFunc {
        public static final ResourceLocation NETHERITE_ATTRIBUTE_MODIFIER_ID = Util.idOf("item.scepter.netherite_block");
        public static final Map<Holder<Attribute>, AttributeModifier> netherite_attribute_modifiers = new HashMap<>();
        static {
            netherite_attribute_modifiers.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(
                    NETHERITE_ATTRIBUTE_MODIFIER_ID,
                    20,
                    AttributeModifier.Operation.ADD_VALUE
            ));
            netherite_attribute_modifiers.put(Attributes.ATTACK_SPEED, new AttributeModifier(
                    NETHERITE_ATTRIBUTE_MODIFIER_ID,
                    -0.2,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            ));
            netherite_attribute_modifiers.put(Attributes.ATTACK_KNOCKBACK, new AttributeModifier(
                    NETHERITE_ATTRIBUTE_MODIFIER_ID,
                    4,
                    AttributeModifier.Operation.ADD_VALUE
            ));
            netherite_attribute_modifiers.put(Attributes.ARMOR, new AttributeModifier(
                    NETHERITE_ATTRIBUTE_MODIFIER_ID,
                    10,
                    AttributeModifier.Operation.ADD_VALUE
            ));
            netherite_attribute_modifiers.put(Attributes.MOVEMENT_SPEED, new AttributeModifier(
                    NETHERITE_ATTRIBUTE_MODIFIER_ID,
                    -0.2,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            ));
            netherite_attribute_modifiers.put(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(
                    NETHERITE_ATTRIBUTE_MODIFIER_ID,
                    0.5,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            ));
        }

        public static void updateTick(Player player){
            for(Holder<Attribute> attributeType
                    : NetheriteBlockFunc.AttributeFunc.netherite_attribute_modifiers.keySet()){
                AttributeInstance attributeInstance = player.getAttribute(attributeType);
                if(attributeInstance==null)continue;
                boolean holding = (player.getItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND).getItem() instanceof ScepterItem
                        &&player.getOffhandItem().is(Items.NETHERITE_BLOCK));
                boolean hasModifier = attributeInstance.hasModifier(NETHERITE_ATTRIBUTE_MODIFIER_ID);
                if(holding && !hasModifier){
                    attributeInstance.addPermanentModifier(netherite_attribute_modifiers.get(attributeType));
                }
                if(!holding && hasModifier){
                    attributeInstance.removeModifier(NETHERITE_ATTRIBUTE_MODIFIER_ID);
                }
            }
        }


    }
}
