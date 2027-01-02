package fr.shrektime.mobile;

import fr.shrektime.mobile.mixin.ContainerScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.inventory.Slot;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Croix directionnelle dans les menus : le curseur saute d'un bouton ou d'une case à l'autre, comme sur Bedrock.
 * Le launcher envoie les flèches du clavier ; A clique ensuite à l'endroit du curseur.
 */
final class GamepadNavigation {
    /** Plus c'est grand, plus on préfère un bouton bien aligné à un bouton proche. */
    private static final double SIDE_COST = 2.5;

    private GamepadNavigation() {}

    /** @return faux si la touche a été utilisée pour déplacer le curseur */
    static boolean allowKey(Screen screen, KeyEvent event) {
        if (InputMode.current() != InputMode.GAMEPAD) return true;
        int dx = event.key() == GLFW.GLFW_KEY_RIGHT ? 1 : event.key() == GLFW.GLFW_KEY_LEFT ? -1 : 0;
        int dy = event.key() == GLFW.GLFW_KEY_DOWN ? 1 : event.key() == GLFW.GLFW_KEY_UP ? -1 : 0;
        if (dx == 0 && dy == 0) return true;

        Minecraft client = Minecraft.getInstance();
        double x = client.mouseHandler.getScaledXPos(client.getWindow()), y = client.mouseHandler.getScaledYPos(client.getWindow());
        ScreenRectangle best = null;
        double bestCost = Double.MAX_VALUE;
        for (ScreenRectangle r : targets(screen)) {
            double cx = centerX(r) - x, cy = centerY(r) - y;
            double forward = cx * dx + cy * dy, side = Math.abs(dx != 0 ? cy : cx);
            // le curseur est déjà dessus, ou c'est dans l'autre sens
            if (forward < 3 || r.containsPoint((int) x, (int) y)) continue;
            // un large bouton reste « en face » sur toute sa longueur
            double half = (dx != 0 ? r.height() : r.width()) / 2.0;
            // à égalité, la gauche d'abord
            double cost = forward + SIDE_COST * Math.max(0, side - half) + centerX(r) * .02;
            if (cost >= bestCost) continue;
            best = r;
            bestCost = cost;
        }
        if (best != null) LauncherBridge.moveCursor((float) (centerX(best) / screen.width), (float) (centerY(best) / screen.height));
        else if (dy != 0) screen.mouseScrolled(x, y, 0, -dy);
        return false;
    }

    private static double centerX(ScreenRectangle r) { return r.left() + r.width() / 2.0; }
    private static double centerY(ScreenRectangle r) { return r.top() + r.height() / 2.0; }

    private static List<ScreenRectangle> targets(Screen screen) {
        List<ScreenRectangle> out = new ArrayList<>();
        collect(screen, new ScreenRectangle(0, 0, screen.width, screen.height), out);
        if (screen instanceof AbstractContainerScreen<?> container) {
            ContainerScreenAccessor pos = (ContainerScreenAccessor) container;
            for (Slot slot : container.getMenu().slots) {
                if (slot.isActive()) out.add(new ScreenRectangle(pos.shrektime$left() + slot.x, pos.shrektime$top() + slot.y, 16, 16));
            }
        }
        return out;
    }

    private static void collect(ContainerEventHandler parent, ScreenRectangle clip, List<ScreenRectangle> out) {
        for (GuiEventListener child : parent.children()) {
            if (child instanceof AbstractWidget w && (!w.visible || !w.active)) continue;
            ScreenRectangle r = child.getRectangle();
            if (child instanceof ContainerEventHandler container) {
                int before = out.size();
                // les lignes d'une liste qui défile dépassent : on ne garde que ce qui est à l'écran
                collect(container, child instanceof AbstractSelectionList<?> ? intersect(clip, r) : clip, out);
                if (out.size() > before || child instanceof AbstractSelectionList<?>) continue;
            }
            if (r.width() > 0 && r.height() > 0 && clip.containsPoint((int) centerX(r), (int) centerY(r))) out.add(r);
        }
    }

    private static ScreenRectangle intersect(ScreenRectangle a, ScreenRectangle b) {
        ScreenRectangle r = a.intersection(b);
        return r == null ? ScreenRectangle.empty() : r;
    }
}
