package fr.shrektime.mobile.screen;

import com.terraformersmc.modmenu.api.ModMenuApi;
import fr.shrektime.mobile.InputMode;
import fr.shrektime.mobile.MobileConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import top.fifthlight.touchcontroller.common.ui.config.screen.ConfigScreenKt;

/** Remplace le menu principal et le menu pause par leur version à gros boutons. */
public final class Menus {
    private static final boolean MOD_MENU = FabricLoader.getInstance().isModLoaded("modmenu");
    private static final boolean TOUCH = FabricLoader.getInstance().isModLoaded("touchcontroller");
    private static final boolean FANCY_MENU = FabricLoader.getInstance().isModLoaded("fancymenu");
    private static boolean sOriginal;

    private Menus() {}

    public static Screen replace(Screen screen) {
        boolean original = sOriginal;
        sOriginal = false;
        if (original || screen == null || InputMode.current() == InputMode.DESKTOP || !MobileConfig.get().bedrockMenus) return screen;
        if (screen.getClass() == PauseScreen.class && ((PauseScreen) screen).showsPauseMenu()) return new BedrockPauseScreen();
        // FancyMenu a déjà son propre menu principal dans la version complète du pack
        if (screen.getClass() == TitleScreen.class && !FANCY_MENU) return new BedrockTitleScreen();
        return screen;
    }

    /** Menu pause du jeu, avec les boutons ajoutés par les autres mods. */
    static void openOriginalPause() {
        sOriginal = true;
        Minecraft.getInstance().gui.setScreen(new PauseScreen(true));
    }

    static boolean hasModMenu() { return MOD_MENU; }
    static boolean hasTouchController() { return TOUCH; }
    static void openMods(Screen parent) { Minecraft.getInstance().gui.setScreen(ModMenu.create(parent)); }
    static void openTouchControls(Screen parent) { Minecraft.getInstance().gui.setScreen(new TouchOptionsScreen(parent)); }
    static void openTouchController(Screen parent) { Minecraft.getInstance().gui.setScreen(TouchMenu.create(parent)); }

    // classes à part : chargées seulement si le mod est là
    private static final class ModMenu {
        static Screen create(Screen parent) { return ModMenuApi.createModsScreen(parent); }
    }

    private static final class TouchMenu {
        static Screen create(Screen parent) { return (Screen) ConfigScreenKt.getConfigScreen(parent); }
    }
}
