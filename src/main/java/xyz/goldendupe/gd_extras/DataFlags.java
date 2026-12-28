package xyz.goldendupe.gd_extras;

import io.papermc.paper.persistence.PersistentDataKey;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataType;

public class DataFlags {
    public static final NamespacedKey UNDUPABLE_KEY = new NamespacedKey("goldendupe", "undupable");
    public static final PersistentDataKey<Boolean> UNDUPABLE_PDC_KEY = PersistentDataKey.of(UNDUPABLE_KEY, PersistentDataType.BOOLEAN);
    public static final NamespacedKey UNDUPABLE_AFTER_APPLYING_ENCHANTMENT_KEY = new NamespacedKey("goldendupe", "undupable-after-enchantment");
    public static final PersistentDataKey<Boolean> UNDUPABLE_AFTER_APPLYING_ENCHANTMENT_PDC_KEY = PersistentDataKey.of(UNDUPABLE_AFTER_APPLYING_ENCHANTMENT_KEY, PersistentDataType.BOOLEAN);

    public static final NamespacedKey CANNOT_BE_A_HAT_KEY = new NamespacedKey("goldendupe", "i-am-not-a-hat");
    public static final PersistentDataKey<Boolean> CANNOT_BE_A_HAT_KEY_PDC_KEY = PersistentDataKey.of(CANNOT_BE_A_HAT_KEY, PersistentDataType.BOOLEAN);

    public static final NamespacedKey SKULL_OWNER_KEY = new NamespacedKey("goldendupe", "skull-owner");
    public static final PersistentDataKey<String> SKULL_OWNER_PDC_KEY = PersistentDataKey.of(SKULL_OWNER_KEY, PersistentDataType.STRING);

    public static final NamespacedKey UNSELLABLE_SKULL_KEY = new NamespacedKey("goldendupe", "unsellable-skull");
    public static final PersistentDataKey<Boolean> UNSELLABLE_SKULL_PDC_KEY = PersistentDataKey.of(UNSELLABLE_SKULL_KEY, PersistentDataType.BOOLEAN);

    public static final NamespacedKey SKULL_VALUE_KEY = new NamespacedKey("goldendupe", "skull-value");
    public static final PersistentDataKey<Double> SKULL_VALUE_PDC_KEY = PersistentDataKey.of(SKULL_VALUE_KEY, PersistentDataType.DOUBLE);

    public static final NamespacedKey SKULL_BOUNTY_VALUE_KEY = new NamespacedKey("goldendupe", "skull-bounty-value");
    public static final PersistentDataKey<Double> SKULL_BOUNTY_VALUE_PDC_KEY = PersistentDataKey.of(SKULL_BOUNTY_VALUE_KEY, PersistentDataType.DOUBLE);

    public static final NamespacedKey PLAYTIME_KEY = new NamespacedKey("goldendupe", "playtime");
    public static final PersistentDataKey<Integer> PLAYTIME_PDC_KEY = PersistentDataKey.of(PLAYTIME_KEY, PersistentDataType.INTEGER);

    public static final NamespacedKey PLAYED_BEFORE_14_12_2026_KEY = new NamespacedKey("goldendupe", "player_before_14_12_2026");
    public static final PersistentDataKey<Boolean> PLAYED_BEFORE_14_12_2026_PDC_KEY = PersistentDataKey.of(PLAYED_BEFORE_14_12_2026_KEY, PersistentDataType.BOOLEAN);

    public static final NamespacedKey CHRISTMAS_2026_KEY = new NamespacedKey("goldendupe", "christmas_2026");
    public static final PersistentDataKey<Boolean> CHRISTMAS_2026_PDC_KEY = PersistentDataKey.of(CHRISTMAS_2026_KEY, PersistentDataType.BOOLEAN);

    public static final NamespacedKey PLAYER_EXPLOSION_KEY = new NamespacedKey("goldendupe", "player_explosion");
    public static final PersistentDataKey<Boolean> PLAYER_EXPLOSION_PDC_KEY = PersistentDataKey.of(PLAYER_EXPLOSION_KEY, PersistentDataType.BOOLEAN);
}
