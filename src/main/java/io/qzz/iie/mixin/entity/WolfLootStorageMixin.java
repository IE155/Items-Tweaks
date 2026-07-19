package io.qzz.iie.mixin.entity;

import io.qzz.iie.events.entity.WolfLootStorage;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/** Stores a wolf's undelivered loot in its normal entity save data. */
@Mixin(WolfEntity.class)
public abstract class WolfLootStorageMixin implements WolfLootStorage {
    @Unique
    private static final String ITEMS_TWEAKS_CARRIED_LOOT = "items_tweaks_carried_loot";

    @Unique
    private final List<ItemStack> itemsTweaks$carriedLoot = new ArrayList<>();

    @Override
    public List<ItemStack> itemsTweaks$getCarriedLoot() {
        return itemsTweaks$carriedLoot;
    }

    @Inject(method = "writeCustomData", at = @At("TAIL"))
    private void itemsTweaks$writeCarriedLoot(WriteView view, CallbackInfo ci) {
        if (!itemsTweaks$carriedLoot.isEmpty()) {
            view.put(ITEMS_TWEAKS_CARRIED_LOOT, ItemStack.CODEC.listOf(), itemsTweaks$carriedLoot);
        }
    }

    @Inject(method = "readCustomData", at = @At("TAIL"))
    private void itemsTweaks$readCarriedLoot(ReadView view, CallbackInfo ci) {
        itemsTweaks$carriedLoot.clear();
        view.read(ITEMS_TWEAKS_CARRIED_LOOT, ItemStack.CODEC.listOf())
                .ifPresent(stacks -> stacks.stream()
                        .filter(stack -> !stack.isEmpty())
                        .map(ItemStack::copy)
                        .forEach(itemsTweaks$carriedLoot::add));
    }
}
