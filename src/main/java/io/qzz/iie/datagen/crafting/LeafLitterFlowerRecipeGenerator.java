package io.qzz.iie.datagen.crafting;

import io.qzz.iie.ItemsTweaks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.recipe.RecipeExporter;
import net.minecraft.data.recipe.RecipeGenerator;
import net.minecraft.item.Items;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.RegistryWrapper;
import java.util.concurrent.CompletableFuture;

public class LeafLitterFlowerRecipeGenerator extends FabricRecipeProvider {
    public LeafLitterFlowerRecipeGenerator(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected RecipeGenerator getRecipeGenerator(RegistryWrapper.WrapperLookup registries, RecipeExporter exporter) {
        return new RecipeGenerator(registries, exporter) {
            @Override
            public void generate() {
                createLeafLitterPickaxeWithFlowers(exporter);
                createLeafLitterSwordWithFlowers(exporter);
                createLeafLitterAxeWithFlowers(exporter);
            }

            private void createLeafLitterPickaxeWithFlowers(RecipeExporter exporter) {
                // 使用蒲公英制作叶子镐（作为野花的替代品）
                createShaped(RecipeCategory.TOOLS, ItemsTweaks.LEAF_LITTER_PICKAXE)
                        .pattern("LLL")
                        .pattern(" S ")
                        .pattern(" S ")
                        .input('L', Items.WILDFLOWERS)
                        .input('S', Items.STICK)
                        .criterion(hasItem(Items.WILDFLOWERS), conditionsFromItem(Items.WILDFLOWERS))
                        .offerTo(exporter, "leaf_litter_pickaxe_from_wildflowers");

                // 使用粉红郁金香制作叶子镐（作为粉红色花簇的替代品）
                createShaped(RecipeCategory.TOOLS, ItemsTweaks.LEAF_LITTER_PICKAXE)
                        .pattern("LLL")
                        .pattern(" S ")
                        .pattern(" S ")
                        .input('L', Items.PINK_PETALS)
                        .input('S', Items.STICK)
                        .criterion(hasItem(Items.PINK_PETALS), conditionsFromItem(Items.PINK_PETALS))
                        .offerTo(exporter, "leaf_litter_pickaxe_from_pink_petals");
            }

            private void createLeafLitterSwordWithFlowers(RecipeExporter exporter) {
                // 使用蒲公英制作叶子剑（作为野花的替代品）
                createShaped(RecipeCategory.TOOLS, ItemsTweaks.LEAF_LITTER_SWORD)
                        .pattern("L")
                        .pattern("L")
                        .pattern("S")
                        .input('L', Items.WILDFLOWERS)
                        .input('S', Items.STICK)
                        .criterion(hasItem(Items.WILDFLOWERS), conditionsFromItem(Items.WILDFLOWERS))
                        .offerTo(exporter, "leaf_litter_sword_from_wildflowers");

                // 使用粉红郁金香制作叶子剑（作为粉红色花簇的替代品）
                createShaped(RecipeCategory.TOOLS, ItemsTweaks.LEAF_LITTER_SWORD)
                        .pattern("L")
                        .pattern("L")
                        .pattern("S")
                        .input('L', Items.PINK_PETALS)
                        .input('S', Items.STICK)
                        .criterion(hasItem(Items.PINK_PETALS), conditionsFromItem(Items.PINK_PETALS))
                        .offerTo(exporter, "leaf_litter_sword_from_pink_petals");
            }

            private void createLeafLitterAxeWithFlowers(RecipeExporter exporter) {
                // 使用蒲公英制作叶子斧（作为野花的替代品）
                createShaped(RecipeCategory.TOOLS, ItemsTweaks.LEAF_LITTER_AXE)
                        .pattern("LL")
                        .pattern("SL")
                        .pattern(" S")
                        .input('L', Items.WILDFLOWERS)
                        .input('S', Items.STICK)
                        .criterion(hasItem(Items.WILDFLOWERS), conditionsFromItem(Items.WILDFLOWERS))
                        .offerTo(exporter, "leaf_litter_axe_from_wildflowers");

                // 使用粉红郁金香制作叶子斧（作为粉红色花簇的替代品）
                createShaped(RecipeCategory.TOOLS, ItemsTweaks.LEAF_LITTER_AXE)
                        .pattern("LL")
                        .pattern("SL")
                        .pattern(" S")
                        .input('L', Items.PINK_PETALS)
                        .input('S', Items.STICK)
                        .criterion(hasItem(Items.PINK_PETALS), conditionsFromItem(Items.PINK_PETALS))
                        .offerTo(exporter, "leaf_litter_axe_from_pink_petals");
            }
        };
    }

    @Override
    public String getName() {
        return "Leaf Litter Flower Recipe Generator";
    }
}
