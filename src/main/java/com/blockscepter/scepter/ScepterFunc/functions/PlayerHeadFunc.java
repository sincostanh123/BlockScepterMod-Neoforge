package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.item.custom.ScepterItem;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public class PlayerHeadFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {}

    public static void tick(ServerPlayer player){
        if(player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof ScepterItem
            && player.getOffhandItem().is(Items.PLAYER_HEAD)
            && !HerobrineHeadFunc.isHerobrineHead(player.getOffhandItem())){
            List<Entity> entities = Util.getNearEntitiesInCube(player,4,entity -> entity instanceof LightningBolt);
            if(entities!=null){
//                player.setStackInHand(Hand.OFF_HAND, );
                Util.executeCommand(player,"item replace entity @s weapon.offhand with player_head[profile=\"MHF_Herobrine\"]");
            }
        }
    }
}
