package fenix.survival;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

final class Effects {
    private static final int TICKS_PER_SECOND = 20;

    private Effects() {}

    /** The game keeps a stronger or longer effect the player already has, such as one from a beacon or a potion. */
    static void give(Player player, PotionEffectType type, int level, double seconds) {
        int ticks = (int) Math.round(seconds * TICKS_PER_SECOND);
        if (level > 0 && ticks > 0) {
            player.addPotionEffect(new PotionEffect(type, ticks, level - 1, false, false, true));
        }
    }
}
