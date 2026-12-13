package com.blockscepter.effect;

import com.blockscepter.BlockScepter;
import com.blockscepter.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class ModStatusEffects {

    public static final Holder<MobEffect> BLESSING = register("blessing", new ModStatusEffect(MobEffectCategory.BENEFICIAL, 0xaaff00));
    public static final Holder<MobEffect> ARMOR = register(
            "armor",
            new ModStatusEffect(MobEffectCategory.BENEFICIAL, 0xCCCCCC)
                    .addAttributeModifier(Attributes.ARMOR, Util.idOf("armor"),20, AttributeModifier.Operation.ADD_VALUE)
                    .addAttributeModifier(Attributes.ARMOR_TOUGHNESS,Util.idOf("armor_toughness"),12, AttributeModifier.Operation.ADD_VALUE)
    );
    // NeoForge：原版注册表在模组构造时已冻结，直接写 BuiltInRegistries 的注册必须发生在
    // RegisterEvent 解锁窗口内（BlockScepter.onRegisterEvent 里调用 init() 触发本类初始化，
    // 与 ModItems 的静态注册模式一致）。
    public static Holder<MobEffect> register(String name, MobEffect effect){
        return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Util.idOf(name),effect);
    }

    public static void init(){
        BlockScepter.LOGGER.info("Mod Status Effects Registered.");
    }
}
