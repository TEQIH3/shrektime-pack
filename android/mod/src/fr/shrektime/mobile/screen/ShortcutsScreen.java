package fr.shrektime.mobile.screen;

import fr.shrektime.mobile.Shortcuts;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Raccourcis de commandes : un appui lance la commande. « Modifier » permet d'en ajouter ou d'en retirer. */
public class ShortcutsScreen extends Screen {
    private static final int COLUMNS = 4, ROWS = 5, H = 28, GAP = 4;
    private final Screen mParent;
    private boolean mEditing;
    private int mPage;

    public ShortcutsScreen(Screen parent) {
        super(Component.literal("Raccourcis"));
        mParent = parent;
    }

    @Override
    protected void init() {
        List<Shortcuts.Shortcut> shortcuts = Shortcuts.all();
        int perPage = COLUMNS * ROWS, pages = Math.max(1, (shortcuts.size() + perPage - 1) / perPage);
        mPage = Math.clamp(mPage, 0, pages - 1);
        int w = Math.min(110, (width - 20 - GAP * (COLUMNS - 1)) / COLUMNS);
        int left = (width - w * COLUMNS - GAP * (COLUMNS - 1)) / 2, top = 34;

        for (int i = 0; i < perPage && mPage * perPage + i < shortcuts.size(); i++) {
            Shortcuts.Shortcut shortcut = shortcuts.get(mPage * perPage + i);
            addRenderableWidget(new ShortcutButton(left + i % COLUMNS * (w + GAP), top + i / COLUMNS * (H + GAP), w, shortcut));
        }

        int y = top + ROWS * (H + GAP) + 4;
        addRenderableWidget(new BedrockButton(left, y, w, H, mEditing ? "Terminé" : "Modifier", BedrockButton.Style.DARK, () -> {
            mEditing = !mEditing;
            rebuildWidgets();
        }).toggle(() -> mEditing));
        addRenderableWidget(new BedrockButton(left + w + GAP, y, w, H, "+ Ajouter", BedrockButton.Style.DARK,
                () -> minecraft.gui.setScreen(Shortcuts.add(this))));
        if (pages > 1) addRenderableWidget(new BedrockButton(left + 2 * (w + GAP), y, w, H, "Page " + (mPage + 1) + "/" + pages,
                BedrockButton.Style.DARK, () -> {
            mPage = (mPage + 1) % pages;
            rebuildWidgets();
        }));
        addRenderableWidget(new BedrockButton(width - 30, 4, 26, 26, "✕", BedrockButton.Style.RED, this::onClose));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        Component text = mEditing ? Component.literal("Touche un raccourci pour le modifier ou le retirer") : title;
        g.text(font, text, (width - font.width(text)) / 2, 14, 0xFFFFFFFF);
    }

    @Override
    public void onClose() { minecraft.gui.setScreen(mParent); }

    @Override
    public boolean isPauseScreen() { return false; }

    private void onShortcut(Shortcuts.Shortcut shortcut) {
        if (!mEditing) {
            Shortcuts.run(shortcut);
            return;
        }
        Screen editor = Shortcuts.edit(this, shortcut);
        if (editor == null) rebuildWidgets();
        else minecraft.gui.setScreen(editor);
    }

    private final class ShortcutButton extends BedrockButton {
        private final Shortcuts.Shortcut mShortcut;

        ShortcutButton(int x, int y, int w, Shortcuts.Shortcut shortcut) {
            super(x, y, w, H, shortcut.label(), mEditing ? Style.DARK : Style.GRAY, () -> onShortcut(shortcut));
            mShortcut = shortcut;
            if (Shortcuts.QCOMMAND) setIconSpace(20);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
            super.extractContents(g, mouseX, mouseY, delta);
            Shortcuts.drawIcon(g, mShortcut, getX() + 5, getY() + (H - 18) / 2);
        }
    }
}
