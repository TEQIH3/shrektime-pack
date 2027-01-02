package fr.shrektime.mobile.screen;

import fr.shrektime.mobile.MobileConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MobileOptionsScreen extends Screen {
    private final Screen mParent;

    public MobileOptionsScreen(Screen parent) {
        super(Component.literal("Réglages mobile"));
        mParent = parent;
    }

    @Override
    protected void init() {
        MobileConfig c = MobileConfig.get();
        int w = Math.min(320, width - 40), x = (width - w) / 2, y = 44;
        addRenderableWidget(new BedrockButton(x, y, w, 28, "Interface réduite avec une manette : " + yes(c.reduceHudWithGamepad),
                BedrockButton.Style.GRAY, () -> { c.reduceHudWithGamepad = !c.reduceHudWithGamepad; changed(); }));
        addRenderableWidget(new BedrockButton(x, y += 32, w, 28, "Menus façon Bedrock : " + yes(c.bedrockMenus),
                BedrockButton.Style.GRAY, () -> { c.bedrockMenus = !c.bedrockMenus; changed(); }));
        BedrockButton touch = addRenderableWidget(new BedrockButton(x, y += 32, w, 28, "Modifier les commandes tactiles",
                BedrockButton.Style.GRAY, () -> Menus.openTouchControls(this)));
        touch.active = Menus.hasTouchController();
        addRenderableWidget(new BedrockButton(x, y + 44, w, 28, "Terminé", BedrockButton.Style.GREEN, this::onClose));
    }

    private static String yes(boolean on) { return on ? "oui" : "non"; }

    private void changed() {
        MobileConfig.get().save();
        rebuildWidgets();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        g.text(font, title, (width - font.width(title)) / 2, 20, 0xFFFFFFFF);
    }

    @Override
    public void onClose() { minecraft.gui.setScreen(mParent); }
}
