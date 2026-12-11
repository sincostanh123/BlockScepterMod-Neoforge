package com.blockscepter.scepter.CreatorFunc.auxiliary;

import com.blockscepter.Util;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.HashMap;
import java.util.Map;

public class AttributeFunc {
    public static final ResourceLocation CREATOR_ATTRIBUTE_MODIFIER_ID = Util.idOf("item.creation_scepter");
    public static final Map<Holder<Attribute>, AttributeModifier> CREATOR_ATTRIBUTE_MODIFIERS = new HashMap<>();
    static {
        CREATOR_ATTRIBUTE_MODIFIERS.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(
                CREATOR_ATTRIBUTE_MODIFIER_ID,
                50,
                AttributeModifier.Operation.ADD_VALUE
        ));
        CREATOR_ATTRIBUTE_MODIFIERS.put(Attributes.ATTACK_SPEED, new AttributeModifier(
                CREATOR_ATTRIBUTE_MODIFIER_ID,
                4,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        ));
        CREATOR_ATTRIBUTE_MODIFIERS.put(Attributes.ATTACK_KNOCKBACK, new AttributeModifier(
                CREATOR_ATTRIBUTE_MODIFIER_ID,
                2,
                AttributeModifier.Operation.ADD_VALUE
        ));
        CREATOR_ATTRIBUTE_MODIFIERS.put(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(
                CREATOR_ATTRIBUTE_MODIFIER_ID,
                2,
                AttributeModifier.Operation.ADD_VALUE
        ));
        CREATOR_ATTRIBUTE_MODIFIERS.put(Attributes.ARMOR, new AttributeModifier(
                CREATOR_ATTRIBUTE_MODIFIER_ID,
                20,
                AttributeModifier.Operation.ADD_VALUE
        ));
        CREATOR_ATTRIBUTE_MODIFIERS.put(Attributes.MAX_HEALTH, new AttributeModifier(
                CREATOR_ATTRIBUTE_MODIFIER_ID,
                2,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        ));
        CREATOR_ATTRIBUTE_MODIFIERS.put(Attributes.MOVEMENT_SPEED, new AttributeModifier(
                CREATOR_ATTRIBUTE_MODIFIER_ID,
                0.2,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        ));
        CREATOR_ATTRIBUTE_MODIFIERS.put(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(
                CREATOR_ATTRIBUTE_MODIFIER_ID,
                0.5,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        ));
    }
    public static void addAttributeModifiers(ServerPlayer player){
        for(Holder<Attribute> attribute : AttributeFunc.CREATOR_ATTRIBUTE_MODIFIERS.keySet()){
            AttributeInstance attributeInstance = player.getAttribute(attribute);
            if(attributeInstance==null)return;
            if(attributeInstance.hasModifier(AttributeFunc.CREATOR_ATTRIBUTE_MODIFIER_ID))return;
            attributeInstance.addTransientModifier(AttributeFunc.CREATOR_ATTRIBUTE_MODIFIERS.get(attribute));
        }
    }

    public static void removeAttributeModifiers(ServerPlayer player){
        for(Holder<Attribute> attribute : AttributeFunc.CREATOR_ATTRIBUTE_MODIFIERS.keySet()){
            AttributeInstance attributeInstance = player.getAttribute(attribute);
            if(attributeInstance==null)return;
            if(!attributeInstance.hasModifier(AttributeFunc.CREATOR_ATTRIBUTE_MODIFIER_ID))return;
            attributeInstance.removeModifier(AttributeFunc.CREATOR_ATTRIBUTE_MODIFIER_ID);
        }
    }

}
