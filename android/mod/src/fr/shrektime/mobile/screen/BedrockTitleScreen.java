package fr.shrektime.mobile.screen;

import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

/** Menu principal à gros boutons, avec l'accès direct au serveur. */
public class BedrockTitleScreen extends TitleScreen {
    private static final String SERVER = "play.shrektime.fr";
    private static final int H = 28, GAP = 4;

    @Override
    protected void init() {
        int w = Math.min(260, width - 40), half = (w - GAP) / 2, x = (width - w) / 2;
        int y = Math.max(92, height / 2 - 30);
        button(x, y, w, "Jouer sur ShrekTime", BedrockButton.Style.GREEN, () -> ConnectScreen.startConnecting(this, minecraft,
                ServerAddress.parseString(SERVER), new ServerData("ShrekTime", SERVER, ServerData.Type.OTHER), false, null));
        y += H + GAP;
        button(x, y, half, "Solo", BedrockButton.Style.GRAY, () -> open(new SelectWorldScreen(this)));
        button(x + half + GAP, y, half, "Serveurs", BedrockButton.Style.GRAY, () -> open(new JoinMultiplayerScreen(this)));
        y += H + GAP;
        button(x, y, half, "Réglages", BedrockButton.Style.GRAY, () -> open(new OptionsScreen(this, minecraft.options, false)));
        button(x + half + GAP, y, half, "Mods", BedrockButton.Style.GRAY, () -> Menus.openMods(this)).active = Menus.hasModMenu();
        y += H + GAP;
        button(x, y, half, "Réglages mobile", BedrockButton.Style.GRAY, () -> open(new MobileOptionsScreen(this)));
        button(x + half + GAP, y, half, "Quitter", BedrockButton.Style.RED, minecraft::stop);
    }

    private BedrockButton button(int x, int y, int w, String label, BedrockButton.Style style, Runnable action) {
        return addRenderableWidget(new BedrockButton(x, y, w, H, label, style, action));
    }

    private void open(Screen screen) { minecraft.gui.setScreen(screen); }
}
