package com.blockscepter.scepter.CreatorFunc.auxiliary;

import com.blockscepter.network.payloads.CreatorFlightSyncPayload;
import com.blockscepter.scepter.CreatorFunc.CreatorModeManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

public class FlightManager {
    /** 两次短按之间（释放→再按下）的最大间隔 */
    public static final long MAX_DOUBLE_CLICK_GAP = 300;
    /** 两次短按之间（释放→再按下）的最小间隔 */
    public static final long MIN_DOUBLE_CLICK_GAP = 70;
    /** 短按的最大持续时间，超过视为长按，不参与双击判定 */
    public static final long MAX_SHORT_PRESS_DURATION = 200;
    /** 成功触发后的冷却时间，防止连按多次重复触发 */
    public static final long TRIGGER_COOLDOWN = 500;

    // 按键状态跟踪（上升沿 / 下降沿检测）
    private boolean keyWasDown = false;
    private long currentPressStartTime = 0;
    /** 上一次短按的释放时间，0 表示无有效短按等待配对 */
    private long lastShortPressEndTime = 0;
    /** 上一次成功触发的时间，用于冷却判断 */
    private long lastTriggerTime = 0;

    /**
     * 检测是否触发了双击飞行。
     * 逻辑：
     * 1. 上升沿（刚按下）时，检查是否与上一次短按释放形成有效双击对。
     * 2. 下降沿（刚释放）时，判断本次按压是短按还是长按：
     *    - 短按：记录释放时间，供下次上升沿配对。
     *    - 长按：清除配对记录，防止长按后短按误触发。
     * 3. 触发后进入冷却期，防止连按3次等问题。
     */
    public boolean isFlightKeyTriggered(Minecraft client) {
        boolean isDown = client.options.keyJump.isDown();
        long now = System.currentTimeMillis();
        boolean triggered = false;

        if (isDown && !keyWasDown) {
            // 上升沿：按键刚按下
            currentPressStartTime = now;

            // 冷却期内不响应
            if (now - lastTriggerTime >= TRIGGER_COOLDOWN) {
                if (lastShortPressEndTime > 0) {
                    long gap = now - lastShortPressEndTime;
                    if (gap >= MIN_DOUBLE_CLICK_GAP && gap <= MAX_DOUBLE_CLICK_GAP) {
                        // 有效双击！
                        triggered = true;
                        lastTriggerTime = now;
                        lastShortPressEndTime = 0; // 清除配对状态
                    }
                }
            }
        }

        if (!isDown && keyWasDown) {
            // 下降沿：按键刚释放
            long pressDuration = now - currentPressStartTime;
            if (pressDuration <= MAX_SHORT_PRESS_DURATION) {
                // 短按：记录释放时间，等待下一次按下进行配对
                lastShortPressEndTime = now;
            } else {
                // 长按：清除配对记录，不参与双击判定
                lastShortPressEndTime = 0;
            }
        }

        keyWasDown = isDown;
        return triggered;
    }

    public static void switchFlightState(Player player, boolean flying) {
        if (player.isSpectator() || player.isCreative()) return;
        if (!player.getAbilities().mayfly && flying) return;

        if (player.level().isClientSide) {
            PacketDistributor.sendToServer(new CreatorFlightSyncPayload(flying));
        } else {
            ServerPlayer serverPlayer = (ServerPlayer) player;
            serverPlayer.getAbilities().flying = flying;
            serverPlayer.onUpdateAbilities();
        }
    }

    public static void toggleFlightState(Player player) {
        switchFlightState(player, !player.getAbilities().flying);
    }

    public static void switchFlightAbility(ServerPlayer player, boolean flyable) {
        if (player.isSpectator() || player.isCreative()) return;

        player.getAbilities().mayfly = flyable;
        player.onUpdateAbilities();
    }

    public void tick(Minecraft client) {
        // 始终跟踪按键状态以确保边沿检测正确
        boolean triggered = this.isFlightKeyTriggered(client);
        if (!triggered) return;

        LocalPlayer player = client.player;
        if (player == null) return;
        if (player.isCreative() || player.isSpectator()) return;
        if (!CreatorModeManager.isActive(player.getUUID())) return;

        toggleFlightState(player);
    }
}
