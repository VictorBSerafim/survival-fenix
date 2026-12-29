package fenix.survival;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/** Tells who SimpleRevive (optional) is holding at one health point, waiting for a rescue. */
interface Downed extends Predicate<Player> {
    /** Checked in SimpleRevive 1.5.0.0, which has no official API for this. */
    String MANAGER = "io.github.derexxd.simpleRevive.manager.DownedManager";

    static Downed find(Logger logger) {
        Plugin simpleRevive = Bukkit.getPluginManager().getPlugin("SimpleRevive");
        if (simpleRevive == null || !simpleRevive.isEnabled()) {
            logger.info("SimpleRevive: not found");
            return player -> false;
        }
        try {
            Class<?> manager = Class.forName(MANAGER, true, simpleRevive.getClass().getClassLoader());
            MethodHandle isDowned = MethodHandles.publicLookup()
                .findStatic(manager, "isDowned", MethodType.methodType(boolean.class, UUID.class));
            logger.info("SimpleRevive: connected");
            return player -> {
                try {
                    return (boolean) isDowned.invokeExact(player.getUniqueId());
                } catch (Throwable e) {
                    throw new IllegalStateException("SimpleRevive failed to answer", e);
                }
            };
        } catch (ReflectiveOperationException e) {
            logger.log(Level.WARNING, "This SimpleRevive version is not supported. Downed players will be treated as standing.", e);
            return player -> false;
        }
    }
}
