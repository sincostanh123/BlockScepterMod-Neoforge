package com.blockscepter.scepter.CreatorFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.entity.ModEntityTypes;
import com.blockscepter.entity.type.AreaAttacker;
import com.blockscepter.entity.type.AttackMarkerEntity;
import com.blockscepter.entity.type.attack_marker.AttackMarkerTypes;
import com.blockscepter.scepter.CreatorFunc.CreatorFunc;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class AreaAttackFunc extends CreatorFunc {
    public AreaAttackFunc(ResourceLocation iconTexture) {
        super(iconTexture);
    }

    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();

        AreaAttacker areaAttacker = ModEntityTypes.AREA_ATTACKER.create(world);
        if(areaAttacker==null)return;
        areaAttacker.setPos(player.position().add(0,30,0).add(player.getLookAngle().multiply(25,0,25)));
        areaAttacker.setLifeTime(80);
        areaAttacker.setMaxRadius(50);
        areaAttacker.setUser(player);
        world.addFreshEntity(areaAttacker);

        for(int i=0;i<5;i++){
            Vec3 rotationVec = Util.rotVecFromDeg(0,player.getYRot() + 72*i);
            AttackMarkerEntity attackMarker = AttackMarkerEntity.spawn(
                    world,areaAttacker.position().add(0,-33,0),rotationVec,3,15,player, AttackMarkerTypes.LIGHTNING_ATTACKER
            );
//            attackMarker.setPassAction((user, attackMarker1, world1) -> {
//                if(attackMarker1.getRemainingTick()%6==0) {
//                    EntityType.LIGHTNING_BOLT.spawn(world1, attackMarker1.getBlockPos(), MobSpawnType.EVENT);
//                }
//            });
//            attackMarker.setCrashAction(CrashAction.REMOVE);
        }
    }

    @Override
    public void renderIcon(GuiGraphics context, int x, int y) {
        if(iconTexture == null) return;
        context.blit(iconTexture,x,y,0,0f,0f,16,16,16,16);
    }
}
