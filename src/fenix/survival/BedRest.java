package fenix.survival;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason;

/**
 * Heals little by little while the player lies in bed. The count starts over each time they lie down, so getting up and
 * down again only delays the next half heart. It does not use the regeneration effect, which the Axolotl's Blessing of
 * the hardcore-revive data pack looks for before giving its own.
 */
final class BedRest {
    private static final double HALF_HEART = 1;

    private final int secondsPerHalfHeart;

    BedRest(int secondsPerHalfHeart) {
        this.secondsPerHalfHeart = secondsPerHalfHeart;
    }

    void everySecond(Player player, Vitals vitals) {
        if (secondsPerHalfHeart == 0 || !player.isSleeping()) {
            vitals.secondsInBed = 0;
        } else if (++vitals.secondsInBed >= secondsPerHalfHeart) {
            vitals.secondsInBed = 0;
            player.heal(HALF_HEART, RegainReason.CUSTOM);
        }
    }

    void stop(Vitals vitals) {
        vitals.secondsInBed = 0;
    }
}
