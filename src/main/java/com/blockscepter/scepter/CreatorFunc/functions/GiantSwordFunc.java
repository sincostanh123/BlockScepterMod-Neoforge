package com.blockscepter.scepter.CreatorFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.entity.ModEntityTypes;
import com.blockscepter.entity.type.GiantSwordEntity;
import com.blockscepter.scepter.CreatorFunc.CreatorFunc;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class GiantSwordFunc extends CreatorFunc {
    public GiantSwordFunc(ResourceLocation iconTexture) {
        super(iconTexture);
    }

    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        GiantSwordEntity giantSword = ModEntityTypes.GIANT_SWORD.create(world);
        if (giantSword != null) {
            giantSword.setPos(Util.absVecFromRelativeVec(player.getEyePosition(),player.getLookAngle(),new Vec3(-0.5,3,5)));
            giantSword.setPresetRotation(player.getLookAngle().yRot((float) Math.PI/180 * 15));
            giantSword.setUser(player);
            world.addFreshEntity(giantSword);
        }
    }

    @Override
    public void renderIcon(GuiGraphics context, int x, int y){
        if(this.iconTexture == null) return;
        context.blit(this.iconTexture,x,y,0,0f,0f,16,16,16,16);
    }
}
