package com.blockscepter.scepter.CreatorFunc.functions;

import com.blockscepter.entity.type.ShieldEntity;
import com.blockscepter.scepter.CreatorFunc.CreatorFunc;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class ShieldFunc extends CreatorFunc {
    public ShieldFunc(ResourceLocation iconTexture) {
        super(iconTexture);
    }

    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        if(!ShieldEntity.hasShield(player)){
            ShieldEntity.spawn(world,player,2,3600);
        } else {
            ShieldEntity.getShields(player).forEach(Entity::discard);
        }
    }

    @Override
    public void renderIcon(GuiGraphics context, int x, int y) {
        if(iconTexture == null) return;
        context.blit(iconTexture,x,y,0,0f,0f,16,16,16,16);
    }
}
