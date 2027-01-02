package fr.shrektime.mobile.mixin;

import fr.shrektime.mobile.InputMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Infobulle Jade, cachée avec une manette. Sans effet si le mod est absent ou a changé. */
@Pseudo
@Mixin(targets = "snownee.jade.overlay.OverlayRenderer", remap = false)
abstract class HudJadeMixin {
    @Inject(method = "renderOverlay478757", at = @At("HEAD"), cancellable = true, require = 0)
    private static void shrektime$hide(CallbackInfo ci) { if (InputMode.reducedHud()) ci.cancel(); }
}
