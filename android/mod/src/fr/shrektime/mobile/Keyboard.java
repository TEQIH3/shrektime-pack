package fr.shrektime.mobile;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.input.MouseButtonEvent;

/** Ouvre le clavier du téléphone quand on écrit, et le referme après. */
public final class Keyboard {
    private static Screen last, shownFor;

    private Keyboard() {}

    static void tick(Minecraft client) {
        Screen screen = client.gui.screen();
        if (screen == last) return;
        last = screen;
        boolean touch = InputMode.current() != InputMode.DESKTOP;
        if (touch && screen instanceof ChatScreen) show(screen, 1f);
        else if (touch && (screen instanceof AbstractSignEditScreen || screen instanceof BookEditScreen)) show(screen, .75f);
        else if (shownFor != null && shownFor != screen) {
            shownFor = null;
            LauncherBridge.hideKeyboard();
        }
    }

    static boolean afterClick(Screen screen, MouseButtonEvent event, boolean consumed) {
        EditBox box = focused(screen);
        if (box != null && box.isMouseOver(event.x(), event.y()) && InputMode.current() != InputMode.DESKTOP) {
            show(screen, (box.getBottom() + 6f) / screen.height);
        }
        return consumed;
    }

    public static void show(Screen screen, float bottom) {
        shownFor = screen;
        LauncherBridge.showKeyboard(bottom);
    }

    private static EditBox focused(ContainerEventHandler parent) {
        GuiEventListener f = parent.getFocused();
        if (f instanceof EditBox box) return box;
        return f instanceof ContainerEventHandler c ? focused(c) : null;
    }
}
