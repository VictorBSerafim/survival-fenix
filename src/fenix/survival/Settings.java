package fenix.survival;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.logging.Logger;
import java.util.stream.Stream;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;

/** The values of config.yml, already checked. Percentages are kept as factors (15% less = 0.85). */
record Settings(Thirst thirst, List<Fall> falls, LowHealth lowHealth, int bedSecondsPerHalfHeart) {
    static final double FULL_THIRST = 10;
    private static final int MAX_SECONDS = 3600;
    private static final int MAX_EFFECT_LEVEL = 5;

    /** Stages go from the emptiest to the fullest, so the first one that fits is the right one. */
    record Thirst(double idleLossPerSecond, double lossPerExhaustion, double bottle, List<Stage> stages, Set<DamageCause> raisedCauses) {}

    record Stage(double maxDrops, double healing, double dealt, double taken, double speed) {
        static final Stage NONE = new Stage(FULL_THIRST, 1, 1, 1, 1);
    }

    record Fall(double minDamage, int slownessLevel, double slownessSeconds, double nauseaSeconds) {}

    record LowHealth(double threshold, int rushSeconds, int speedLevel, int strengthLevel, int waitSeconds,
                     int tiredSeconds, int heartbeatSeconds) {}

    static Settings from(FileConfiguration config, Logger logger) {
        Reader in = new Reader(config, logger);
        List<Stage> stages = Stream.of("leve", "forte", "sem-agua").map(name -> "sede.estagios." + name + ".")
            .map(path -> new Stage(in.number(path + "ate-gotas", 0, FULL_THIRST),
                in.number(path + "cura-natural", 0, 100) / 100, in.number(path + "dano-causado", 0, 100) / 100,
                in.number(path + "dano-recebido", 100, 200) / 100, in.number(path + "velocidade", 10, 100) / 100))
            .sorted(Comparator.comparingDouble(Stage::maxDrops)).toList();
        List<Fall> falls = Stream.of("leve", "media", "forte").map(name -> "quedas." + name + ".")
            .map(path -> new Fall(in.number(path + "dano-minimo", 0, 1000), in.whole(path + "nivel-lentidao", 0, MAX_EFFECT_LEVEL),
                in.number(path + "segundos-lentidao", 0, MAX_SECONDS), in.number(path + "segundos-tontura", 0, MAX_SECONDS)))
            .sorted(Comparator.comparingDouble(Fall::minDamage).reversed()).toList();
        return new Settings(
            new Thirst(FULL_THIRST / (in.number("sede.minutos-para-esvaziar", 0.1, 100_000) * 60),
                in.number("sede.gotas-por-esforco", 0, FULL_THIRST), in.number("sede.gotas-por-garrafa", 0, FULL_THIRST),
                stages, in.causes("sede.danos-que-aumentam")),
            falls,
            new LowHealth(in.number("pouca-vida.limite", 0, 100) / 100, in.whole("pouca-vida.adrenalina.segundos", 0, MAX_SECONDS),
                in.whole("pouca-vida.adrenalina.nivel-velocidade", 0, MAX_EFFECT_LEVEL),
                in.whole("pouca-vida.adrenalina.nivel-forca", 0, MAX_EFFECT_LEVEL),
                in.whole("pouca-vida.adrenalina.espera-segundos", 0, 1_000_000),
                in.whole("pouca-vida.segundos-cansaco", 0, MAX_SECONDS), in.whole("pouca-vida.segundos-coracao", 0, MAX_SECONDS)),
            in.whole("cama.segundos-por-meio-coracao", 0, MAX_SECONDS));
    }

    private record Reader(FileConfiguration config, Logger logger) {
        double number(String path, double min, double max) {
            Configuration defaults = Objects.requireNonNull(config.getDefaults());
            double value = config.getDouble(path, Double.NaN);
            if (value >= min && value <= max) {
                return value;
            }
            // Also covers text in place of a number and options missing from an older config.yml.
            double fallback = defaults.getDouble(path);
            if (config.isSet(path)) {
                logger.warning("Wrong value in config.yml: " + path + " must be from " + min + " to " + max + ". Using " + fallback + ".");
            }
            return fallback;
        }

        int whole(String path, int min, int max) {
            return (int) Math.round(number(path, min, max));
        }

        Set<DamageCause> causes(String path) {
            Set<DamageCause> causes = EnumSet.noneOf(DamageCause.class);
            for (String name : config.getStringList(path)) {
                try {
                    causes.add(DamageCause.valueOf(name));
                } catch (IllegalArgumentException e) {
                    logger.warning("Unknown damage type in " + path + ": " + name);
                }
            }
            return causes;
        }
    }
}
