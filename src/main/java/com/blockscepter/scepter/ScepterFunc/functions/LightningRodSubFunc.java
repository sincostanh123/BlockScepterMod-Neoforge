package com.blockscepter.scepter.ScepterFunc.functions;

import com.blockscepter.entity.type.AttackMarkerEntity;
import com.blockscepter.entity.type.attack_marker.AttackMarkerTypes;
import com.blockscepter.scepter.ScepterFunc.ScepterFunc;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public class LightningRodSubFunc extends ScepterFunc {
    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        Vec3 pos = player.position();

        AttackMarkerEntity.spawn(player,2,2,30, AttackMarkerTypes.LIGHTNING_ROD_ATTACKER);
//        AttackMarkerEntity attackMarker = AttackMarkerEntity.spawnBlockAttacker(
//                player,2,2,30,Blocks.LIGHTNING_ROD,0,false, false,
//                ((user1, attackMarker1, world1) -> {
//                    for(Entity entity:Util.getNearEntitiesInCube(attackMarker1,1.6)){
//                        if(!entity.getUUID().equals(attackMarker1.getUserID())){
//                            LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(world1);
//                            if (lightning != null) {
//                                lightning.setPos(entity.position());
//                                world1.addFreshEntity(lightning);
//                            }
//                        }
//                    }
//                }),
//                ((user1, attackMarker1, world1) -> {
//                    LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(world1);
//                    if (lightning != null) {
//                        lightning.setPos(attackMarker1.position());
//                        world1.addFreshEntity(lightning);
//                    }
//                })
//        );
//        attackMarker.setCrashDetector(CrashDetector.CRASH_ON_BLOCK);
    }

    @Override
    public int getCd(){return 2;}
}
