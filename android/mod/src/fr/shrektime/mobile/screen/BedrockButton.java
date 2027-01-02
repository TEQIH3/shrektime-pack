package fr.shrektime.mobile.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;

/** Gros bouton en relief, dans le style des menus de Bedrock. */
public class BedrockButton extends AbstractButton {
    public enum Style {
        GRAY(0xFFD0D1D4, 0xFFFFFFFF, 0xFF58585A, 0xFF1E1E1F),
        GREEN(0xFF3C8527, 0xFF639D52, 0xFF1D4D13, 0xFFFFFFFF),
        RED(0xFFC33636, 0xFFD96A6A, 0xFF6E1616, 0xFFFFFFFF),
        /** Translucide, pour les boutons posés sur le jeu ou un inventaire. */
        DARK(0xC0313233, 0xC05A5B5C, 0xC0101011, 0xFFFFFFFF);

        final int face, light, shade, text;
        Style(int face, int light, int shade, int text) { this.face = face; this.light = light; this.shade = shade; this.text = text; }
    }

    private final Runnable mAction;
    private final Style mStyle;
    private BooleanSupplier mOn = () -> false;

    public BedrockButton(int x, int y, int width, int height, Component label, Style style, Runnable action) {
        super(x, y, width, height, label);
        mAction = action;
        mStyle = style;
    }

    public BedrockButton(int x, int y, int width, int height, String label, Style style, Runnable action) {
        this(x, y, width, height, Component.literal(label), style, action);
    }

    /** Largeur gardée à gauche pour une icône. */
    private int mIconSpace;
    protected void setIconSpace(int space) { mIconSpace = space; }

    /** Bouton à deux états : vert quand il est actif. */
    public BedrockButton toggle(BooleanSupplier on) { mOn = on; return this; }

    @Override
    public void onPress(InputWithModifiers input) { mAction.run(); }

    @Override
    protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Style s = mOn.getAsBoolean() ? Style.GREEN : mStyle;
        int x = getX(), y = getY(), r = getRight(), b = getBottom();
        g.fill(x, y, r, b, isFocused() ? 0xFFFFFFFF : 0xFF1E1E1F);
        g.fill(x + 1, y + 1, r - 1, b - 1, s.face);
        g.fill(x + 1, y + 1, r - 1, y + 2, s.light);
        g.fill(x + 1, b - 3, r - 1, b - 1, s.shade);
        if (!active) g.fill(x + 1, y + 1, r - 1, b - 1, 0x80000000);
        Font font = Minecraft.getInstance().font;
        Component label = getMessage();
        int max = getWidth() - 6 - mIconSpace;
        if (font.width(label) > max) label = Component.literal(font.plainSubstrByWidth(label.getString(), max - font.width("…")) + "…");
        g.text(font, label, x + mIconSpace + (getWidth() - mIconSpace - font.width(label)) / 2, y + (getHeight() - 9) / 2, s.text, false);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) { defaultButtonNarrationText(output); }
}
