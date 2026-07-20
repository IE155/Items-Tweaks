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

/** Generates the shapeless ender-eye fishing rod recipe. */
public final class EnderEyeFishingRodRecipeGenerator extends FabricRecipeProvider {
    public EnderEyeFishingRodRecipeGenerator(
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
                createShapeless(RecipeCategory.TOOLS, ItemsTweaks.ENDER_EYE_FISHING_ROD)
                        .input(Items.ENDER_EYE)
                        .input(Items.FISHING_ROD)
                        .criterion(hasItem(Items.ENDER_EYE), conditionsFromItem(Items.ENDER_EYE))
                        .criterion(hasItem(Items.FISHING_ROD), conditionsFromItem(Items.FISHING_ROD))
                        .offerTo(exporter, "ender_eye_fishing_rod");
            }
        };
    }

    @Override
    public String getName() {
        return "Ender Eye Fishing Rod Recipe Generator";
    }
}
