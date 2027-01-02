package fr.shrektime.mobile.screen;

import fr.shrektime.mobile.ShrekTimeMobile;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Menu pause façon Bedrock : gros boutons à gauche, joueurs connectés à droite. */
public class BedrockPauseScreen extends Screen {
    private static final int H = 27, GAP = 4;
    private int mTop, mPanelX, mPanelW;

    public BedrockPauseScreen() { super(Component.translatable("menu.game")); }

    @Override
    protected void init() {
        int w = Math.min(230, width * 45 / 100), half = (w - GAP) / 2, x = Math.max(12, width / 2 - w - 8);
        mPanelX = x + w + 16;
        mPanelW = Math.min(w, width - mPanelX - 12);
        int rows = 7;
        mTop = Math.max(20, (height - rows * (H + GAP)) / 2);
        int y = mTop;

        button(x, y, w, "Retour au jeu", BedrockButton.Style.GREEN, this::onClose);
        y += H + GAP;
        button(x, y, half, "Tchat", BedrockButton.Style.GRAY, () -> ShrekTimeMobile.openChat(""));
        button(x + half + GAP, y, half, "Raccourcis", BedrockButton.Style.GRAY, () -> open(new ShortcutsScreen(this)));
        y += H + GAP;
        button(x, y, w, "Réglages", BedrockButton.Style.GRAY, () -> open(new OptionsScreen(this, minecraft.options, true)));
        y += H + GAP;
        button(x, y, half, "Commandes tactiles", BedrockButton.Style.GRAY, () -> Menus.openTouchControls(this)).active = Menus.hasTouchController();
        button(x + half + GAP, y, half, "Réglages mobile", BedrockButton.Style.GRAY, () -> open(new MobileOptionsScreen(this)));
        y += H + GAP;
        button(x, y, half, "Mods", BedrockButton.Style.GRAY, () -> Menus.openMods(this)).active = Menus.hasModMenu();
        button(x + half + GAP, y, half, "Menu d'origine", BedrockButton.Style.GRAY, Menus::openOriginalPause);
        y += H + GAP;
        button(x, y, half, "Progrès", BedrockButton.Style.GRAY, () -> open(new AdvancementsScreen(minecraft.player.connection.getAdvancements(), this)));
        button(x + half + GAP, y, half, "Statistiques", BedrockButton.Style.GRAY, () -> open(new StatsScreen(this, minecraft.player.getStats())));
        y += H + GAP;
        button(x, y, w, minecraft.isLocalServer() ? "Sauvegarder et quitter" : "Se déconnecter", BedrockButton.Style.RED,
                () -> minecraft.disconnectFromWorld(Component.translatable("multiplayer.status.quitting")));
    }

    private BedrockButton button(int x, int y, int w, String label, BedrockButton.Style style, Runnable action) {
        return addRenderableWidget(new BedrockButton(x, y, w, H, label, style, action));
    }

    private void open(Screen screen) { minecraft.gui.setScreen(screen); }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        if (minecraft.player == null || mPanelW < 60) return;
        List<PlayerInfo> players = new ArrayList<>(minecraft.player.connection.getOnlinePlayers());
        players.sort(Comparator.comparing(p -> p.getProfile().name(), String.CASE_INSENSITIVE_ORDER));
        int bottom = mTop + 7 * (H + GAP) - GAP;
        g.fill(mPanelX, mTop, mPanelX + mPanelW, bottom, 0xB0313233);
        g.text(font, Component.literal("Joueurs connectés : " + players.size()), mPanelX + 8, mTop + 8, 0xFFFFFFFF);
        int y = mTop + 24, room = (bottom - y - 4) / 16;
        int shown = players.size() <= room ? players.size() : room - 1;
        for (int i = 0; i < shown; i++, y += 16) {
            PlayerInfo p = players.get(i);
            PlayerFaceExtractor.extractRenderState(g, p.getSkin(), mPanelX + 8, y, 12);
            g.text(font, font.plainSubstrByWidth(p.getProfile().name(), mPanelW - 34), mPanelX + 26, y + 2, 0xFFFFFFFF);
        }
        if (shown < players.size()) g.text(font, "et " + (players.size() - shown) + " autres", mPanelX + 8, y + 2, 0xFFB0B0B0);
    }
}
