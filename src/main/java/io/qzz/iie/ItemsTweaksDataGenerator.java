package io.qzz.iie;

import io.qzz.iie.datagen.cooking.BreezeRodSmeltingGen;
import io.qzz.iie.datagen.crafting.DiamondRecipeGen;
import io.qzz.iie.datagen.crafting.EnderEyeRecipeGenerator;
import io.qzz.iie.datagen.crafting.EnderEyeFishingRodRecipeGenerator;
import io.qzz.iie.datagen.crafting.IronChainArmorRecipeGenerator;
import io.qzz.iie.datagen.crafting.LeafLitterAxeRecipeGenerator;
import io.qzz.iie.datagen.crafting.LeafLitterFlowerRecipeGenerator;
import io.qzz.iie.datagen.crafting.LeafLitterPickaxeRecipeGenerator;
import io.qzz.iie.datagen.crafting.LeafLitterSwordRecipeGenerator;
import io.qzz.iie.datagen.crafting.LeafLitterToPlanksRecipeGenerator;
import io.qzz.iie.datagen.crafting.MyRecipeGenerator;
import io.qzz.iie.datagen.crafting.NaRecipeGenerator;
import io.qzz.iie.datagen.crafting.ObsidianRecipeGen;
import io.qzz.iie.datagen.crafting.WoolToThreadRecipeGen;
import io.qzz.iie.datagen.smithing.DiamondEquipmentForgingGen;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;


public class ItemsTweaksDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();

		// 注册所有独立的配方生成器
		pack.addProvider(EnderEyeRecipeGenerator::new);
		pack.addProvider(EnderEyeFishingRodRecipeGenerator::new);
		pack.addProvider(LeafLitterPickaxeRecipeGenerator::new);
		pack.addProvider(LeafLitterSwordRecipeGenerator::new);
		pack.addProvider(LeafLitterAxeRecipeGenerator::new);
		pack.addProvider(LeafLitterToPlanksRecipeGenerator::new);
		pack.addProvider(LeafLitterFlowerRecipeGenerator::new);
		pack.addProvider(ObsidianRecipeGen::new);
		pack.addProvider(DiamondRecipeGen::new);
		pack.addProvider(DiamondEquipmentForgingGen::new);
		pack.addProvider(WoolToThreadRecipeGen::new);
		pack.addProvider(BreezeRodSmeltingGen::new);
		pack.addProvider(IronChainArmorRecipeGenerator::new);
		pack.addProvider(NaRecipeGenerator::new);
		// 保留原有的占位提供者
		pack.addProvider(MyRecipeGenerator::new);
	}
}
