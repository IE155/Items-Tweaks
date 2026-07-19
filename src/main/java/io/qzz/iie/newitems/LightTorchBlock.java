package io.qzz.iie.newitems;

import io.qzz.iie.ItemsTweaks;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;

/** A placeable torch-like light source with the same light level as a vanilla torch. */
public final class LightTorchBlock extends Block {
    public LightTorchBlock() {
        super(AbstractBlock.Settings.copy(Blocks.TORCH)
                .registryKey(ItemsTweaks.LIGHT_TORCH_BLOCK_KEY)
                .luminance(state -> 14));
    }
}
