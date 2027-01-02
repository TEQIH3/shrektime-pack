package fr.shrektime.mobile.screen;

import fr.shrektime.mobile.TouchControls;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Réglages des commandes tactiles, en français. Ceux de TouchController restent accessibles pour aller plus loin. */
public class TouchOptionsScreen extends Screen {
    private static final int H = 26, GAP = 4;
    private final Screen mParent;
    private record Value(int y, String text) {}
    private final List<Value> mValues = new ArrayList<>();
    private int mLeft, mWidth, mY;

    public TouchOptionsScreen(Screen parent) {
        super(Component.literal("Commandes tactiles"));
        mParent = parent;
    }

    @Override
    protected void init() {
        mWidth = Math.min(400, width - 24);
        mLeft = (width - mWidth) / 2;
        mY = 28;
        mValues.clear();
        TouchControls.Settings s = TouchControls.read();
        if (s == null) {
            full("Disposition personnalisée : revenir à celle de Bedrock", BedrockButton.Style.GRAY, () -> {
                TouchControls.applyBedrockPreset();
                rebuildWidgets();
            });
        } else {
            stepper("Taille des boutons", s.scale(), .1f, .6f, 1.6f, v -> s.withScale(v));
            stepper("Visibilité des boutons", s.opacity(), .1f, .2f, 1f, v -> s.withOpacity(v));
            stepper("Vitesse de la caméra", s.sensitivity(), .1f, .3f, 3f, v -> s.withSensitivity(v));
            choice("Casser et poser : " + (s.touchGesture() ? "là où je touche" : "au viseur, avec des boutons"), s.withTouchGesture(!s.touchGesture()));
            choice("Se déplacer : " + (s.joystick() ? "joystick" : "croix"), s.withJoystick(!s.joystick()));
            choice("Bouton pour courir : " + (s.sprintButton() ? "oui" : "non, en poussant le joystick"), s.withSprintButton(!s.sprintButton()));
        }
        mY += 4;
        int third = (mWidth - 2 * GAP) / 3;
        addRenderableWidget(new BedrockButton(mLeft, mY, third, H, "Par défaut", BedrockButton.Style.DARK, () -> {
            TouchControls.applyBedrockPreset();
            TouchControls.resetSensitivity();
            rebuildWidgets();
        }));
        addRenderableWidget(new BedrockButton(mLeft + third + GAP, mY, third, H, "Déplacer les boutons…", BedrockButton.Style.DARK, () -> Menus.openTouchController(this)));
        addRenderableWidget(new BedrockButton(mLeft + 2 * (third + GAP), mY, third, H, "Terminé", BedrockButton.Style.GREEN, this::onClose));
    }

    private BedrockButton full(String label, BedrockButton.Style style, Runnable action) {
        BedrockButton b = addRenderableWidget(new BedrockButton(mLeft, mY, mWidth, H, label, style, action));
        mY += H + GAP;
        return b;
    }

    private void choice(String label, TouchControls.Settings after) { full(label, BedrockButton.Style.GRAY, () -> apply(after)); }

    private interface Change { TouchControls.Settings to(float value); }

    private void stepper(String label, float value, float step, float min, float max, Change change) {
        int w = 44;
        addRenderableWidget(new BedrockButton(mLeft, mY, w, H, "−", BedrockButton.Style.GRAY,
                () -> apply(change.to(Math.max(min, value - step))))).active = value > min + .01f;
        mValues.add(new Value(mY, label + " : " + Math.round(value * 100) + " %"));
        addRenderableWidget(new BedrockButton(mLeft + mWidth - w, mY, w, H, "+", BedrockButton.Style.GRAY,
                () -> apply(change.to(Math.min(max, value + step))))).active = value < max - .01f;
        mY += H + GAP;
    }

    private void apply(TouchControls.Settings s) {
        TouchControls.write(s);
        rebuildWidgets();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        g.text(font, title, (width - font.width(title)) / 2, 12, 0xFFFFFFFF);
        for (Value v : mValues) {
            g.fill(mLeft + 48, v.y(), mLeft + mWidth - 48, v.y() + H, 0xB0202122);
            g.text(font, v.text(), (width - font.width(v.text())) / 2, v.y() + (H - 9) / 2, 0xFFFFFFFF);
        }
    }

    @Override
    public void onClose() { minecraft.gui.setScreen(mParent); }
}
