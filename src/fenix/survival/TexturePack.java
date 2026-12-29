package fenix.survival;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.Objects;
import java.util.UUID;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

/** Offered on top of other server packs: a pack with its own id does not replace the others. */
record TexturePack(UUID id, String url, byte[] sha1, String prompt, boolean required) {
    private static final int SHA1_BYTES = 20;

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

    void offer(Player player) {
        player.addResourcePack(id, url, sha1, prompt, required);
    }
}
