package io.qzz.iie.mixin.enchanting;

import io.qzz.iie.ItemsTweaks;
import io.qzz.iie.mixin.accessor.ForgingScreenHandlerAccessor;
import io.qzz.iie.mixin.accessor.ScreenHandlerInvoker;
import io.qzz.iie.newitems.PreciseHarvestingBookItem;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.Property;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds the custom Precise Harvesting book upgrade path to the vanilla anvil.
 */
@Mixin(AnvilScreenHandler.class)
public abstract class AnvilPreciseHarvestingMixin {
    @Shadow @Final private Property levelCost;
    @Shadow private int repairItemUsage;
    @Shadow private boolean keepSecondSlot;

    @Inject(method = "updateResult", at = @At("HEAD"), cancellable = true)
    private void itemsTweaks$createPreciseHarvestingResult(CallbackInfo ci) {
        Inventory input = getInput();
        ItemStack first = input.getStack(0);
        ItemStack second = input.getStack(1);
        if (first.isEmpty() || second.isEmpty()) {
            return;
        }

        ItemStack result = getResult(first, second);
        if (result.isEmpty()) {
            return;
        }

        repairItemUsage = 0;
        keepSecondSlot = false;
        levelCost.set(getCost(result));
        getOutput().setStack(0, result);
        ((ScreenHandlerInvoker) (Object) this).itemsTweaks$sendContentUpdates();
        ci.cancel();
    }

    private ItemStack getResult(ItemStack first, ItemStack second) {
        if (isVanillaSilkTouchBook(first) && isVanillaSilkTouchBook(second)) {
            return new ItemStack(ItemsTweaks.PRECISE_HARVESTING_2_BOOK);
        }

        if (isPreciseBook(first, 2) && isPreciseBook(second, 2)) {
            return new ItemStack(ItemsTweaks.PRECISE_HARVESTING_3_BOOK);
        }

        if (!isSupportedTool(first) || !(second.getItem() instanceof PreciseHarvestingBookItem book)) {
            return ItemStack.EMPTY;
        }

        RegistryEntry<net.minecraft.enchantment.Enchantment> silkTouch = getSilkTouchEnchantment();
        if (silkTouch == null || EnchantmentHelper.getLevel(silkTouch, first) >= book.getLevel()) {
            return ItemStack.EMPTY;
        }

        ItemStack result = first.copy();
        EnchantmentHelper.apply(result, enchantments -> enchantments.set(silkTouch, book.getLevel()));
        result.set(DataComponentTypes.REPAIR_COST, first.getOrDefault(DataComponentTypes.REPAIR_COST, 0) + book.getLevel());
        return result;
    }

    private boolean isVanillaSilkTouchBook(ItemStack stack) {
        RegistryEntry<net.minecraft.enchantment.Enchantment> silkTouch = getSilkTouchEnchantment();
        ItemEnchantmentsComponent enchantments = stack.getOrDefault(
                DataComponentTypes.STORED_ENCHANTMENTS,
                ItemEnchantmentsComponent.DEFAULT
        );
        return silkTouch != null
                && stack.isOf(Items.ENCHANTED_BOOK)
                // 只允许两本“纯精准采集 I”合成，不能吞掉书上的其他附魔。
                && enchantments.getSize() == 1
                && enchantments.getLevel(silkTouch) == 1;
    }

    private static boolean isPreciseBook(ItemStack stack, int level) {
        return stack.getItem() instanceof PreciseHarvestingBookItem book && book.getLevel() == level;
    }

    private static boolean isSupportedTool(ItemStack stack) {
        return stack.isIn(ItemTags.SWORDS) || stack.isIn(ItemTags.PICKAXES);
    }

    private RegistryEntry<net.minecraft.enchantment.Enchantment> getSilkTouchEnchantment() {
        return getPlayer().getEntityWorld().getRegistryManager()
                .getOrThrow(RegistryKeys.ENCHANTMENT)
                .getEntry(Enchantments.SILK_TOUCH.getValue())
                .orElse(null);
    }

    private static int getCost(ItemStack result) {
        return isPreciseBook(result, 3) ? 20 : isPreciseBook(result, 2) ? 10 : 5;
    }

    private Inventory getInput() {
        return ((ForgingScreenHandlerAccessor) (Object) this).itemsTweaks$getInput();
    }

    private net.minecraft.inventory.CraftingResultInventory getOutput() {
        return ((ForgingScreenHandlerAccessor) (Object) this).itemsTweaks$getOutput();
    }

    private net.minecraft.entity.player.PlayerEntity getPlayer() {
        return ((ForgingScreenHandlerAccessor) (Object) this).itemsTweaks$getPlayer();
    }
}
