package com.blockscepter.scepter.ScepterFunc;

import com.blockscepter.BlockScepter;
import com.blockscepter.client.ModKeyBindings;
import com.blockscepter.item.custom.ScepterItem;
import com.blockscepter.network.payloads.ScepterSubFuncExePayload;
import com.blockscepter.scepter.ScepterFunc.functions.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;

public class ScepterSubFuncs {
    public static final Map<String,ScepterFunc> SCEPTER_SUB_FUNCS = new HashMap<>();

    public static void register(){
        registerFunc(Items.TNT,new TntSubFunc());
        registerFunc(Items.BREWING_STAND,new BrewingStandSubFunc());
        registerFunc(Items.LIGHTNING_ROD,new LightningRodSubFunc());
        registerFunc(Items.CAMPFIRE,new CampfireSubFunc());
        registerFunc(Items.ENDER_PEARL,new EnderPearlSubFunc());
        registerFunc(Items.BEDROCK,new BedrockSubFunc());
        registerFunc(Items.WIND_CHARGE,new WindChargeSubFunc());
        //对应数据包 scepter_drop/ice（#blockscepter:ice）
        registerFunc(Items.ICE,new IceSubFunc());
        registerFunc(Items.BLUE_ICE,new IceSubFunc());
        registerFunc(Items.PACKED_ICE,new IceSubFunc());
        //对应数据包 scepter_drop/snow_block（#blockscepter:snow）
        registerFunc(Items.SNOW_BLOCK,new SnowBlockSubFunc());
        registerFunc(Items.POWDER_SNOW_BUCKET,new SnowBlockSubFunc());
        registerFunc(Items.SNOW,new SnowBlockSubFunc());
        //对应数据包 scepter_drop/note_block

        BlockScepter.LOGGER.info("Scepter Sub Funcs Registered.");
        BlockScepter.LOGGER.info(ScepterSubFuncs.getStringList());
    }

    public static ScepterFunc getFunc(String id){
        return SCEPTER_SUB_FUNCS.getOrDefault(id,new VoidFunc());
    }

    private static void registerFunc(Item item,ScepterFunc function){
        SCEPTER_SUB_FUNCS.put(item.toString(),function);
    }

    public static String getStringList(){
        StringBuilder stringBuilder= new StringBuilder();
        stringBuilder.append("\n");
        for(String item : SCEPTER_SUB_FUNCS.keySet()){

            stringBuilder.append("\"").append(item).append("\"").append(" : ")
                    .append("\"").append(SCEPTER_SUB_FUNCS.get(item).toString()).append("\"")
                    .append("\n");
        }
        return stringBuilder.toString();

    }

    public static void clientKeyEvent(Minecraft client){
        LocalPlayer player = client.player;
        if(player==null)return;
        //上传副功能网络包
        if(player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof ScepterItem
                && !player.getOffhandItem().isEmpty()
                && !player.getCooldowns().isOnCooldown(player.getItemInHand(InteractionHand.MAIN_HAND).getItem())
                && ModKeyBindings.SCEPTER_SUB_FUNC_KEYBINDING.isDown() ) {
            PacketDistributor.sendToServer(new ScepterSubFuncExePayload(player.getOffhandItem().getItem()));
            ModKeyBindings.SCEPTER_SUB_FUNC_KEYBINDING.setDown(false);
            player.swing(InteractionHand.MAIN_HAND);
        }
        //冷却时屏蔽副手使用
        if(player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof ScepterItem
                && player.getCooldowns().isOnCooldown(player.getItemInHand(InteractionHand.MAIN_HAND).getItem())
                && client.options.keyUse.consumeClick()){
            client.options.keyUse.setDown(false);
        }
    }
}
