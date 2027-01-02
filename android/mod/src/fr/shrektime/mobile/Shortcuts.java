package fr.shrektime.mobile;

import Nihil.Mods.qcommand.client.CommandEntry;
import Nihil.Mods.qcommand.client.QCommandActions;
import Nihil.Mods.qcommand.client.QCommandIcon;
import Nihil.Mods.qcommand.client.QCommandStorage;
import fr.shrektime.mobile.screen.AddShortcutScreen;
import fr.shrektime.mobile.screen.EditShortcutScreen;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Liste unique des raccourcis. Avec QCommand (fourni par le pack), c'est la sienne : ajouter, modifier ou retirer
 * une commande d'un côté la change de l'autre. Sans lui, la liste vient de nos réglages.
 */
public final class Shortcuts {
    public static final boolean QCOMMAND = FabricLoader.getInstance().isModLoaded("qcommand");

    private Shortcuts() {}

    public record Shortcut(String label, Object entry) {}

    public static List<Shortcut> all() {
        if (QCOMMAND) return Q.all();
        return MobileConfig.get().shortcuts.stream().map(c -> new Shortcut("/" + c, c)).toList();
    }

    public static void run(Shortcut s) {
        if (QCOMMAND) Q.run(s);
        else send((String) s.entry());
    }

    private static void send(String command) {
        Minecraft client = Minecraft.getInstance();
        client.gui.setScreen((Screen) null);
        if (client.player != null) client.player.connection.sendCommand(command);
    }

    /** Écran qui modifie ou supprime le raccourci ; null s'il a été retiré directement. */
    public static Screen edit(Screen parent, Shortcut s) {
        if (QCOMMAND) return Q.edit(parent, (CommandEntry) s.entry());
        MobileConfig.get().shortcuts.remove((String) s.entry());
        MobileConfig.get().save();
        return null;
    }

    public static Screen add(Screen parent) {
        return QCOMMAND ? Q.add(parent) : new AddShortcutScreen(parent);
    }

    /** @return vrai si une icône a été dessinée */
    public static boolean drawIcon(GuiGraphicsExtractor g, Shortcut s, int x, int y) {
        return QCOMMAND && Q.drawIcon(g, s, x, y);
    }

    // ---------- Pour l'écran de modification, avec QCommand ----------

    public static void save(CommandEntry entry) {
        if (QCommandStorage.commands().contains(entry)) QCommandStorage.save();
        else QCommandStorage.add(entry);
    }

    public static void remove(CommandEntry entry) { QCommandStorage.remove(entry); }

    public static void moveFirst(CommandEntry entry) {
        List<CommandEntry> order = new ArrayList<>(QCommandStorage.commands());
        if (!order.remove(entry)) return;
        for (CommandEntry e : order) QCommandStorage.remove(e);
        for (CommandEntry e : order) QCommandStorage.add(e);
    }

    /** Ajoute une seule fois les commandes du serveur à celles de QCommand. */
    static void mergeDefaults() {
        MobileConfig config = MobileConfig.get();
        if (!QCOMMAND || config.shortcutsMerged) return;
        Q.merge(config.shortcuts);
        config.shortcutsMerged = true;
        config.save();
    }

    /** À part, pour que le jeu démarre aussi sans QCommand. */
    private static final class Q {
        private static final Map<String, String> ICONS = Map.ofEntries(
                Map.entry("shop", "emerald"), Map.entry("home", "red_bed"), Map.entry("pvp", "diamond_sword"),
                Map.entry("spawn", "compass"), Map.entry("st", "slime_ball"), Map.entry("claim", "golden_shovel"),
                Map.entry("tpa", "ender_eye"), Map.entry("pay", "gold_ingot"), Map.entry("sell", "chest"),
                Map.entry("vote", "tripwire_hook"), Map.entry("jobs", "iron_pickaxe"), Map.entry("fight", "netherite_sword"),
                Map.entry("1v1", "iron_sword"), Map.entry("cosmetiques", "leather_helmet"), Map.entry("musique", "music_disc_cat"));

        static List<Shortcut> all() {
            List<Shortcut> out = new ArrayList<>();
            for (CommandEntry e : QCommandStorage.commands()) {
                List<String> commands = e.allCommands();
                if (!commands.isEmpty()) out.add(new Shortcut(commands.getFirst() + (commands.size() > 1 ? " +" + (commands.size() - 1) : ""), e));
            }
            return out;
        }

        static void run(Shortcut s) {
            Minecraft.getInstance().gui.setScreen((Screen) null);
            QCommandActions.execute((CommandEntry) s.entry());
        }

        static Screen edit(Screen parent, CommandEntry entry) { return new EditShortcutScreen(parent, entry); }
        static Screen add(Screen parent) { return edit(parent, new CommandEntry("")); }

        static boolean drawIcon(GuiGraphicsExtractor g, Shortcut s, int x, int y) {
            QCommandIcon icon = QCommandIcon.resolve((CommandEntry) s.entry());
            if (icon == null) return false;
            icon.render(g, x, y);
            return true;
        }

        static void merge(List<String> defaults) {
            List<CommandEntry> list = QCommandStorage.commands();
            for (String command : defaults) {
                String full = "/" + command;
                if (list.stream().anyMatch(e -> e.allCommands().contains(full))) continue;
                CommandEntry e = new CommandEntry(full);
                e.iconItem = "item:minecraft:" + ICONS.getOrDefault(command, "paper");
                QCommandStorage.add(e);
            }
        }
    }
}
