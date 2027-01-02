package fr.shrektime.mobile.screen;

import Nihil.Mods.qcommand.client.CommandEntry;
import Nihil.Mods.qcommand.client.QCommandEditScreen;
import Nihil.Mods.qcommand.client.QCommandIcon;
import fr.shrektime.mobile.Shortcuts;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Ajoute ou modifie un raccourci de QCommand, avec de gros boutons et en français. */
public class EditShortcutScreen extends Screen {
    private static final String[] ICONS = {
            "emerald", "red_bed", "diamond_sword", "compass", "slime_ball", "golden_shovel", "ender_eye", "ender_pearl",
            "gold_ingot", "chest", "ender_chest", "tripwire_hook", "iron_pickaxe", "netherite_sword", "iron_sword", "leather_helmet",
            "music_disc_cat", "furnace", "crafting_table", "anvil", "paper", "book", "name_tag", "clock",
            "apple", "golden_apple", "cake", "bow", "shield", "elytra", "totem_of_undying", "nether_star"};
    private static final int COLUMNS = 16, CELL = 26;

    private final Screen mParent;
    private final CommandEntry mEntry;
    private final boolean mNew;
    private String mText, mIcon;
    private EditBox mInput;

    public EditShortcutScreen(Screen parent, CommandEntry entry) {
        super(Component.literal(entry.allCommands().isEmpty() ? "Nouveau raccourci" : "Modifier le raccourci"));
        mParent = parent;
        mEntry = entry;
        mNew = entry.allCommands().isEmpty();
        mText = mNew ? "/" : entry.allCommands().getFirst();
        mIcon = entry.iconItem == null || entry.iconItem.isEmpty() ? "item:minecraft:paper" : entry.iconItem;
    }

    @Override
    protected void init() {
        int columns = Math.min(COLUMNS, (width - 20) / CELL), w = columns * CELL, x = (width - w) / 2;
        mInput = addRenderableWidget(new EditBox(font, x, 28, w, 22, title));
        mInput.setMaxLength(200);
        mInput.setValue(mText);
        mInput.setResponder(text -> mText = text);

        int y = 58;
        for (int i = 0; i < ICONS.length; i++) {
            addRenderableWidget(new IconButton(x + i % columns * CELL, y + i / columns * CELL, "item:minecraft:" + ICONS[i]));
        }
        y += (ICONS.length + columns - 1) / columns * CELL + 6;

        int half = w / 2 - 2;
        addRenderableWidget(new BedrockButton(x, y, half, 26, "Annuler", BedrockButton.Style.GRAY, this::onClose));
        addRenderableWidget(new BedrockButton(x + half + 4, y, half, 26, "Enregistrer", BedrockButton.Style.GREEN, this::confirm));
        if (!mNew) {
            y += 30;
            int third = (w - 8) / 3;
            addRenderableWidget(new BedrockButton(x, y, third, 26, "Retirer", BedrockButton.Style.RED, () -> {
                Shortcuts.remove(mEntry);
                onClose();
            }));
            addRenderableWidget(new BedrockButton(x + third + 4, y, third, 26, "Mettre en premier", BedrockButton.Style.DARK, () -> {
                save();
                Shortcuts.moveFirst(mEntry);
                onClose();
            }));
            addRenderableWidget(new BedrockButton(x + 2 * (third + 4), y, third, 26, "Plus d'options…", BedrockButton.Style.DARK,
                    () -> minecraft.gui.setScreen(new QCommandEditScreen(mParent, mEntry))));
        }
        setInitialFocus(mInput);
    }

    private void save() {
        String command = mText.strip();
        if (!command.startsWith("/")) command = "/" + command;
        if (command.length() < 2) return;
        // les commandes suivantes, s'il y en a, sont gardées
        List<String> commands = new java.util.ArrayList<>(mEntry.allCommands());
        if (commands.isEmpty()) commands.add(command);
        else commands.set(0, command);
        mEntry.setCommands(commands);
        mEntry.iconItem = mIcon;
        Shortcuts.save(mEntry);
    }

    private void confirm() {
        save();
        onClose();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isConfirmation() && getFocused() == mInput) {
            confirm();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        g.text(font, title, (width - font.width(title)) / 2, 12, 0xFFFFFFFF);
    }

    @Override
    public void onClose() { minecraft.gui.setScreen(mParent); }

    @Override
    public boolean isPauseScreen() { return false; }

    private final class IconButton extends BedrockButton {
        private final QCommandIcon mImage;

        IconButton(int x, int y, String key) {
            super(x, y, CELL - 2, CELL - 2, "", Style.DARK, () -> mIcon = key);
            toggle(() -> key.equals(mIcon));
            mImage = QCommandIcon.fromKey(key);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
            super.extractContents(g, mouseX, mouseY, delta);
            if (mImage != null) mImage.render(g, getX() + 4, getY() + 3);
        }
    }
}
