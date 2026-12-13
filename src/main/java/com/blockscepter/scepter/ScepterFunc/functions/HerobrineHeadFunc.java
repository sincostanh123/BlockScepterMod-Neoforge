package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.entity.type.WeaponAttackerEntity;
import com.blockscepter.entity.type.attack_marker.AttackMarkerTypes;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public class HerobrineHeadFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        spawnHead(player,new Vec3(0,0,1));
//        spawnHead(player,new Vec3(2,0,0));
//        spawnHead(player,new Vec3(-2,0,0));
//        spawnHead(player,new Vec3(0,2,0));
    }

    public static boolean isHerobrineHead(ItemStack itemStack){
        String name = "";
        ResolvableProfile component = itemStack.getComponents().get(DataComponents.PROFILE);
        if(component!=null){
            Optional<String> optionalName = component.name();
            if(optionalName.isPresent()){
                name = optionalName.get();
            }
        }
        return name.equals("MHF_Herobrine");
    }

    public static void spawnHead(Player player, Vec3 relativePos){

        WeaponAttackerEntity itemAttacker = WeaponAttackerEntity.spawn(
                (ServerLevel) player.level(), player,
                Util.absVecFromRelativeVec(player.getEyePosition(),player.getLookAngle(),relativePos),
                player.getLookAngle(),
                2,
                10,
                Util.HEROBRINE_HEAD,
                AttackMarkerTypes.HEROBRINE_HEAD_ATTACKER
        );

    }



    public int getCd(){return 10;}
}
