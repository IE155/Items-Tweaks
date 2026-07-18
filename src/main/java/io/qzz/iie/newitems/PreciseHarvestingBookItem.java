package io.qzz.iie.newitems;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Rarity;

import java.util.List;

/**
 * A mod-owned anvil ingredient representing Precise Harvesting level II or III.
 */
public final class PreciseHarvestingBookItem extends Item {
    private final int level;

    public PreciseHarvestingBookItem(RegistryKey<Item> key, int level) {
        super(new Item.Settings()
                .registryKey(key)
                .maxCount(1)
                .component(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true)
                // Keep the item title identical to a vanilla enchanted book.
                .component(DataComponentTypes.ITEM_NAME, Text.translatable(Items.ENCHANTED_BOOK.getTranslationKey()))
                // Display the enchantment as the book's lore, like a vanilla enchanted book tooltip.
                .component(DataComponentTypes.LORE, new LoreComponent(List.of(
                        Text.translatable("enchantment.minecraft.silk_touch")
                                .append(" " + toRoman(level))
                                .formatted(Formatting.GRAY)
                )))
                .rarity(Rarity.UNCOMMON));
        this.level = level;
    }

    public int getLevel() {
        return level;
    }

    private static String toRoman(int level) {
        return switch (level) {
            case 2 -> "II";
            case 3 -> "III";
            default -> Integer.toString(level);
        };
    }
}
