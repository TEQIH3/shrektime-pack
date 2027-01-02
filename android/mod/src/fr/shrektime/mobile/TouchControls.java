package fr.shrektime.mobile;

import kotlinx.collections.immutable.ExtensionsKt;
import top.fifthlight.touchcontroller.common.config.GlobalConfig;
import top.fifthlight.touchcontroller.common.config.PresetConfig;
import top.fifthlight.touchcontroller.common.config.data.ControlConfig;
import top.fifthlight.touchcontroller.common.config.data.StatusConfig;
import top.fifthlight.touchcontroller.common.config.holder.GlobalConfigHolder;
import top.fifthlight.touchcontroller.common.config.preset.builtin.key.BuiltinPresetKey;
import top.fifthlight.touchcontroller.assets.texture.set.BuiltInTextureSets;

/** Réglages de TouchController. Ne charger cette classe que si le mod est présent. */
public final class TouchControls {
    private TouchControls() {}

    /** Réglage choisi par le joueur pour les doigts, remis quand il lâche la manette. */
    private static StatusConfig.Status touchStatus = StatusConfig.Status.ENABLED;

    /** Avec une manette ou une souris, TouchController doit laisser passer la caméra et les clics. */
    static void setEnabled(boolean enabled) {
        StatusConfig.Status now = GlobalConfigHolder.INSTANCE.getConfig().getValue().getStatus().getStatus();
        boolean isEnabled = now != StatusConfig.Status.DISABLED;
        if (isEnabled == enabled) return;
        if (isEnabled) touchStatus = now;
        StatusConfig status = new StatusConfig(enabled ? touchStatus : StatusConfig.Status.DISABLED);
        GlobalConfigHolder.INSTANCE.updateConfig(c -> new GlobalConfig(status, c.getRegular(), c.getControl(),
                c.getPlatform(), c.getTouchRing(), c.getDebug(), c.getItem(), c.getPreset(), c.getChat()));
    }

    /** Joystick avec course, toucher pour agir : les commandes actuelles de Bedrock. */
    public static void applyBedrockPreset() {
        write(new Settings(1f, .7f, sensitivity(), true, true, false));
    }

    static float scale() {
        return config().getPreset() instanceof PresetConfig.BuiltIn builtIn ? builtIn.getKey().getScale() : 1f;
    }

    public static void resetSensitivity() { setSensitivity(1f); }

    /** @param sensitivity 1 = vitesse de TouchController par défaut */
    public record Settings(float scale, float opacity, float sensitivity, boolean touchGesture, boolean joystick, boolean sprintButton) {
        public Settings withScale(float v) { return new Settings(v, opacity, sensitivity, touchGesture, joystick, sprintButton); }
        public Settings withOpacity(float v) { return new Settings(scale, v, sensitivity, touchGesture, joystick, sprintButton); }
        public Settings withSensitivity(float v) { return new Settings(scale, opacity, v, touchGesture, joystick, sprintButton); }
        public Settings withTouchGesture(boolean v) { return new Settings(scale, opacity, sensitivity, v, joystick, sprintButton); }
        public Settings withJoystick(boolean v) { return new Settings(scale, opacity, sensitivity, touchGesture, v, sprintButton); }
        public Settings withSprintButton(boolean v) { return new Settings(scale, opacity, sensitivity, touchGesture, joystick, v); }
    }

    private static final float DEFAULT_SENSITIVITY = new ControlConfig().getViewMovementSensitivity();

    private static GlobalConfig config() { return GlobalConfigHolder.INSTANCE.getConfig().getValue(); }
    private static float sensitivity() { return config().getControl().getViewMovementSensitivity() / DEFAULT_SENSITIVITY; }

    /** @return null si le joueur a fait sa propre disposition dans TouchController */
    public static Settings read() {
        if (!(config().getPreset() instanceof PresetConfig.BuiltIn builtIn)) return null;
        BuiltinPresetKey k = builtIn.getKey();
        return new Settings(k.getScale(), k.getOpacity(), sensitivity(),
                k.getControlStyle() instanceof BuiltinPresetKey.ControlStyle.TouchGesture,
                k.getMoveMethod() instanceof BuiltinPresetKey.MoveMethod.Joystick,
                k.getSprintButtonLocation() != BuiltinPresetKey.SprintButtonLocation.NONE);
    }

    public static void write(Settings s) {
        BuiltinPresetKey key = new BuiltinPresetKey(
                BuiltInTextureSets.INSTANCE.getNew(),
                s.touchGesture() ? BuiltinPresetKey.ControlStyle.TouchGesture.INSTANCE : new BuiltinPresetKey.ControlStyle.SplitControls(true),
                s.joystick() ? new BuiltinPresetKey.MoveMethod.Joystick(true) : new BuiltinPresetKey.MoveMethod.Dpad(false),
                s.sprintButton() ? BuiltinPresetKey.SprintButtonLocation.RIGHT_TOP : BuiltinPresetKey.SprintButtonLocation.NONE,
                s.opacity(), s.scale(),
                // tchat, raccourcis et pause sont dessinés par le launcher
                new BuiltinPresetKey.TopBarConfig(ExtensionsKt.persistentListOf()));
        GlobalConfigHolder.INSTANCE.updateConfig(c -> new GlobalConfig(c.getStatus(), c.getRegular(), c.getControl(),
                c.getPlatform(), c.getTouchRing(), c.getDebug(), c.getItem(), new PresetConfig.BuiltIn(key), c.getChat()));
        setSensitivity(s.sensitivity());
    }

    private static void setSensitivity(float value) {
        GlobalConfigHolder.INSTANCE.updateConfig(c -> new GlobalConfig(c.getStatus(), c.getRegular(),
                new ControlConfig(value * DEFAULT_SENSITIVITY, c.getControl().getViewHoldDetectThreshold(),
                        c.getControl().getViewHoldDetectTicks(), c.getControl().getCreativeBreakDetectTicks()),
                c.getPlatform(), c.getTouchRing(), c.getDebug(), c.getItem(), c.getPreset(), c.getChat()));
    }
}
