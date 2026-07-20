package io.qzz.iie;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.qzz.iie.newitems.LeafLitterPickaxe;
import io.qzz.iie.newitems.LeafLitterSword;
import io.qzz.iie.newitems.LeafLitterAxe;
import io.qzz.iie.newitems.LightTorch;
import io.qzz.iie.newitems.LightTorchBlock;
import io.qzz.iie.newitems.GhastFireballItem;
import io.qzz.iie.newitems.PreciseHarvestingBookItem;
import io.qzz.iie.newitems.TestSwordItem;
import io.qzz.iie.newitems.NaGrainItem;
import io.qzz.iie.newitems.NaSwordItem;
import io.qzz.iie.newitems.EnderEyeFishingRodItem;
import io.qzz.iie.events.block.BerryBushBootProtection;
import io.qzz.iie.events.block.DyeCobblestoneToObsidian;
import io.qzz.iie.events.block.LeafLitterFire;
import io.qzz.iie.events.block.WaterObsidian;
import io.qzz.iie.events.combat.FireChargeBlockPlaceEvent;
import io.qzz.iie.events.combat.FireballThrowEvent;
import io.qzz.iie.events.combat.RiptideAnywhere;
import io.qzz.iie.events.combat.SwordBlocking;
import io.qzz.iie.events.combat.NaSwordHitEvent;
import io.qzz.iie.events.entity.ChainLeashWolfEvent;
import io.qzz.iie.events.entity.WolfLootCarrierEvent;
import io.qzz.iie.events.explosive.TntThrowEvent;
import io.qzz.iie.events.item.NoCdEat;
import io.qzz.iie.events.item.EnderEyeFishingRodTetherEvent;
import io.qzz.iie.events.item.SodiumItemExplosionEvent;
import io.qzz.iie.events.item.WebThrowEvent;
import io.qzz.iie.events.loot.PreciseHarvestingEvent;
import io.qzz.iie.events.portal.EndPortalFrameEvent;
import io.qzz.iie.events.test.TestSwordEvent;
import io.qzz.iie.command.ItemsTweaksCommand;


public class ItemsTweaks implements ModInitializer {
	public static final String MOD_ID = "items-tweaks";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final RegistryKey<Item> LIGHT_TORCH_KEY = RegistryKey.of(
			RegistryKeys.ITEM, Identifier.of(MOD_ID, "light_torch"));
	public static final RegistryKey<Item> GHAST_FIREBALL_KEY = RegistryKey.of(
			RegistryKeys.ITEM, Identifier.of(MOD_ID, "ghast_fireball"));
	public static final RegistryKey<Item> PRECISE_HARVESTING_2_BOOK_KEY = RegistryKey.of(
			RegistryKeys.ITEM, Identifier.of(MOD_ID, "precise_harvesting_2_book"));
	public static final RegistryKey<Item> PRECISE_HARVESTING_3_BOOK_KEY = RegistryKey.of(
			RegistryKeys.ITEM, Identifier.of(MOD_ID, "precise_harvesting_3_book"));
	public static final RegistryKey<Block> LIGHT_TORCH_BLOCK_KEY = RegistryKey.of(
			RegistryKeys.BLOCK, Identifier.of(MOD_ID, "light_torch"));

	// 自定义物品组（声明为静态字段）
	public static ItemGroup ITEMS_TWEAKS_TAB;

// 实例变量
	public static Item LEAF_LITTER_PICKAXE;
	public static Item LEAF_LITTER_SWORD;
	public static Item LEAF_LITTER_AXE;
	public static Item LIGHT_TORCH;
	public static Item GHAST_FIREBALL;
	public static Item PRECISE_HARVESTING_2_BOOK;
	public static Item PRECISE_HARVESTING_3_BOOK;
	public static Item TEST_SWORD;
	public static Item NA_GRAIN;
	public static Item NA_SWORD;
	public static Item ENDER_EYE_FISHING_ROD;
	public static Block LIGHT_TORCH_BLOCK;

