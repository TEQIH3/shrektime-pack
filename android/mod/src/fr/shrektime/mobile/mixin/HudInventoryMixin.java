package fr.shrektime.mobile.mixin;

import fr.shrektime.mobile.InputMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Armure et potions d'Inventory HUD, cachée avec une manette. Sans effet si le mod est absent ou a changé. */
@Pseudo
@Mixin(targets = {"dlovin.inventoryhud.gui.overlays.ArmorOverlay", "dlovin.inventoryhud.gui.overlays.InventoryOverlay", "dlovin.inventoryhud.gui.overlays.PotionOverlay"}, remap = false)
abstract class HudInventoryMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0)
    private void shrektime$hide(CallbackInfo ci) { if (InputMode.reducedHud()) ci.cancel(); }
}
