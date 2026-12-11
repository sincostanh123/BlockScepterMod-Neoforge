package com.blockscepter.scepter.CreatorFunc.functions;

import com.blockscepter.Util;
import com.blockscepter.entity.type.AttackMarkerEntity;
import com.blockscepter.scepter.CreatorFunc.CreatorFunc;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class ThornyBushFunc extends CreatorFunc {
    public ThornyBushFunc(ResourceLocation iconTexture) {
        super(iconTexture);
    }

    @Override
    public void execute(Player player) {
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
//        spawnThornMarker(world,player,player.getEyePos().add(player.getRotationVector().multiply(3)),player.getRotationVector());
//        new OGN

    }

    @Override
    public void renderIcon(GuiGraphics context, int x, int y) {

    }

    public AttackMarkerEntity spawnThornMarker(ServerLevel world, Player owner, Vec3 pos, Vec3 rotationVec){
        AttackMarkerEntity attackMarker = AttackMarkerEntity.spawn(world,pos,rotationVec,4,5,owner);
        attackMarker.setPassAction((user, attackMarker1, world1) -> {
            setBall(attackMarker1.position(), attackMarker1.getRemainingTick()/5d, Blocks.BEDROCK.defaultBlockState(),world1);
            if(attackMarker1.getPastDistance()==8){
//                spawnThornMarker(world1,user,attackMarker1.position(),);
            }
        });
        return attackMarker;
    }
    public void setBall(Vec3 center, double r, BlockState block, Level world){
        BlockPos centerPos = BlockPos.containing(center);
        int intR = Mth.ceil(r);
        for(BlockPos pos : BlockPos.betweenClosed(centerPos.offset(-intR,-intR,-intR),centerPos.offset(intR,intR,intR))){
            if(Util.isBlockTouchBall(pos,center,r)){
                world.setBlock(pos,block, Block.UPDATE_ALL);
            }
        }
    }
}
