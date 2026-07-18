package io.qzz.iie.newitems;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;

/**
 * A mod-owned anvil ingredient representing Precise Harvesting level II or III.
 */
public final class PreciseHarvestingBookItem extends Item {
    private final int level;

    public PreciseHarvestingBookItem(RegistryKey<Item> key, int level) {
        super(new Item.Settings()
                .registryKey(key)
                .maxCount(1)
                // Reuse Minecraft's enchanted-book model and texture directly.
                .component(DataComponentTypes.ITEM_MODEL, Identifier.ofVanilla("enchanted_book")));
        this.level = level;
    }

    public int getLevel() {
        return level;
    }
}
