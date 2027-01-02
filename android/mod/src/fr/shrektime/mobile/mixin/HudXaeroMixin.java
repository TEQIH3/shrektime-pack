package fr.shrektime.mobile.mixin;

import fr.shrektime.mobile.InputMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Minimap Xaero, cachée avec une manette. Sans effet si le mod est absent ou a changé. */
@Pseudo
@Mixin(targets = "xaero.hud.render.HudRenderer", remap = false)
abstract class HudXaeroMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0)
    private void shrektime$hide(CallbackInfo ci) { if (InputMode.reducedHud()) ci.cancel(); }
}
