package xyz.goldendupe.gd_extras.world;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

public final class IslandConfig {
    private static final String DEFAULT_YAML = """
            # Void Island Generator configuration
            # Drop Sponge .schem files (WorldEdit / FAWE v2 or v3) into plugins/<YourPlugin>/islands/

            # Grid cell size in chunks (1 chunk = 16 blocks).
            # At most one island can spawn per cell. Automatically expanded if a schematic is larger.
            cell-size-chunks: 8

            # Probability (0.0 to 1.0) that a grid cell spawns an island.
            spawn-chance: 0.35

            # Minimum distance in chunks from (0, 0) where no islands will spawn.
            spawn-safe-radius-chunks: 6

            # Inclusive Y range for the bottom of placed island schematics.
            min-y: 48
            max-y: 112

            # Randomly rotate each island by 0, 90, 180, or 270 degrees.
            random-rotation: true

            # Place a 5x5 bedrock spawn platform at (0..4, 64, 0..4) in chunk (0, 0).
            keep-spawn-bedrock: true

            # Optional relative spawn weights by filename (default weight is 1.0).
            # Higher weight = more common; 0 disables a schematic without deleting it.
            weights:
              # example_rare_island.schem: 0.25

            # Island chest tier selection (items themselves are rolled by your Java IslandLoot.Roller).
            # Tip: Unnamed chests roll a random tier by weight. To force a specific tier on a chest
            # inside a schematic, rename that chest on an anvil to the tier name (e.g. "Legendary")
            # before saving the .schem file.
            chests:
              enabled: true
              # false = only fill empty chests (or tier-named chests); true = overwrite all schematic chests.
              replace-existing-items: false
              # Set the chest inventory title to the rolled tier's title.
              set-chest-title: true
              # Container block types eligible for random island loot.
              containers:
                - CHEST
                - TRAPPED_CHEST
                - BARREL

              # Weights and titles match IslandLoot.Tier enum names (case-insensitive).
              tiers:
                basic:
                  weight: 65.0
                  title: "&7Basic Island Chest"
                epic:
                  weight: 25.0
                  title: "&5&lEpic Island Chest"
                legendary:
                  weight: 10.0
                  title: "&6&lLegendary Island Chest"
            """;

    private final int cellSizeChunks;
    private final double spawnChance;
    private final int spawnSafeRadiusChunks;
    private final int minY;
    private final int maxY;
    private final boolean randomRotation;
    private final boolean keepSpawnBedrock;
    private final Map<String, Double> weights;
    private final IslandLoot loot;

    private IslandConfig(
        int cellSizeChunks,
        double spawnChance,
        int spawnSafeRadiusChunks,
        int minY,
        int maxY,
        boolean randomRotation,
        boolean keepSpawnBedrock,
        Map<String, Double> weights,
        IslandLoot loot
    ) {
        this.cellSizeChunks = cellSizeChunks;
        this.spawnChance = spawnChance;
        this.spawnSafeRadiusChunks = spawnSafeRadiusChunks;
        this.minY = minY;
        this.maxY = maxY;
        this.randomRotation = randomRotation;
        this.keepSpawnBedrock = keepSpawnBedrock;
        this.weights = weights;
        this.loot = loot;
    }

    public static IslandConfig load(Path dataFolder, Logger logger, IslandLoot.Roller lootRoller) {
        Path islandsDir = dataFolder.resolve("islands");
        Path configFile = dataFolder.resolve("islands.yml");

        try {
            Files.createDirectories(islandsDir);
            if (Files.notExists(configFile)) {
                Files.writeString(configFile, DEFAULT_YAML, StandardCharsets.UTF_8);
            }
        } catch (IOException ex) {
            logger.log(Level.WARNING, "Failed to initialize islands folder or islands.yml; using defaults", ex);
            return defaults(lootRoller);
        }

        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(configFile.toFile());
        int cellSizeChunks = Math.max(1, yaml.getInt("cell-size-chunks", 8));
        double spawnChance = Math.clamp(yaml.getDouble("spawn-chance", 0.35), 0.0, 1.0);
        int spawnSafeRadiusChunks = Math.max(0, yaml.getInt("spawn-safe-radius-chunks", 6));
        int minY = yaml.getInt("min-y", 48);
        int maxY = Math.max(minY, yaml.getInt("max-y", 112));
        boolean randomRotation = yaml.getBoolean("random-rotation", true);
        boolean keepSpawnBedrock = yaml.getBoolean("keep-spawn-bedrock", true);

        Map<String, Double> weights = new LinkedHashMap<>();
        ConfigurationSection section = yaml.getConfigurationSection("weights");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                double weight = section.getDouble(key, 1.0);
                if (weight >= 0.0) {
                    weights.put(key.toLowerCase(Locale.ROOT), weight);
                }
            }
        }

        IslandLoot loot = IslandLoot.load(yaml.getConfigurationSection("chests"), lootRoller, logger);

        return new IslandConfig(
            cellSizeChunks,
            spawnChance,
            spawnSafeRadiusChunks,
            minY,
            maxY,
            randomRotation,
            keepSpawnBedrock,
            Collections.unmodifiableMap(weights),
            loot
        );
    }

    private static IslandConfig defaults(IslandLoot.Roller lootRoller) {
        return new IslandConfig(8, 0.35, 6, 48, 112, true, true, Map.of(), IslandLoot.defaults(lootRoller));
    }

    public int cellSizeChunks() {
        return this.cellSizeChunks;
    }

    public double spawnChance() {
        return this.spawnChance;
    }

    public int spawnSafeRadiusChunks() {
        return this.spawnSafeRadiusChunks;
    }

    public int minY() {
        return this.minY;
    }

    public int maxY() {
        return this.maxY;
    }

    public boolean randomRotation() {
        return this.randomRotation;
    }

    public boolean keepSpawnBedrock() {
        return this.keepSpawnBedrock;
    }

    public double weightFor(String fileName) {
        return this.weights.getOrDefault(fileName.toLowerCase(Locale.ROOT), 1.0);
    }

    public IslandLoot loot() {
        return this.loot;
    }
}
