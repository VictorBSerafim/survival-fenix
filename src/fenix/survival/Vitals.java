package fenix.survival;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

/** What the plugin remembers about one online player. Only the server's main thread touches it. */
final class Vitals {
    private final NamespacedKey thirstKey;
    private final NamespacedKey rushReadyKey;

    final ThirstBar bar = new ThirstBar();
    /** Wall-clock time from which another adrenaline rush is possible. */
    long rushReadyAt;
    int rushSecondsLeft;
    int heartbeatSecondsLeft;
    int secondsInBed;
    private double thirst;

    Vitals(Plugin plugin, Player player) {
        thirstKey = new NamespacedKey(plugin, "thirst");
        rushReadyKey = new NamespacedKey(plugin, "rush_ready_at");
        PersistentDataContainer data = player.getPersistentDataContainer();
        setThirst(data.getOrDefault(thirstKey, PersistentDataType.DOUBLE, Settings.FULL_THIRST));
        rushReadyAt = data.getOrDefault(rushReadyKey, PersistentDataType.LONG, 0L);
    }

    void save(Player player) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        data.set(thirstKey, PersistentDataType.DOUBLE, thirst);
        data.set(rushReadyKey, PersistentDataType.LONG, rushReadyAt);
    }

    double thirst() {
        return thirst;
    }

    void setThirst(double drops) {
        thirst = Math.clamp(drops, 0, Settings.FULL_THIRST);
    }
}
