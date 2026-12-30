package fenix.survival;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.ShadowColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.entity.Player;

/**
 * Ten drops in the title of a boss bar, which leaves the action bar to the other plugins. The bar under the title is a
 * white one at zero, whose background is transparent in the texture pack. Players without the pack get text and a blue bar.
 */
final class ThirstBar {
    private static final Key FONT = Key.key("survivalfenix", "thirst");
    private static final String FULL = "\ue000";
    private static final String HALF = "\ue001";
    private static final String EMPTY = "\ue002";
    private static final int DROPS = (int) Settings.FULL_THIRST;
    /** From this many half drops down, the empty drops turn red. */
    private static final int WARNING_HALVES = 4;
    private static final TextColor WARNING = TextColor.color(0xFF7070);

    private final BossBar bar = BossBar.bossBar(Component.empty(), 0, BossBar.Color.BLUE, BossBar.Overlay.PROGRESS);
    /** Packs with the drops that the player has now. One is enough, so losing another one changes nothing. */
    private final Set<UUID> loadedPacks = new HashSet<>();
    private int shownHalves = -1;
    private boolean visible;

    /** Sends something only when what is on the screen changes. Returns whether the number of half drops changed. */
    boolean show(Player player, double thirst) {
        int halves = (int) Math.ceil(thirst * 2);
        boolean changed = halves != shownHalves;
        if (changed) {
            shownHalves = halves;
            draw();
        }
        if (!visible) {
            visible = true;
            player.showBossBar(bar);
        }
        return changed;
    }

    void hide(Player player) {
        if (visible) {
            visible = false;
            player.hideBossBar(bar);
        }
    }

    void texturesLoaded(UUID pack, boolean loaded) {
        boolean changed = loaded ? loadedPacks.add(pack) : loadedPacks.remove(pack);
        if (changed && shownHalves >= 0) {
            draw();
        }
    }

    private void draw() {
        if (!loadedPacks.isEmpty()) {
            bar.color(BossBar.Color.WHITE).progress(0).name(drops(shownHalves));
        } else {
            String amount = shownHalves % 2 == 0 ? String.valueOf(shownHalves / 2) : shownHalves / 2 + ",5";
            bar.color(BossBar.Color.BLUE).progress(shownHalves / (2f * DROPS))
                .name(Component.text("Água: " + amount + " de " + DROPS, shownHalves <= WARNING_HALVES ? WARNING : NamedTextColor.WHITE));
        }
    }

    private static Component drops(int halves) {
        int full = halves / 2;
        int half = halves % 2;
        TextComponent.Builder title = Component.text().font(FONT).color(NamedTextColor.WHITE).shadowColor(ShadowColor.none());
        title.append(Component.text(FULL.repeat(full) + HALF.repeat(half)));
        title.append(Component.text(EMPTY.repeat(DROPS - full - half), halves <= WARNING_HALVES ? WARNING : NamedTextColor.WHITE));
        return title.build();
    }
}
