package fr.shrektime.mobile.screen;

import fr.shrektime.mobile.MobileConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public class AddShortcutScreen extends Screen {
    private final Screen mParent;
    private EditBox mInput;

    public AddShortcutScreen(Screen parent) {
        super(Component.literal("Nouveau raccourci"));
        mParent = parent;
    }

    @Override
    protected void init() {
        String text = mInput == null ? "/" : mInput.getValue();
        int w = Math.min(300, width - 40), x = (width - w) / 2;
        mInput = addRenderableWidget(new EditBox(font, x, 40, w, 22, title));
        mInput.setMaxLength(200);
        mInput.setValue(text);
        addRenderableWidget(new BedrockButton(x, 70, w / 2 - 2, 26, "Annuler", BedrockButton.Style.GRAY, this::onClose));
        addRenderableWidget(new BedrockButton(x + w / 2 + 2, 70, w / 2 - 2, 26, "Ajouter", BedrockButton.Style.GREEN, this::confirm));
        setInitialFocus(mInput);
    }

    private void confirm() {
        MobileConfig.addShortcut(mInput.getValue().strip());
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
        g.text(font, title, (width - font.width(title)) / 2, 20, 0xFFFFFFFF);
    }

    @Override
    public void onClose() { minecraft.gui.setScreen(mParent); }

    @Override
    public boolean isPauseScreen() { return false; }
}
