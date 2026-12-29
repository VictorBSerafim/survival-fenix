package fenix.survival;

import java.util.List;
import java.util.Objects;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class SurvivalPlugin extends JavaPlugin implements Listener {
    private static final long TICKS_PER_SECOND = 20;

    private final Players players = new Players(this);
    private Downed downed;
    private Thirst thirst;
    private LowHealth lowHealth;
    private BedRest bedRest;
    private TexturePack texturePack;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        try {
            texturePack = getConfig().getBoolean("texturas.enabled")
                ? TexturePack.from(Objects.requireNonNull(getConfig().getConfigurationSection("texturas"))) : null;
        } catch (IllegalArgumentException e) {
            getLogger().severe("Wrong value in config.yml, the textures are off: " + e.getMessage());
        }
        Settings settings = Settings.from(getConfig(), getLogger());
        downed = Downed.find(getLogger());
        thirst = new Thirst(this, settings.thirst(), players);
        lowHealth = new LowHealth(settings.lowHealth(), players, downed);
        bedRest = new BedRest(settings.bedSecondsPerHalfHeart());
        for (Listener listener : List.of(this, thirst, lowHealth, new Falls(settings.falls(), downed))) {
            getServer().getPluginManager().registerEvents(listener, this);
        }
        Bukkit.getOnlinePlayers().forEach(players::add);
        Bukkit.getScheduler().runTaskTimer(this, this::everySecond, TICKS_PER_SECOND, TICKS_PER_SECOND);
    }

    @Override
    public void onDisable() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            Vitals vitals = players.get(player);
            if (vitals != null) {
                thirst.stop(player, vitals);
            }
        }
        players.removeAll();
    }

    /** The only repeating task: one short pass over the online players, and nothing else in the world. */
    private void everySecond() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            Vitals vitals = players.get(player);
            if (vitals == null) {
                continue;
            }
            boolean playing = Players.isPlaying(player);
            boolean able = playing && !player.isDead() && !downed.test(player);
            if (playing) {
                thirst.everySecond(player, vitals, able);
            } else {
                thirst.stop(player, vitals);
            }
            if (able) {
                lowHealth.everySecond(player, vitals);
                bedRest.everySecond(player, vitals);
            } else {
                lowHealth.stop(vitals);
                bedRest.stop(vitals);
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent event) {
        players.add(event.getPlayer());
        if (texturePack != null) {
            texturePack.offer(event.getPlayer());
        }
    }

    @EventHandler
    public void onTextures(PlayerResourcePackStatusEvent event) {
        Vitals vitals = players.get(event.getPlayer());
        if (vitals == null || texturePack == null || !event.getID().equals(texturePack.id())) {
            return;
        }
        switch (event.getStatus()) {
            case SUCCESSFULLY_LOADED -> vitals.bar.texturesLoaded(true);
            case DECLINED, FAILED_DOWNLOAD, FAILED_RELOAD, INVALID_URL, DISCARDED -> vitals.bar.texturesLoaded(false);
            default -> { }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        players.remove(event.getPlayer());
    }
}
