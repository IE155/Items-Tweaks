package io.qzz.iie.mixin.accessor;

import net.minecraft.screen.ScreenHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ScreenHandler.class)
public interface ScreenHandlerInvoker {
    @Invoker("sendContentUpdates")
    void itemsTweaks$sendContentUpdates();
}
