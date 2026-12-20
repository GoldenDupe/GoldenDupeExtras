package xyz.goldendupe.gd_extras.world;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.logging.Logger;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.block.Container;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/**
 * Tiered chest dispatcher for schematic islands.
 * Picks a tier (BASIC, EPIC, LEGENDARY) and delegates item creation to your own Java {@link Roller}.
 * Thread-safe and deterministic per (worldSeed, x, y, z) so it works cleanly on Paper and Folia.
 */
public final class IslandLoot {
    /**
     * The 3 island chest tiers. Rename {@code EPIC} to whatever you want your 3rd tier called
     * (and update the matching key under {@code chests.tiers:} in islands.yml).
     */
    public enum Tier {
        BASIC(65.0, "&7Basic Island Chest"),
        EPIC(25.0, "&5&lEpic Island Chest"),
        LEGENDARY(10.0, "&6&lLegendary Island Chest");

        private final double defaultWeight;
        private final String defaultTitle;

        Tier(double defaultWeight, String defaultTitle) {
            this.defaultWeight = defaultWeight;
            this.defaultTitle = defaultTitle;
        }

        public double defaultWeight() {
            return this.defaultWeight;
        }

        public String defaultTitle() {
            return this.defaultTitle;
        }
    }

    /**
     * Supply your own item-rolling logic here.
     *
     * <p><b>Folia note:</b> Called on chunk-generation worker threads. Use the provided {@code random}
     * and only construct {@link ItemStack}s from read-only / thread-safe state — do not access live
     * worlds or players inside this callback.
     */
    @FunctionalInterface
    public interface Roller {
        List<ItemStack> roll(Tier tier, Random random);
    }

    private static final LegacyComponentSerializer AMPERSAND = LegacyComponentSerializer.legacyAmpersand();
    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    private final boolean enabled;
    private final boolean replaceExistingItems;
    private final boolean setChestTitle;
    private final Set<Material> eligibleContainers;
    private final Map<Tier, TierSettings> tierSettings;
    private final double totalTierWeight;
    private final Roller roller;

    private IslandLoot(
        boolean enabled,
        boolean replaceExistingItems,
        boolean setChestTitle,
        Set<Material> eligibleContainers,
        Map<Tier, TierSettings> tierSettings,
        double totalTierWeight,
        Roller roller
    ) {
        this.enabled = enabled;
        this.replaceExistingItems = replaceExistingItems;
        this.setChestTitle = setChestTitle;
        this.eligibleContainers = eligibleContainers;
        this.tierSettings = tierSettings;
        this.totalTierWeight = totalTierWeight;
        this.roller = roller;
    }

    public static IslandLoot disabled() {
        return new IslandLoot(false, false, false, EnumSet.noneOf(Material.class), Map.of(), 0.0, null);
    }

    public static IslandLoot defaults(Roller roller) {
        if (roller == null) {
            return disabled();
        }
        EnumSet<Material> containers = EnumSet.of(Material.CHEST, Material.TRAPPED_CHEST, Material.BARREL);
        EnumMap<Tier, TierSettings> map = new EnumMap<>(Tier.class);
        double sum = 0.0;
        for (Tier tier : Tier.values()) {
            map.put(tier, new TierSettings(tier.defaultWeight(), parseLegacy(tier.defaultTitle())));
            sum += tier.defaultWeight();
        }
        return new IslandLoot(true, false, true, containers, map, sum, roller);
    }

    public static IslandLoot load(ConfigurationSection section, Roller roller, Logger logger) {
        if (roller == null || section == null || !section.getBoolean("enabled", true)) {
            return disabled();
        }

        boolean replaceExisting = section.getBoolean("replace-existing-items", false);
        boolean setChestTitle = section.getBoolean("set-chest-title", true);

        EnumSet<Material> containers = EnumSet.noneOf(Material.class);
        List<String> containerNames = section.getStringList("containers");
        if (containerNames.isEmpty()) {
            containers.add(Material.CHEST);
            containers.add(Material.TRAPPED_CHEST);
            containers.add(Material.BARREL);
        } else {
            for (String raw : containerNames) {
                Material mat = Material.matchMaterial(raw);
                if (mat != null && mat.isBlock()) {
                    containers.add(mat);
                } else {
                    logger.warning("IslandLoot: unknown container material '" + raw + "'");
                }
            }
        }

        ConfigurationSection tiersSection = section.getConfigurationSection("tiers");
        EnumMap<Tier, TierSettings> settingsMap = new EnumMap<>(Tier.class);
        double totalWeight = 0.0;

        for (Tier tier : Tier.values()) {
            ConfigurationSection ts = findTierSection(tiersSection, tier);
            double weight = ts != null ? Math.max(0.0, ts.getDouble("weight", tier.defaultWeight())) : tier.defaultWeight();
            String rawTitle = ts != null ? ts.getString("title", tier.defaultTitle()) : tier.defaultTitle();
            Component title = (rawTitle != null && !rawTitle.isBlank()) ? parseLegacy(rawTitle) : null;
            settingsMap.put(tier, new TierSettings(weight, title));
            totalWeight += weight;
        }

        return new IslandLoot(true, replaceExisting, setChestTitle, containers, settingsMap, totalWeight, roller);
    }

