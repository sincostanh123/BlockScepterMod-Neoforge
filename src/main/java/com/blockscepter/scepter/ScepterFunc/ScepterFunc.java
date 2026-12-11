package com.blockscepter.scepter.ScepterFunc;

import net.minecraft.world.entity.player.Player;

public abstract class ScepterFunc {
    public static final int cd = 0;

    public abstract void execute(Player player);

    public int getCd(){return 0;}

    public String toString(){
        String string = this.getClass().toString();
        String[] words = string.split("\\.");
        return words[words.length-1];
    }
}
