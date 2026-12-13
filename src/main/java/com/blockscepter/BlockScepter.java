package com.blockscepter;

import com.blockscepter.command.ModCommands;
import com.blockscepter.effect.ModStatusEffects;
import com.blockscepter.entity.ModEntityTypes;
import com.blockscepter.entity.type.attack_marker.AttackMarkerTypes;
import com.blockscepter.item.ModItemGroups;
import com.blockscepter.item.ModItems;
import com.blockscepter.network.PayloadRegistry;
import com.blockscepter.scepter.CreatorFunc.CreatorFuncs;
import com.blockscepter.scepter.ScepterFunc.ScepterMainFuncs;
import com.blockscepter.scepter.ScepterFunc.ScepterSubFuncs;
import com.blockscepter.server.ServerEvents;
import com.blockscepter.sound.ModSoundEvents;
import com.blockscepter.tags.ModBlockTags;
import com.blockscepter.tags.ModItemTags;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.RegisterEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(BlockScepter.MOD_ID)
public class BlockScepter {
	public static final String MOD_ID = "blockscepter";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private boolean registered = false;

	public BlockScepter(IEventBus modEventBus, ModContainer modContainer) {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		LOGGER.info("Initializing BlockScepter Mod.");

		// 注意：NeoForge 的原版注册表在模组构造函数执行时已经冻结（CommonModLoader.begin 里
		// unfreezeData → postRegisterEvents → freezeData），所有直接写 BuiltInRegistries 的
		// 注册必须放进 RegisterEvent 解锁窗口。原来 Fabric 在 onInitialize 里一次性完成注册，
		// 这里用 registered 哨兵保持完全相同的注册顺序、且只执行一次。
		modEventBus.addListener(this::onRegisterEvent);

		// 命令注册（游戏总线）
		NeoForge.EVENT_BUS.addListener(ModCommands::register);
		// 网络包注册（模组总线，双端共用）
		modEventBus.addListener(PayloadRegistry::register);
		// 创造模式物品栏内容（模组总线）
		modEventBus.addListener(ModItems::onBuildContents);
		// 服务端事件（游戏总线）
		ServerEvents.register();

		if (FMLEnvironment.dist == Dist.CLIENT) {
			BlockScepterClient.init(modEventBus);
		}
	}

	private void onRegisterEvent(RegisterEvent event) {
		if (registered) return;
		registered = true;
		Util.registerConstants();
		ModItems.registerModItems();
		ModItemGroups.registerModItemGroup();
		ModItemTags.registerModItemTags();
		ModBlockTags.registerModBlockTags();
		ModSoundEvents.registerSound();
		ModEntityTypes.registerModEntityTypes();
		ModEntityTypes.registerModEntityAttributes();
		ModStatusEffects.init();
		AttackMarkerTypes.registerAttackerTypes();
		ScepterMainFuncs.register();
		ScepterSubFuncs.register();
		CreatorFuncs.register();
	}
}
