package fr.shrektime.mobile.mixin;

import fr.shrektime.mobile.screen.ContainerExtras;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(AbstractContainerScreen.class)
abstract class ContainerScreenMixin {
    // après les boutons de l'écran, qui doivent garder le vrai clic
    @ModifyVariable(method = "mouseClicked", argsOnly = true, at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/gui/screens/Screen;mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z"))
    private MouseButtonEvent shrektime$click(MouseButtonEvent event) { return ContainerExtras.transform(event); }

    @ModifyVariable(method = {"mouseReleased", "mouseDragged"}, at = @At("HEAD"), argsOnly = true)
    private MouseButtonEvent shrektime$release(MouseButtonEvent event) { return ContainerExtras.transform(event); }
}
