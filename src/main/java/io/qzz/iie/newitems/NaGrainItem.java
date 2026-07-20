package io.qzz.iie.newitems;

import io.qzz.iie.ItemsTweaks;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

/** Sodium grains, used as the crafting material for the Na Sword. */
public final class NaGrainItem extends Item {
    public static final RegistryKey<Item> NA_GRAIN_KEY = RegistryKey.of(
            RegistryKeys.ITEM,
            Identifier.of(ItemsTweaks.MOD_ID, "na_grain")
    );

    public NaGrainItem() {
        super(new Item.Settings()
                .registryKey(NA_GRAIN_KEY)
                .maxCount(64));
    }
}
