package com.example.macroswitch.mixin;

import com.example.macroswitch.MacroBlocker;
import meteordevelopment.meteorclient.systems.macros.Macro;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Macro.class, remap = false)
public class MacroMixin {
    // Only the keybind path is blocked, not the .macro command.
    @Inject(method = "onAction(ZII)Z", at = @At("HEAD"), cancellable = true)
    private void macroswitch$block(boolean isKey, int value, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (MacroBlocker.isBlocked(((Macro) (Object) this).name.get())) cir.setReturnValue(false);
    }
}
