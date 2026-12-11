package com.blockscepter.scepter.CreatorFunc.functions;

import com.blockscepter.scepter.CreatorFunc.CreatorFunc;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

public class VoidFunction extends CreatorFunc {
    public VoidFunction(ResourceLocation iconTexture) {
        super(iconTexture);
    }

    @Override
    public void execute(Player player) {
        ServerLevel world = (ServerLevel) player.level();
        if(world.isClientSide)return;

    }

    @Override
    public void renderIcon(GuiGraphics context, int x, int y) {}
}
