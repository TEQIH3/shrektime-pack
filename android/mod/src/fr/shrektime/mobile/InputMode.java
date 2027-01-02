package fr.shrektime.mobile;

/** Ce que le joueur utilise en ce moment. */
public enum InputMode {
    TOUCH, GAMEPAD, DESKTOP;

    private static InputMode current = DESKTOP;

    public static InputMode current() { return current; }
    static void set(InputMode mode) { current = mode; }

    /** Interface réduite à la barre d'objets, la vie et la faim. */
    public static boolean reducedHud() { return current == GAMEPAD && MobileConfig.get().reduceHudWithGamepad; }
}
