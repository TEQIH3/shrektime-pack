package fr.shrektime.mobile.screen;

import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Boutons tactiles des inventaires : fermer, envoyer la pile, prendre la moitié. */
public final class ContainerExtras {
    private static final int SIZE = 26, GAP = 4;
    private static boolean sQuickMove, sHalf;

    private ContainerExtras() {}

    public static void add(AbstractContainerScreen<?> screen) {
        sQuickMove = sHalf = false;
        List<AbstractWidget> widgets = Screens.getWidgets(screen);
        int x = screen.width - SIZE - 4, y = 4;
        widgets.add(new BedrockButton(x, y, SIZE, SIZE, "✕", BedrockButton.Style.RED, screen::onClose));
        y = screen.height / 2 - SIZE - GAP / 2;
        widgets.add(new BedrockButton(x, y, SIZE, SIZE, "⇄", BedrockButton.Style.DARK, () -> { sQuickMove = !sQuickMove; sHalf = false; })
                .toggle(() -> sQuickMove));
        widgets.add(new BedrockButton(x, y + SIZE + GAP, SIZE, SIZE, "½", BedrockButton.Style.DARK, () -> { sHalf = !sHalf; sQuickMove = false; })
                .toggle(() -> sHalf));
    }

    /** Transforme un toucher en Maj + clic (envoyer la pile) ou en clic droit (moitié, un par un). */
    public static MouseButtonEvent transform(MouseButtonEvent event) {
        if (event.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT || !(sQuickMove || sHalf)) return event;
        int button = sHalf ? GLFW.GLFW_MOUSE_BUTTON_RIGHT : event.button();
        int modifiers = sQuickMove ? event.modifiers() | GLFW.GLFW_MOD_SHIFT : event.modifiers();
        return new MouseButtonEvent(event.x(), event.y(), new MouseButtonInfo(button, modifiers));
    }
}
