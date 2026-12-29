package fenix.survival;

import fenix.survival.Settings.Stage;
import java.util.EnumSet;
import java.util.Set;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityExhaustionEvent;
import org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionType;

/** Water level and the weakness that comes with thirst. Nothing here ever hurts the player. */
final class Thirst implements Listener {
    private static final Set<ExhaustionReason> EFFORT = EnumSet.of(ExhaustionReason.SPRINT, ExhaustionReason.JUMP,
        ExhaustionReason.JUMP_SPRINT, ExhaustionReason.SWIM, ExhaustionReason.WALK_UNDERWATER, ExhaustionReason.WALK_ON_WATER,
        ExhaustionReason.ATTACK, ExhaustionReason.BLOCK_MINED);
    private static final Set<DamageCause> OWN_STRENGTH = EnumSet.of(
        DamageCause.ENTITY_ATTACK, DamageCause.ENTITY_SWEEP_ATTACK, DamageCause.PROJECTILE);

    private final Settings.Thirst settings;
    private final Players players;
    private final NamespacedKey speedKey;

    Thirst(Plugin plugin, Settings.Thirst settings, Players players) {
        this.settings = settings;
        this.players = players;
        speedKey = new NamespacedKey(plugin, "thirst");
    }

    void everySecond(Player player, Vitals vitals, boolean able) {
        if (able) {
            vitals.setThirst(vitals.thirst() - settings.idleLossPerSecond());
        }
        if (vitals.bar.show(player, vitals.thirst())) {
            // The game keeps this in the player's file on its own schedule, together with the inventory.
            vitals.save(player);
        }
        setSpeed(player, stageOf(vitals).speed());
    }

    void stop(Player player, Vitals vitals) {
        vitals.bar.hide(player);
        setSpeed(player, 1);
    }

    private void setSpeed(Player player, double factor) {
        AttributeInstance speed = player.getAttribute(Attribute.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        AttributeModifier current = speed.getModifier(speedKey);
        double amount = factor - 1;
        if (current != null && current.getAmount() != amount) {
            speed.removeModifier(speedKey);
            current = null;
        }
        if (current == null && amount != 0) {
            speed.addTransientModifier(new AttributeModifier(
                speedKey, amount, AttributeModifier.Operation.MULTIPLY_SCALAR_1, EquipmentSlotGroup.ANY));
        }
    }

    private Stage stageOf(Vitals vitals) {
        for (Stage stage : settings.stages()) {
            if (vitals.thirst() <= stage.maxDrops()) {
                return stage;
            }
        }
        return Stage.NONE;
    }

    /** Not thirsty in creative and spectator mode. */
    private Stage stageOf(Entity entity) {
        Vitals vitals = entity instanceof Player player && Players.isPlaying(player) ? players.get(player) : null;
        return vitals == null ? Stage.NONE : stageOf(vitals);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onExhaustion(EntityExhaustionEvent event) {
        if (event.getExhaustionReason() == ExhaustionReason.REGEN) {
            // The game charges food for healing even when the healing was reduced or cancelled below.
            event.setExhaustion((float) (event.getExhaustion() * stageOf(event.getEntity()).healing()));
        } else if (EFFORT.contains(event.getExhaustionReason()) && event.getEntity() instanceof Player player && Players.isPlaying(player)) {
            Vitals vitals = players.get(player);
            if (vitals != null) {
                vitals.setThirst(vitals.thirst() - event.getExhaustion() * settings.lossPerExhaustion());
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHeal(EntityRegainHealthEvent event) {
        // SATIATED is healing from food and REGEN is peaceful mode. Potions, golden apples and beds keep working.
        if (event.getRegainReason() != RegainReason.SATIATED && event.getRegainReason() != RegainReason.REGEN) {
            return;
        }
        double healing = stageOf(event.getEntity()).healing();
        if (healing == 0) {
            event.setCancelled(true);
        } else if (healing != 1) {
            event.setAmount(event.getAmount() * healing);
        }
    }

    /** Runs before SimpleRevive, which decides at HIGHEST whether the hit is deadly. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (event instanceof EntityDamageByEntityEvent attack && OWN_STRENGTH.contains(event.getCause())) {
            Entity attacker = attack.getDamager() instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter
                ? shooter : attack.getDamager();
            double dealt = stageOf(attacker).dealt();
            if (dealt != 1) {
                event.setDamage(event.getDamage() * dealt);
            }
        }
        if (event.getEntity() instanceof Player player && settings.raisedCauses().contains(event.getCause())) {
            raise(event, player, stageOf(player).taken());
        }
    }

    /** Thirst never kills: a hit that the player would survive is not raised into one that they would not. */
    private static void raise(EntityDamageEvent event, Player player, double taken) {
        if (taken == 1) {
            return;
        }
        double damage = event.getDamage();
        boolean survives = event.getFinalDamage() < player.getHealth();
        event.setDamage(damage * taken);
        if (survives && event.getFinalDamage() >= player.getHealth()) {
            event.setDamage(damage);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDrink(PlayerItemConsumeEvent event) {
        if (event.getItem().getType() == Material.POTION && event.getItem().getItemMeta() instanceof PotionMeta potion
            && potion.getBasePotionType() == PotionType.WATER) {
            Vitals vitals = players.get(event.getPlayer());
            if (vitals != null) {
                vitals.setThirst(vitals.thirst() + settings.bottle());
            }
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        // Leaving the End also counts as a respawn for the game.
        Vitals vitals = players.get(event.getPlayer());
        if (vitals != null && event.getRespawnReason() != PlayerRespawnEvent.RespawnReason.END_PORTAL) {
            vitals.setThirst(Settings.FULL_THIRST);
        }
    }
}
