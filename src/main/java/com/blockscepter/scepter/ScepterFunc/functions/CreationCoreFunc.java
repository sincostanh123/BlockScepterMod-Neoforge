package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.item.ModItems;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class CreationCoreFunc extends ScepterFunc {

    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();

        Inventory inventory = player.getInventory();
        inventory.setItem(Inventory.SLOT_OFFHAND, ItemStack.EMPTY);
        inventory.setItem(inventory.selected,new ItemStack(ModItems.CREATION_SCEPTER));

        Vec3 eyePos = player.getEyePosition();
        world.sendParticles(ParticleTypes.ENCHANT,eyePos.x,eyePos.y, eyePos.z,100,0.8,0.8,0.8,0.1);
        world.sendParticles(new DustParticleOptions(new Vector3f(0,0,0),2),eyePos.x,eyePos.y,eyePos.z,
                60,0.8,0.8,0.8,0.05);
        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(world);
        if(lightning!=null) {
            lightning.setPos(player.position().add(0,100,0));
            world.addFreshEntity(lightning);
        }
        Util.playSound(player, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE);
        Util.triggerAdvancement((ServerPlayer) player,Util.idOf("get_creation_scepter"),"a");

    }
}
