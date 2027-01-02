package fr.shrektime.mobile;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** config/shrektime-mobile.json */
public final class MobileConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("shrektime-mobile.json");
    private static MobileConfig instance;

    public boolean bedrockMenus = true;
    public boolean reduceHudWithGamepad = true;
    public boolean touchControlsConfigured = false;
    /** Nos commandes ont déjà été ajoutées à celles de QCommand. */
    public boolean shortcutsMerged = false;
    /** Commandes sans le « / ». */
    public List<String> shortcuts = new ArrayList<>(List.of(
            "shop", "home", "pvp", "spawn",
            "st", "claim", "tpa", "ec",
            "pay", "sell", "vote", "jobs",
            "fight", "1v1", "cosmetiques", "musique"));

    public static MobileConfig get() {
        if (instance == null) instance = load();
        return instance;
    }

    private static MobileConfig load() {
        if (Files.isRegularFile(FILE)) {
            try {
                MobileConfig c = GSON.fromJson(Files.readString(FILE), MobileConfig.class);
                if (c != null) {
                    if (c.shortcuts == null) c.shortcuts = new ArrayList<>();
                    c.shortcuts.removeIf(s -> s == null || s.isBlank());
                    return c;
                }
            } catch (IOException | JsonParseException e) {
                ShrekTimeMobile.LOGGER.warn("Réglages illisibles, valeurs par défaut", e);
            }
        }
        return new MobileConfig();
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            ShrekTimeMobile.LOGGER.warn("Réglages non enregistrés", e);
        }
    }

    public static void addShortcut(String command) {
        String c = command.startsWith("/") ? command.substring(1) : command;
        if (c.isBlank() || get().shortcuts.contains(c)) return;
        get().shortcuts.add(c);
        get().save();
    }
}
