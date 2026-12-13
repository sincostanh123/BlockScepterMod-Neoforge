package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import com.blockscepter.sound.ModSoundEvents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class DiamondBlockFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();

        Vec3 pos = player.getEyePosition().add(player.getLookAngle().scale(2));

        NetheriteBlockFunc.breakBall(world,pos,2,true);
        NetheriteBlockFunc.breakBall(world,player.getEyePosition().add(player.getLookAngle().scale(1)),2,true);
        NetheriteBlockFunc.breakBall(world,player.getEyePosition().add(player.getLookAngle().scale(3)),2,true);
        world.explode(player,pos.x,pos.y,pos.z,5, Level.ExplosionInteraction.MOB);

        ParticleOptions particle = new DustParticleOptions(new Vector3f(0.5f,0.5f,1f),3);
        world.sendParticles(particle,pos.x,pos.y,pos.z,60,2,1,2,0);
        Util.executeCommand(player,"stopsound @s * minecraft:entity.generic.explode");
        Util.playSound(player, ModSoundEvents.ITEM_BLOCKSCEPTER_HIT);

    }

    @Override
    public int getCd(){return 20;}
}
