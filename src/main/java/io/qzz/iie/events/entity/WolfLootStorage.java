package io.qzz.iie.events.entity;

import net.minecraft.item.ItemStack;

import java.util.List;

/** Persistent storage attached to a tamed wolf by {@code WolfLootStorageMixin}. */
public interface WolfLootStorage {
    List<ItemStack> itemsTweaks$getCarriedLoot();
}
