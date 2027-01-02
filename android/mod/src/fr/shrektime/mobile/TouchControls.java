package fr.shrektime.mobile;

import kotlinx.collections.immutable.ExtensionsKt;
import top.fifthlight.touchcontroller.common.config.GlobalConfig;
import top.fifthlight.touchcontroller.common.config.PresetConfig;
import top.fifthlight.touchcontroller.common.config.data.StatusConfig;
import top.fifthlight.touchcontroller.common.config.holder.GlobalConfigHolder;
import top.fifthlight.touchcontroller.common.config.preset.builtin.key.BuiltinPresetKey;
import top.fifthlight.touchcontroller.assets.texture.set.BuiltInTextureSets;

/** Réglages de TouchController. Ne charger cette classe que si le mod est présent. */
final class TouchControls {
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
    static void applyBedrockPreset() {
        BuiltinPresetKey key = new BuiltinPresetKey(
                BuiltInTextureSets.INSTANCE.getNew(),
                BuiltinPresetKey.ControlStyle.TouchGesture.INSTANCE,
                new BuiltinPresetKey.MoveMethod.Joystick(true),
                BuiltinPresetKey.SprintButtonLocation.NONE,
                .7f, 1f,
                // tchat, raccourcis et pause sont dessinés par le launcher
                new BuiltinPresetKey.TopBarConfig(ExtensionsKt.persistentListOf()));
        GlobalConfigHolder.INSTANCE.updateConfig(c -> new GlobalConfig(c.getStatus(), c.getRegular(), c.getControl(),
                c.getPlatform(), c.getTouchRing(), c.getDebug(), c.getItem(), new PresetConfig.BuiltIn(key), c.getChat()));
    }
}
