package io.qzz.iie.datagen.crafting;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.recipe.RecipeExporter;
import net.minecraft.data.recipe.RecipeGenerator;
import net.minecraft.item.Items;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.RegistryWrapper;

import java.util.concurrent.CompletableFuture;

/**
 * Generates crafting recipes for the vanilla chainmail armor set using iron chains.
 */
public final class IronChainArmorRecipeGenerator extends FabricRecipeProvider {
    public IronChainArmorRecipeGenerator(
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
                createShaped(RecipeCategory.COMBAT, Items.CHAINMAIL_HELMET)
                        .pattern("CCC")
                        .pattern("C C")
                        .input('C', Items.IRON_CHAIN)
                        .criterion(hasItem(Items.IRON_CHAIN), conditionsFromItem(Items.IRON_CHAIN))
                        .offerTo(exporter, "chainmail_helmet_from_iron_chain");

                createShaped(RecipeCategory.COMBAT, Items.CHAINMAIL_CHESTPLATE)
                        .pattern("C C")
                        .pattern("CCC")
                        .pattern("CCC")
                        .input('C', Items.IRON_CHAIN)
                        .criterion(hasItem(Items.IRON_CHAIN), conditionsFromItem(Items.IRON_CHAIN))
                        .offerTo(exporter, "chainmail_chestplate_from_iron_chain");

                createShaped(RecipeCategory.COMBAT, Items.CHAINMAIL_LEGGINGS)
                        .pattern("CCC")
                        .pattern("C C")
                        .pattern("C C")
                        .input('C', Items.IRON_CHAIN)
                        .criterion(hasItem(Items.IRON_CHAIN), conditionsFromItem(Items.IRON_CHAIN))
                        .offerTo(exporter, "chainmail_leggings_from_iron_chain");

                createShaped(RecipeCategory.COMBAT, Items.CHAINMAIL_BOOTS)
                        .pattern("C C")
                        .pattern("C C")
                        .input('C', Items.IRON_CHAIN)
                        .criterion(hasItem(Items.IRON_CHAIN), conditionsFromItem(Items.IRON_CHAIN))
                        .offerTo(exporter, "chainmail_boots_from_iron_chain");
            }
        };
    }

    @Override
    public String getName() {
        return "Iron Chain Armor Recipe Generator";
    }
}