    private static ConfigurationSection findTierSection(ConfigurationSection tiersSection, Tier tier) {
        if (tiersSection == null) {
            return null;
        }
        for (String key : tiersSection.getKeys(false)) {
            if (key.equalsIgnoreCase(tier.name())) {
                return tiersSection.getConfigurationSection(key);
            }
        }
        return null;
    }

    public boolean enabled() {
        return this.enabled;
    }

    public boolean replaceExistingItems() {
        return this.replaceExistingItems;
    }

    public boolean isEligibleContainer(Material material) {
        return this.enabled && this.eligibleContainers.contains(material);
    }

    /**
     * Checks if a chest's schematic custom name matches a tier name (e.g. "Legendary", "Epic", "Basic").
     */
    public Tier matchTierByName(Component customName) {
        if (customName == null) {
            return null;
        }
        String plain = PLAIN.serialize(customName).trim().toLowerCase(Locale.ROOT);
        for (Tier tier : Tier.values()) {
            String lower = tier.name().toLowerCase(Locale.ROOT);
            if (plain.equals(lower) || plain.equals(lower + " chest")) {
                return tier;
            }
        }
        return null;
    }

    /**
     * Picks the tier (or uses {@code pinnedTier}), invokes your {@link Roller}, and scatters the
     * returned items into random empty slots of the container.
     */
    public boolean populateChest(Container container, long worldSeed, int wx, int wy, int wz, Tier pinnedTier) {
        if (!this.enabled || this.roller == null) {
            return false;
        }

        Random rng = new Random(mixChestSeed(worldSeed, wx, wy, wz));
        Tier tier = pinnedTier != null ? pinnedTier : this.rollTier(rng);
        if (tier == null) {
            return false;
        }

        List<ItemStack> items = this.roller.roll(tier, rng);
        Inventory inv = container.getInventory();
        inv.clear();

        int invSize = inv.getSize();
        if (items != null && !items.isEmpty() && invSize > 0) {
            // Partial Fisher-Yates shuffle so items are scattered randomly across the chest slots.
            int[] slots = new int[invSize];
            for (int i = 0; i < invSize; i++) {
                slots[i] = i;
            }

            int placed = 0;
            for (ItemStack item : items) {
                if (placed >= invSize) {
                    break;
                }
                if (item == null || item.getType().isAir() || item.getAmount() <= 0) {
                    continue;
                }
                int pick = placed + rng.nextInt(invSize - placed);
                int slot = slots[pick];
                slots[pick] = slots[placed];
                placed++;
                inv.setItem(slot, item);
            }
        }

        TierSettings settings = this.tierSettings.get(tier);
        if (this.setChestTitle && settings != null && settings.title() != null) {
            container.customName(settings.title());
        }
        return true;
    }

    private Tier rollTier(Random rng) {
        if (this.totalTierWeight <= 0.0) {
            return null;
        }
        double target = rng.nextDouble() * this.totalTierWeight;
        double running = 0.0;
        Tier lastPositive = null;
        for (Tier tier : Tier.values()) {
            TierSettings settings = this.tierSettings.get(tier);
            double weight = settings != null ? settings.weight() : 0.0;
            if (weight > 0.0) {
                lastPositive = tier;
                running += weight;
                if (target < running) {
                    return tier;
                }
            }
        }
        return lastPositive;
    }

    private static Component parseLegacy(String text) {
        return AMPERSAND.deserialize(text).decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }

    private static long mixChestSeed(long worldSeed, int x, int y, int z) {
        long h = worldSeed ^ 0x517CC1B727220A95L;
        h ^= x * 0x9E3779B97F4A7C15L;
        h = Long.rotateLeft(h, 23) * 0xBF58476D1CE4E5B9L;
        h ^= y * 0x94D049BB133111EBL;
        h = Long.rotateLeft(h, 19) * 0x9E3779B97F4A7C15L;
        h ^= z * 0x9E3779B97F4A7C15L;
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        return h ^ (h >>> 31);
    }

    private record TierSettings(double weight, Component title) {
    }
}
