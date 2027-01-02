package fr.shrektime.mobile.mixin;

import fr.shrektime.mobile.InputMode;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Compteur de FPS de Sodium Extra : caché avec une manette, plus petit aux doigts. Sans effet si le mod est absent ou a changé. */
@Pseudo
@Mixin(targets = "me.flashyreese.mods.sodiumextra.client.gui.SodiumExtraHud", remap = false)
abstract class HudFpsMixin {
    /** En bas à droite, il passait par-dessus l'armure et le bouton de l'inventaire. */
    @Unique private static final float SCALE = .6f;
    @Unique private boolean shrektime$scaled;

    @Inject(method = "onHudRender", at = @At("HEAD"), cancellable = true, require = 0)
    private void shrektime$before(GuiGraphicsExtractor g, DeltaTracker delta, CallbackInfo ci) {
        if (InputMode.reducedHud()) {
            ci.cancel();
            return;
        }
        shrektime$scaled = InputMode.current() == InputMode.TOUCH;
        if (!shrektime$scaled) return;
        g.pose().pushMatrix();
        g.pose().translate(g.guiWidth() * (1 - SCALE), g.guiHeight() * (1 - SCALE));
        g.pose().scale(SCALE, SCALE);
    }

    @Inject(method = "onHudRender", at = @At("RETURN"), require = 0)
    private void shrektime$after(GuiGraphicsExtractor g, DeltaTracker delta, CallbackInfo ci) {
        if (shrektime$scaled) g.pose().popMatrix();
        shrektime$scaled = false;
    }
}
