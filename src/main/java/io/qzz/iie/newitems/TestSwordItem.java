package io.qzz.iie.newitems;

import io.qzz.iie.ItemsTweaks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

/** A development sword whose ordinary attack-damage modifier is deliberately -1. */
public final class TestSwordItem extends Item {
    public static final RegistryKey<Item> TEST_SWORD_KEY = RegistryKey.of(
            RegistryKeys.ITEM,
            Identifier.of(ItemsTweaks.MOD_ID, "test_sword")
    );

    public TestSwordItem() {
        super(new Item.Settings()
                .registryKey(TEST_SWORD_KEY)
                .maxCount(1)
                .component(
                        DataComponentTypes.ATTRIBUTE_MODIFIERS,
                        AttributeModifiersComponent.builder()
                                .add(
                                        EntityAttributes.ATTACK_DAMAGE,
                                        new EntityAttributeModifier(
                                                Item.BASE_ATTACK_DAMAGE_MODIFIER_ID,
                                                -1.0D,
                                                EntityAttributeModifier.Operation.ADD_VALUE
                                        ),
                                        AttributeModifierSlot.MAINHAND
                                )
                                .build()
                ));
    }
}
