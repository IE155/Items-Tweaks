package io.qzz.iie.newitems;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import io.qzz.iie.ItemsTweaks;

public class HardSnowBall extends Item {
    public static final RegistryKey<Item> HARD_SNOW_BALL_KEY = RegistryKey.of(
            RegistryKeys.ITEM, Identifier.of(ItemsTweaks.MOD_ID, "hard_snow_ball"));

    public HardSnowBall() {
        super(new Item.Settings()
                .registryKey(HARD_SNOW_BALL_KEY)
                .maxCount(64)
                // 雪球作为投射物不应该有耐久，因为投掷时不损耗
                .component(DataComponentTypes.ATTRIBUTE_MODIFIERS, Items.SNOWBALL.getComponents().get(DataComponentTypes.ATTRIBUTE_MODIFIERS))
        );
    }

    // 雪球作为投射物，不应该有耐久或附魔属性
    // 因为它们在投掷时不会损耗


    }
