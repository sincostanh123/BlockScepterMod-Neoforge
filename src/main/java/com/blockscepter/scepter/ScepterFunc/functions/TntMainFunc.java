package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.api.TntPowerHolder;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;

public class TntMainFunc extends ScepterFunc {

    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        PrimedTnt tnt = new PrimedTnt(world,0,0,0,player);
        Util.setPosAndV(tnt, player, 2, 1.5);
        tnt.setFuse(40);
        ((TntPowerHolder) tnt).setPower(6);
        world.addFreshEntity(tnt);
    }

    @Override
    public int getCd(){
        return 2;
    }
}
