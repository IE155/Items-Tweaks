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

/** Generates the sodium grain and Na Sword recipes. */
public final class NaRecipeGenerator extends FabricRecipeProvider {
    public NaRecipeGenerator(
            FabricDataOutput output,
            CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture
    ) {
        super(output, registriesFuture);
    }

    @Override
    protected RecipeGenerator getRecipeGenerator(RegistryWrapper.WrapperLookup registries, RecipeExporter exporter) {
        return new RecipeGenerator(registries, exporter) {
            @Override
            public void generate() {
                createShapeless(RecipeCategory.MISC, ItemsTweaks.NA_GRAIN)
                        .input(Items.HONEY_BOTTLE)
                        .input(Items.PRISMARINE_CRYSTALS)
                        .criterion(hasItem(Items.HONEY_BOTTLE), conditionsFromItem(Items.HONEY_BOTTLE))
                        .criterion(hasItem(Items.PRISMARINE_CRYSTALS), conditionsFromItem(Items.PRISMARINE_CRYSTALS))
                        .offerTo(exporter, "na_grain");

                createShaped(RecipeCategory.COMBAT, ItemsTweaks.NA_SWORD)
                        .pattern(" N ")
                        .pattern(" N ")
                        .pattern(" S ")
                        .input('N', ItemsTweaks.NA_GRAIN)
                        .input('S', Items.STICK)
                        .criterion(hasItem(ItemsTweaks.NA_GRAIN), conditionsFromItem(ItemsTweaks.NA_GRAIN))
                        .offerTo(exporter, "na_sword");
            }
        };
    }

    @Override
    public String getName() {
        return "Na Sword Recipe Generator";
    }
}
