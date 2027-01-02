package fr.shrektime.mobile;

import java.io.IOException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.nio.file.Files;
import java.nio.file.Path;

/** Lien avec le launcher Android (CallbackBridge.notifyLauncher). Hors du launcher, rien n'est envoyé. */
public final class LauncherBridge {
    private static final int TYPE = 100;
    private static final int QUERY_MODE_GAMEPAD = 0, QUERY_MODE_DESKTOP = 1;
    private static final int QUERY_CHAT = 2, QUERY_SHORTCUTS = 3, QUERY_PAUSE = 4;
    private static final int SHOW_KEYBOARD = 5, HIDE_KEYBOARD = 6, MOVE_CURSOR = 7;

    private static final MethodHandle NOTIFY = find();

    /** Essais sur PC : fichier qui contient TOUCH, GAMEPAD ou DESKTOP, relu en continu. */
    private static final String TEST_FILE = System.getProperty("shrektime.mode.file");

    private LauncherBridge() {}

    private static InputMode testMode() {
        try {
            return InputMode.valueOf(Files.readString(Path.of(TEST_FILE)).strip());
        } catch (IOException | IllegalArgumentException e) {
            return InputMode.DESKTOP;
        }
    }

    private static MethodHandle find() {
        try {
            Class<?> bridge = Class.forName("org.lwjgl.glfw.CallbackBridge");
            return MethodHandles.publicLookup().findStatic(bridge, "nativeNotifyLauncher",
                    MethodType.methodType(boolean.class, int.class, int[].class)).asFixedArity();
        } catch (ReflectiveOperationException | LinkageError e) {
            ShrekTimeMobile.LOGGER.info("Launcher Android absent, commandes tactiles non pilotées");
            return null;
        }
    }

    private static boolean send(int... action) {
        if (NOTIFY == null) return false;
        try {
            return (boolean) NOTIFY.invokeExact(TYPE, action);
        } catch (Throwable t) {
            ShrekTimeMobile.LOGGER.warn("Message au launcher refusé", t);
            return false;
        }
    }

    public static InputMode mode() {
        if (TEST_FILE != null) return testMode();
        if (NOTIFY == null) return InputMode.DESKTOP;
        if (send(QUERY_MODE_GAMEPAD)) return InputMode.GAMEPAD;
        return send(QUERY_MODE_DESKTOP) ? InputMode.DESKTOP : InputMode.TOUCH;
    }

    public static boolean chatRequested() { return send(QUERY_CHAT); }
    public static boolean shortcutsRequested() { return send(QUERY_SHORTCUTS); }
    public static boolean pauseRequested() { return send(QUERY_PAUSE); }

    /** @param bottom bas du champ de texte, de 0 (haut de l'écran) à 1, à garder visible au-dessus du clavier */
    public static void showKeyboard(float bottom) { send(SHOW_KEYBOARD, Math.round(Math.clamp(bottom, 0f, 1f) * 10000)); }
    /** Place le curseur de la manette ; x et y de 0 à 1. */
    public static void moveCursor(float x, float y) {
        if (TEST_FILE != null) ShrekTimeMobile.LOGGER.info("Curseur {} {}", x, y);
        send(MOVE_CURSOR, Math.round(x * 10000), Math.round(y * 10000));
    }

    public static void hideKeyboard() { send(HIDE_KEYBOARD); }
}
