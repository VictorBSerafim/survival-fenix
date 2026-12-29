package fenix.survival;

import fenix.survival.Settings.Fall;
import java.util.List;
import org.bukkit.damage.DamageType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;

/** Slowness and dizziness after a hard landing. The damage itself is only read. */
final class Falls implements Listener {
    private static final double IMMUNE_LEVEL = 4;

    /** From the hardest to the lightest. */
    private final List<Fall> falls;
    private final Downed downed;

    Falls(List<Fall> falls, Downed downed) {
        this.falls = falls;
        this.downed = downed;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFall(EntityDamageEvent event) {
        // The damage type leaves out ender pearls and stalagmites, which can share the FALL cause.
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL || !(event.getEntity() instanceof Player player)
            || event.getDamageSource().getDamageType() != DamageType.FALL || !Players.isPlaying(player)
            || event.getFinalDamage() >= player.getHealth() || downed.test(player)) {
            return;
        }
        ItemStack boots = player.getInventory().getBoots();
        double strength = 1 - (boots == null ? 0 : boots.getEnchantmentLevel(Enchantment.FEATHER_FALLING)) / IMMUNE_LEVEL;
        if (strength <= 0) {
            return;
        }
        for (Fall fall : falls) {
            if (event.getDamage() >= fall.minDamage()) {
                Effects.give(player, PotionEffectType.SLOWNESS, fall.slownessLevel(), fall.slownessSeconds() * strength);
                Effects.give(player, PotionEffectType.NAUSEA, 1, fall.nauseaSeconds() * strength);
                return;
            }
        }
    }
}
