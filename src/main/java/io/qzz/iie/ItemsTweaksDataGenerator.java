package io.qzz.iie;

import io.qzz.iie.datagen.BreezeRodSmeltingGen;
import io.qzz.iie.datagen.DiamondEquipmentForgingGen;
import io.qzz.iie.datagen.DiamondRecipeGen;
import io.qzz.iie.datagen.EnderEyeRecipeGenerator;
import io.qzz.iie.datagen.LeafLitterAxeRecipeGenerator;
import io.qzz.iie.datagen.LeafLitterFlowerRecipeGenerator;
import io.qzz.iie.datagen.LeafLitterPickaxeRecipeGenerator;
import io.qzz.iie.datagen.LeafLitterSwordRecipeGenerator;
import io.qzz.iie.datagen.LeafLitterToPlanksRecipeGenerator;
import io.qzz.iie.datagen.MyRecipeGenerator;
import io.qzz.iie.datagen.ObsidianRecipeGen;
import io.qzz.iie.datagen.WoolToThreadRecipeGen;
import io.qzz.iie.datagen.IronChainArmorRecipeGenerator;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;


public class ItemsTweaksDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();

		// 注册所有独立的配方生成器
		pack.addProvider(EnderEyeRecipeGenerator::new);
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
		// 保留原有的占位提供者
		pack.addProvider(MyRecipeGenerator::new);
	}
}
