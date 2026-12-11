package com.blockscepter.scepter.CreatorFunc;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public abstract class CreatorFunc {

    protected final ResourceLocation iconTexture;

    public CreatorFunc(ResourceLocation iconTexture) {
        this.iconTexture = iconTexture;
    }

    public abstract void execute(Player player);

    public abstract void renderIcon(GuiGraphics context,int x,int y);


}
