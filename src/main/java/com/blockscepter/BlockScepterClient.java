package com.blockscepter;

import com.blockscepter.client.ClientEvents;
import com.blockscepter.client.ModKeyBindings;
import com.blockscepter.entity.ModEntityRenderers;
import com.blockscepter.entity.ModModelLayers;
import net.neoforged.bus.api.IEventBus;

public class BlockScepterClient {

	/**
	 * 由 {@link BlockScepter} 在物理客户端环境下调用。
	 * 渲染相关注册走模组总线事件；每帧/HUD 逻辑在游戏总线注册（见 ClientEvents）。
	 */
	public static void init(IEventBus modEventBus) {
		BlockScepter.LOGGER.info("Initializing Mod in Client.");
		modEventBus.addListener(ModKeyBindings::register);
		modEventBus.addListener(ModEntityRenderers::register);
		modEventBus.addListener(ModModelLayers::registerAll);
		ClientEvents.register(modEventBus);

		BlockScepter.LOGGER.info("BlockScepter Mod Initialized.");
	}
}
