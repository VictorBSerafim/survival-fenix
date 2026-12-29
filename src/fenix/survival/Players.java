package fenix.survival;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/** Online players and what the plugin remembers about each. */
final class Players {
    private final Plugin plugin;
    private final Map<UUID, Vitals> online = new HashMap<>();

    Players(Plugin plugin) {
        this.plugin = plugin;
    }

    static boolean isPlaying(Player player) {
        return player.getGameMode() == GameMode.SURVIVAL || player.getGameMode() == GameMode.ADVENTURE;
    }

    void add(Player player) {
        online.put(player.getUniqueId(), new Vitals(plugin, player));
    }

    /** Null for someone who is still joining or has just left. */
    Vitals get(Player player) {
        return online.get(player.getUniqueId());
    }

    void remove(Player player) {
        Vitals vitals = online.remove(player.getUniqueId());
        if (vitals != null) {
            vitals.save(player);
        }
    }

    void removeAll() {
        Bukkit.getOnlinePlayers().forEach(this::remove);
    }
}
