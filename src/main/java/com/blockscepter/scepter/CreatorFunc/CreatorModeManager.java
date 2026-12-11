package com.blockscepter.scepter.CreatorFunc;


import com.blockscepter.BlockScepter;
import com.blockscepter.client.ModKeyBindings;
import com.blockscepter.item.ModItems;
import com.blockscepter.network.payloads.CreatorFuncExePayload;
import com.blockscepter.network.payloads.CreatorStateSyncPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.*;

public class CreatorModeManager {
    private static final Map<UUID, Boolean> CREATOR_STATES = new HashMap<>();
    private static final Map<UUID, Integer> SELECTED_SLOTS = new HashMap<>();

    public static boolean isActive(UUID playerId) {
        return CREATOR_STATES.getOrDefault(playerId, false);
    }
    public static boolean isActive(Player player){
        return isActive(player.getUUID());
    }

    public static void setActive(Player player, boolean active) {
        CREATOR_STATES.put(player.getUUID(), active);
        if (active && !SELECTED_SLOTS.containsKey(player.getUUID())) {
            SELECTED_SLOTS.put(player.getUUID(), 0);
        }
        if(player.level().isClientSide){
            PacketDistributor.sendToServer(new CreatorStateSyncPayload(active));
        }
    }
    
    public static int getSelectedSlot(UUID playerId) {
        return SELECTED_SLOTS.getOrDefault(playerId, 0);
    }
    public static void setSelectedSlot(UUID playerId,int slot) { SELECTED_SLOTS.put(playerId,slot); }

    public static boolean toggle(Player player) {
        boolean newState = !isActive(player.getUUID());
        setActive(player,newState);
        return newState;
    }

    public static void scrollInventory(double scrollAmount, CallbackInfo ci){
        Minecraft client = Minecraft.getInstance();
        if (client.player != null && CreatorModeManager.isActive(client.player.getUUID())) {
            int i = CreatorModeManager.getSelectedSlot(client.player.getUUID()) - (int)scrollAmount;
            int j = (i<0?i+9:i%9);
            CreatorModeManager.setSelectedSlot(client.player.getUUID(),j);
            ci.cancel();
        }
    }


    public static void clientKeyEvent(Minecraft client){
        LocalPlayer player = client.player;
        if (player == null) return;
        UUID playerId = player.getUUID();

        //非创世权杖自动关闭
        if(player.getItemInHand(InteractionHand.MAIN_HAND).getItem()!= ModItems.CREATION_SCEPTER
            && isActive(playerId)){
            CreatorModeManager.setActive(player,false);
            return;
        }
        //变身
        if (ModKeyBindings.TRANSFORM_KEYBINDING.consumeClick()
                && player.getItemInHand(InteractionHand.MAIN_HAND).is(ModItems.CREATION_SCEPTER)) {
            boolean newState = CreatorModeManager.toggle(player);
        }

        //数字键选择
        if(CreatorModeManager.isActive(playerId)) {
            for (int i = 0; i < 9; i++) {
                if (client.options.keyHotbarSlots[i].consumeClick()) {
                    CreatorModeManager.setSelectedSlot(playerId, i);
                    break;
                }
            }
        }
        int slot = CreatorModeManager.getSelectedSlot(playerId);
        //右键释放技能
        if (client.options.keyUse.consumeClick() && CreatorModeManager.isActive(playerId)) {
            // 与一般物品使用一样的右手挥动动画；LocalPlayer#swing
            // 会自动发送 HandSwingC2SPacket 同步给服务端再广播其他玩家
            player.swing(InteractionHand.MAIN_HAND);
            // 使用Payload发送功能执行请求
            PacketDistributor.sendToServer(new CreatorFuncExePayload(slot));
            client.options.keyUse.setDown(false);
        }


    }


    public static void renderHUD(GuiGraphics context, Gui hud, UUID playerId) {
        if (!isActive(playerId)) return;

        Minecraft client = Minecraft.getInstance();
        int screenWidth = client.getWindow().getGuiScaledWidth();
        int screenHeight = client.getWindow().getGuiScaledHeight();

        // 在快捷栏位置绘制功能选择器
        int baseX = (screenWidth - 198) / 2;
        int baseY = screenHeight - 22;

        // 绘制背景
        int x = (screenWidth - 198) / 2;
        int y = screenHeight - 22;

        // 绘制背景（使用原版快捷栏背景）
        context.blit(ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID,"textures/gui/creator_ui.png"), x, y, 0, 0f, 0f,
                198, 22, 198, 22);

        // 绘制所有功能图标
        for (int i = 0; i < 9; i++) {
            int slotX = baseX + 3 + i * 22;
            CreatorFunc function = CreatorFuncs.getFunction(i);
            if (function != null) {
                function.renderIcon(context, slotX, baseY + 3);
            }
        }

        // 绘制选中框
        int selectedSlot = SELECTED_SLOTS.getOrDefault(playerId, 0);
        context.blit(ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID,"textures/gui/selected_box.png"),
                baseX + selectedSlot * 22 - 1, baseY -1,
                0, 0f, 0f, 24, 24,24,24);
    }



}
