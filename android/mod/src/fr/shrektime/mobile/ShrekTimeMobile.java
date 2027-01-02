package fr.shrektime.mobile;

import fr.shrektime.mobile.screen.ChatExtras;
import fr.shrektime.mobile.screen.ContainerExtras;
import fr.shrektime.mobile.screen.ShortcutsScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public final class ShrekTimeMobile implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("ShrekTime Mobile");
    private static final boolean TOUCH_CONTROLLER = FabricLoader.getInstance().isModLoaded("touchcontroller");

    private boolean mApplied;

    @Override
    public void onInitializeClient() {
        InputMode.set(LauncherBridge.mode());
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);

        // tout sauf la barre d'objets, la vie, la faim, le viseur, le tchat et les titres
        for (Identifier id : List.of(VanillaHudElements.SCOREBOARD, VanillaHudElements.MOB_EFFECTS)) {
            HudElementRegistry.replaceElement(id, original -> (graphics, delta) -> {
                if (!InputMode.reducedHud()) original.extractRenderState(graphics, delta);
            });
        }

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (InputMode.current() == InputMode.DESKTOP) return;
            if (screen instanceof ChatScreen chat) ChatExtras.add(chat);
            else if (screen instanceof AbstractContainerScreen<?> container) ContainerExtras.add(container);
            ScreenMouseEvents.afterMouseClick(screen).register(Keyboard::afterClick);
        });
    }

    private void tick(Minecraft client) {
        InputMode mode = LauncherBridge.mode();
        if (!mApplied || mode != InputMode.current()) {
            mApplied = true;
            InputMode.set(mode);
            if (mode != InputMode.DESKTOP) Shortcuts.mergeDefaults();
            if (TOUCH_CONTROLLER) applyToTouchController(mode);
        }

        boolean chat = LauncherBridge.chatRequested(), shortcuts = LauncherBridge.shortcutsRequested(), pause = LauncherBridge.pauseRequested();
        if (client.player != null && client.gui.screen() == null) {
            if (chat) openChat("");
            else if (shortcuts) client.gui.setScreen(new ShortcutsScreen(null));
            else if (pause) client.gui.setScreen(new PauseScreen(true));
        }
        Keyboard.tick(client);
    }

    private static void applyToTouchController(InputMode mode) {
        try {
            if (!MobileConfig.get().touchControlsConfigured) {
                TouchControls.applyBedrockPreset();
                MobileConfig.get().touchControlsConfigured = true;
                MobileConfig.get().save();
            }
            TouchControls.setEnabled(mode == InputMode.TOUCH);
        } catch (RuntimeException | LinkageError e) {
            LOGGER.error("TouchController n'a pas pu être réglé", e);
        }
    }

    public static void openChat(String text) {
        Minecraft.getInstance().gui.setScreen(new ChatScreen(text, false));
    }

}
