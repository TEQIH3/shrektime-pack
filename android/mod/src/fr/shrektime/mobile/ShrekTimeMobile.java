package fr.shrektime.mobile;

import fr.shrektime.mobile.screen.ChatExtras;
import fr.shrektime.mobile.screen.ContainerExtras;
import fr.shrektime.mobile.screen.ShortcutsScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ShrekTimeMobile implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("ShrekTime Mobile");
    private static final boolean TOUCH_CONTROLLER = FabricLoader.getInstance().isModLoaded("touchcontroller");

    private static final float BOARD_SCALE = .8f, BOARD_SHIFT = 70;

    /** F13 n'existe pas sur les claviers courants : c'est la croix gauche de la manette dans le launcher. */
    private final KeyMapping mShortcutsKey = new KeyMapping("key.shrektime-mobile.shortcuts", GLFW.GLFW_KEY_F13, KeyMapping.Category.MULTIPLAYER);
    private boolean mApplied;

    @Override
    public void onInitializeClient() {
        InputMode.set(LauncherBridge.mode());
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);

        // tout sauf la barre d'objets, la vie, la faim, le viseur, le tchat et les titres
        HudElementRegistry.replaceElement(VanillaHudElements.MOB_EFFECTS, original -> (graphics, delta) -> {
            if (!InputMode.reducedHud()) original.extractRenderState(graphics, delta);
        });
        HudElementRegistry.replaceElement(VanillaHudElements.SCOREBOARD, original -> (graphics, delta) -> {
            if (InputMode.reducedHud()) return;
            if (InputMode.current() != InputMode.TOUCH) {
                original.extractRenderState(graphics, delta);
                return;
            }
            // aux doigts : un peu plus petit, et à gauche des boutons sauter et s'accroupir
            graphics.pose().pushMatrix();
            graphics.pose().translate(graphics.guiWidth() * (1 - BOARD_SCALE) - BOARD_SHIFT * TouchControls.scale(), graphics.guiHeight() * (1 - BOARD_SCALE) / 2);
            graphics.pose().scale(BOARD_SCALE, BOARD_SCALE);
            original.extractRenderState(graphics, delta);
            graphics.pose().popMatrix();
        });
        KeyMappingHelper.registerKeyMapping(mShortcutsKey);

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (InputMode.current() == InputMode.DESKTOP) return;
            if (screen instanceof ChatScreen chat) ChatExtras.add(chat);
            else if (screen instanceof AbstractContainerScreen<?> container) ContainerExtras.add(container);
            ScreenKeyboardEvents.allowKeyPress(screen).register(GamepadNavigation::allowKey);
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

        boolean chat = LauncherBridge.chatRequested(), shortcuts = LauncherBridge.shortcutsRequested() | mShortcutsKey.consumeClick(), pause = LauncherBridge.pauseRequested();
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
