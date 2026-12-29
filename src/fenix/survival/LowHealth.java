package fenix.survival;

import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffectType;

/** A short adrenaline rush when health gets low, then tiredness and a heartbeat only the player hears. */
final class LowHealth implements Listener {
    private static final int TIRED_LEVEL = 1;
    private static final int SECONDS_PER_BEAT = 2;

    private final Settings.LowHealth settings;
    private final Players players;
    private final Downed downed;

    LowHealth(Settings.LowHealth settings, Players players, Downed downed) {
        this.settings = settings;
        this.players = players;
        this.downed = downed;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || event.getFinalDamage() <= 0 || !Players.isPlaying(player)) {
            return;
        }
        double health = player.getHealth() - event.getFinalDamage();
        Vitals vitals = players.get(player);
        if (vitals == null || health <= 0 || !isLow(player, health) || downed.test(player)) {
            return;
        }
        vitals.heartbeatSecondsLeft = settings.heartbeatSeconds();
        long now = System.currentTimeMillis();
        if (settings.rushSeconds() > 0 && now >= vitals.rushReadyAt) {
            vitals.rushReadyAt = now + settings.waitSeconds() * 1000L;
            vitals.rushSecondsLeft = settings.rushSeconds();
            vitals.save(player);
            Effects.give(player, PotionEffectType.SPEED, settings.speedLevel(), settings.rushSeconds());
            Effects.give(player, PotionEffectType.STRENGTH, settings.strengthLevel(), settings.rushSeconds());
        }
    }

    void everySecond(Player player, Vitals vitals) {
        if (vitals.rushSecondsLeft > 0) {
            if (--vitals.rushSecondsLeft == 0) {
                Effects.give(player, PotionEffectType.SLOWNESS, TIRED_LEVEL, settings.tiredSeconds());
            }
            return;
        }
        if (vitals.heartbeatSecondsLeft <= 0) {
            return;
        }
        if (!isLow(player, player.getHealth())) {
            vitals.heartbeatSecondsLeft = 0;
            return;
        }
        if (vitals.heartbeatSecondsLeft-- % SECONDS_PER_BEAT == 0) {
            player.playSound(player, Sound.ENTITY_WARDEN_HEARTBEAT, SoundCategory.PLAYERS, 1, 1);
        }
    }

    /** Dead, downed or no longer in survival: neither the tiredness nor the heartbeat follows. */
    void stop(Vitals vitals) {
        vitals.rushSecondsLeft = 0;
        vitals.heartbeatSecondsLeft = 0;
    }

    private boolean isLow(Player player, double health) {
        AttributeInstance max = player.getAttribute(Attribute.MAX_HEALTH);
        return max != null && health <= max.getValue() * settings.threshold();
    }
}
