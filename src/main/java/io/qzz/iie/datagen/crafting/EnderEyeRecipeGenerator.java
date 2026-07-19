package io.qzz.iie.datagen.crafting;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.recipe.RecipeExporter;
import net.minecraft.data.recipe.RecipeGenerator;
import net.minecraft.item.Items;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.RegistryWrapper;
import java.util.concurrent.CompletableFuture;

public class EnderEyeRecipeGenerator extends FabricRecipeProvider {
    public EnderEyeRecipeGenerator(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected RecipeGenerator getRecipeGenerator(RegistryWrapper.WrapperLookup registries, RecipeExporter exporter) {
        return new RecipeGenerator(registries, exporter) {
            @Override
            public void generate() {
                createEnderEyeRecipe(exporter);
            }

            private void createEnderEyeRecipe(RecipeExporter exporter) {
                createShapeless(RecipeCategory.MISC, Items.ENDER_EYE, 2)
                        .input(Items.ENDER_PEARL)
                        .input(Items.BLAZE_ROD)
                        .criterion(hasItem(Items.ENDER_PEARL), conditionsFromItem(Items.ENDER_PEARL))
                        .criterion(hasItem(Items.BLAZE_ROD), conditionsFromItem(Items.BLAZE_ROD))
                        .offerTo(exporter, "ender_eye_from_pearl_and_rod");
            }
        };
    }


    @Override
    public String getName() {
        return "Ender Eye Recipe Generator";
    }
}
