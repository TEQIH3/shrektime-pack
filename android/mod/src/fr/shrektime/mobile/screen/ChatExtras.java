package fr.shrektime.mobile.screen;

import fr.shrektime.mobile.Keyboard;
import fr.shrektime.mobile.Shortcuts;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Barre tactile au-dessus de la ligne de saisie du tchat. Le tchat reste celui du jeu, avec ses mods. */
public final class ChatExtras {
    private static final int H = 20, GAP = 3, QCOMMAND_STEP = 22;

    private ChatExtras() {}

    public static void add(ChatScreen screen) {
        List<AbstractWidget> widgets = Screens.getWidgets(screen);
        int y = screen.height - 14 - H - 2;

        int right = screen.width - 2 - qcommandWidth(screen);
        right = put(widgets, right, y, 54, "Envoyer", BedrockButton.Style.GREEN, () -> key(screen, GLFW.GLFW_KEY_ENTER));
        right = put(widgets, right, y, 28, "Tab", BedrockButton.Style.DARK, () -> key(screen, GLFW.GLFW_KEY_TAB));
        right = put(widgets, right, y, 20, "↓", BedrockButton.Style.DARK, () -> { screen.moveInHistory(1); focusInput(screen); });
        right = put(widgets, right, y, 20, "↑", BedrockButton.Style.DARK, () -> { screen.moveInHistory(-1); focusInput(screen); });

        int x = 2;
        widgets.add(new BedrockButton(x, y, 20, H, "✕", BedrockButton.Style.RED, screen::onClose));
        x += 20 + GAP;
        widgets.add(new BedrockButton(x, y, 64, H, "Raccourcis", BedrockButton.Style.DARK,
                () -> Minecraft.getInstance().gui.setScreen(new ShortcutsScreen(null))));
        x += 64 + GAP;
        if (Shortcuts.QCOMMAND) return; // QCommand les affiche déjà en icônes, au bord droit
        for (Shortcuts.Shortcut shortcut : Shortcuts.all()) {
            int w = Minecraft.getInstance().font.width(shortcut.label()) + 10;
            if (x + w > right) break;
            widgets.add(new BedrockButton(x, y, w, H, shortcut.label(), BedrockButton.Style.DARK, () -> Shortcuts.run(shortcut)));
            x += w + GAP;
        }
    }

    /** Place prise par les icônes de QCommand : des colonnes de boutons de 20, plus son bouton « + ». */
    private static int qcommandWidth(ChatScreen screen) {
        if (!Shortcuts.QCOMMAND) return 0;
        int perColumn = Math.max(1, (screen.height - 40) / QCOMMAND_STEP + 1);
        int columns = (Shortcuts.all().size() + 1 + perColumn - 1) / perColumn;
        return 4 + columns * QCOMMAND_STEP;
    }

    private static int put(List<AbstractWidget> widgets, int right, int y, int w, String label, BedrockButton.Style style, Runnable action) {
        widgets.add(new BedrockButton(right - w, y, w, H, label, style, action));
        return right - w - GAP;
    }

    private static void key(ChatScreen screen, int key) {
        focusInput(screen);
        screen.keyPressed(new KeyEvent(key, 0, 0));
        if (Minecraft.getInstance().gui.screen() == screen) Keyboard.show(screen, 1f);
    }

    /** Un appui sur un bouton prend le curseur : on le rend au champ de texte. */
    private static void focusInput(ChatScreen screen) {
        for (var child : screen.children()) {
            if (child instanceof EditBox box) {
                screen.setFocused(box);
                return;
            }
        }
    }
}
