package com.blockscepter.scepter.CreatorFunc.functions;

import com.blockscepter.scepter.CreatorFunc.CreatorFunc;
import com.blockscepter.entity.ModEntityTypes;
import com.blockscepter.entity.type.BlackHoleEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class BlackHoleFunction extends CreatorFunc {

    public BlackHoleFunction(ResourceLocation iconTexture) {
        super(iconTexture);
    }

    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;

        Level world = player.level();
        BlackHoleEntity summonedBlackHole = ModEntityTypes.BLACK_HOLE.spawn((ServerLevel) world,player.blockPosition(), MobSpawnType.EVENT);
        if (summonedBlackHole != null) {
            summonedBlackHole.setRadius(2);
        }

    }

    @Override
    public void renderIcon(GuiGraphics context, int x, int y){
        if(iconTexture == null) return;
        context.blit(iconTexture,x,y,0,0f,0f,16,16,16,16);
    }
}
