package io.qzz.iie.datagen;

import io.qzz.iie.ItemsTweaks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.recipe.RecipeExporter;
import net.minecraft.data.recipe.RecipeGenerator;
import net.minecraft.item.Items;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.RegistryWrapper;
import java.util.concurrent.CompletableFuture;

public class HardSnowBallRecipeGenerator extends FabricRecipeProvider {
    public HardSnowBallRecipeGenerator(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected RecipeGenerator getRecipeGenerator(RegistryWrapper.WrapperLookup registries, RecipeExporter exporter) {
        return new RecipeGenerator(registries, exporter) {
            @Override
            public void generate() {
                createHardSnowBallRecipe(exporter);
            }

            private void createHardSnowBallRecipe(RecipeExporter exporter) {
                createShaped(RecipeCategory.MISC, ItemsTweaks.HARD_SNOW_BALL)
                        .pattern("SSS")
                        .pattern("SSS")
                        .pattern("SSS")
                        .input('S', Items.SNOWBALL)
                        .criterion(hasItem(Items.SNOWBALL), conditionsFromItem(Items.SNOWBALL))
                        .offerTo(exporter, "hard_snow_ball");
            }
        };
    }

    @Override
    public String getName() {
        return "Hard Snow Ball Recipe Generator";
    }
}