	@Override
	public void onInitialize() {
		// 注册物品
		registerItems();

		// 注册物品组（必须在物品注册之后）
		ITEMS_TWEAKS_TAB = Registry.register(
				Registries.ITEM_GROUP,
				Identifier.of(MOD_ID, "items_tweaks_tab"),
				FabricItemGroup.builder()
						.displayName(Text.literal("Items Tweaks"))
						.icon(() -> new ItemStack(LEAF_LITTER_PICKAXE))
						.entries((displayContext, entries) -> {
							entries.add(LEAF_LITTER_PICKAXE);
							entries.add(LEAF_LITTER_SWORD);
							entries.add(LEAF_LITTER_AXE);
							entries.add(LIGHT_TORCH);
							entries.add(GHAST_FIREBALL);
							entries.add(PRECISE_HARVESTING_2_BOOK);
							entries.add(PRECISE_HARVESTING_3_BOOK);
							entries.add(TEST_SWORD);
							entries.add(NA_GRAIN);
							entries.add(NA_SWORD);
							entries.add(ENDER_EYE_FISHING_ROD);
						})
						.build()
		);

		// 注册事件
		WaterObsidian.registerEvents();
		NoCdEat.registerEvents();
		SodiumItemExplosionEvent.registerEvents();
		EnderEyeFishingRodTetherEvent.registerEvents();
		DyeCobblestoneToObsidian.registerEvents();
		LeafLitterFire.registerEvents();
		BerryBushBootProtection.registerEvents();
		WebThrowEvent.registerEvents();
		FireballThrowEvent.registerEvents();
		FireChargeBlockPlaceEvent.registerEvents();
		RiptideAnywhere.registerEvents();
		SwordBlocking.registerEvents();
		NaSwordHitEvent.registerEvents();
		EndPortalFrameEvent.registerEvents();
		TntThrowEvent.registerEvents();
		ChainLeashWolfEvent.registerEvents();
		WolfLootCarrierEvent.registerEvents();
		PreciseHarvestingEvent.registerEvents();
		TestSwordEvent.registerEvents();
		ItemsTweaksCommand.register();

		// 注册数据生成器
		// 注意：实际的数据生成器注册通常在 fabric.mod.json 中配置，而不是在这里直接调用

		LOGGER.info("Items Tweaks 加载成功");
	}
	
	/**
	 * 注册所有自定义物品
	 */
	private void registerItems() {
		LIGHT_TORCH_BLOCK = Registry.register(
				Registries.BLOCK,
				LIGHT_TORCH_BLOCK_KEY,
				new LightTorchBlock()
		);

		LEAF_LITTER_PICKAXE = Registry.register(
				Registries.ITEM,
				LeafLitterPickaxe.LEAF_LITTER_PICKAXE_KEY,
				new LeafLitterPickaxe()
		);

		LEAF_LITTER_SWORD = Registry.register(
				Registries.ITEM,
				LeafLitterSword.LEAF_LITTER_SWORD_KEY,
				new LeafLitterSword()
		);

		LEAF_LITTER_AXE = Registry.register(
				Registries.ITEM,
				LeafLitterAxe.LEAF_LITTER_AXE_KEY,
				new LeafLitterAxe()
		);

		LIGHT_TORCH = Registry.register(
				Registries.ITEM,
				LightTorch.LIGHT_TORCH_KEY,
				new LightTorch(LIGHT_TORCH_BLOCK)
		);

		GHAST_FIREBALL = Registry.register(
				Registries.ITEM,
				GhastFireballItem.GHAST_FIREBALL_KEY,
				new GhastFireballItem()
		);

		PRECISE_HARVESTING_2_BOOK = Registry.register(
				Registries.ITEM,
				PRECISE_HARVESTING_2_BOOK_KEY,
				new PreciseHarvestingBookItem(PRECISE_HARVESTING_2_BOOK_KEY, 2)
		);

		PRECISE_HARVESTING_3_BOOK = Registry.register(
				Registries.ITEM,
				PRECISE_HARVESTING_3_BOOK_KEY,
				new PreciseHarvestingBookItem(PRECISE_HARVESTING_3_BOOK_KEY, 3)
		);

		TEST_SWORD = Registry.register(
				Registries.ITEM,
				TestSwordItem.TEST_SWORD_KEY,
				new TestSwordItem()
		);

		NA_GRAIN = Registry.register(
				Registries.ITEM,
				NaGrainItem.NA_GRAIN_KEY,
				new NaGrainItem()
		);

		NA_SWORD = Registry.register(
				Registries.ITEM,
				NaSwordItem.NA_SWORD_KEY,
				new NaSwordItem()
		);

		ENDER_EYE_FISHING_ROD = Registry.register(
				Registries.ITEM,
				EnderEyeFishingRodItem.ENDER_EYE_FISHING_ROD_KEY,
				new EnderEyeFishingRodItem()
		);
	}
}
