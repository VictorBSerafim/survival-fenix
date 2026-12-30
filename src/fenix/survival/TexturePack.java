package fenix.survival;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.Objects;
import java.util.UUID;
import java.util.logging.Logger;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

/** Offered on top of other server packs: a pack with its own id does not replace the others. */
record TexturePack(UUID id, String url, byte[] sha1, String prompt, boolean required) {
    private static final int SHA1_BYTES = 20;
    private static final String SERVER_PACK = "id-do-pacote-do-servidor";

    static TexturePack from(ConfigurationSection config) {
        // Without a second argument, sections missing from an older config.yml use the values shipped with the plugin.
        String sha1 = Objects.requireNonNullElse(config.getString("sha1"), "");
        byte[] hash = HexFormat.of().parseHex(sha1);
        if (hash.length != SHA1_BYTES) {
            throw new IllegalArgumentException("sha1 must have 40 hexadecimal digits");
        }
        UUID id = UUID.nameUUIDFromBytes(("survival-fenix:" + sha1).getBytes(StandardCharsets.UTF_8));
        return new TexturePack(id, Objects.requireNonNullElse(config.getString("url"), ""), hash,
            Objects.requireNonNullElse(config.getString("prompt"), ""), config.getBoolean("required"));
    }

    /** The pack another plugin offers with the same drops, or null when the option is empty. */
    static UUID serverPack(ConfigurationSection config, Logger logger) {
        String text = Objects.requireNonNullElse(config.getString(SERVER_PACK), "").strip();
        if (text.isEmpty()) {
            return null;
        }
        UUID id = parse(text);
        if (id == null) {
            String fallback = Objects.requireNonNull(Objects.requireNonNull(config.getRoot()).getDefaults())
                .getString(config.getCurrentPath() + "." + SERVER_PACK);
            logger.warning("Wrong value in config.yml: " + config.getCurrentPath() + "." + SERVER_PACK + " must be a UUID. Using " + fallback + ".");
            id = UUID.fromString(Objects.requireNonNull(fallback));
        }
        return id;
    }

    /** UUID.fromString also accepts shortened ids, which would silently become a different one. */
    private static UUID parse(String text) {
        try {
            UUID id = UUID.fromString(text);
            return id.toString().equalsIgnoreCase(text) ? id : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    void offer(Player player) {
        player.addResourcePack(id, url, sha1, prompt, required);
    }
}
