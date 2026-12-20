package xyz.goldendupe.gd_extras.world;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.block.Container;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.block.Sign;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.sign.Side;
import org.bukkit.block.sign.SignSide;
import org.bukkit.entity.EntityType;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.loot.LootTable;
import org.bukkit.loot.Lootable;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Void ChunkGenerator that deterministically spawns random schematic islands across a grid,
 * with a BlockPopulator pass to restore tile entities and fill tiered island loot chests.
 */
public final class IslandVoidGenerator extends ChunkGenerator {
    private final IslandConfig config;
    private final List<WeightedSchematic> schematics;
    private final double totalWeight;
    private final int cellChunks;

    public IslandVoidGenerator(JavaPlugin plugin, IslandLoot.Roller lootRoller) {
        this(plugin.getDataFolder().toPath(), plugin.getLogger(), lootRoller);
    }

    public IslandVoidGenerator(Path dataFolder, Logger logger, IslandLoot.Roller lootRoller) {
        this.config = IslandConfig.load(dataFolder, logger, lootRoller);

        Path islandsDir = dataFolder.resolve("islands");
        List<WeightedSchematic> loaded = new ArrayList<>();
        int maxSpan = 0;

        if (Files.isDirectory(islandsDir)) {
            List<Path> files;
            try (Stream<Path> stream = Files.list(islandsDir)) {
                files = stream
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".schem"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString().toLowerCase(Locale.ROOT)))
                    .toList();
            } catch (IOException ex) {
                logger.log(Level.WARNING, "Failed to list island schematics in " + islandsDir, ex);
                files = List.of();
            }

            for (Path file : files) {
                double weight = this.config.weightFor(file.getFileName().toString());
                if (weight <= 0.0) {
                    continue;
                }
                try {
                    IslandSchematic schematic = IslandSchematic.load(file);
                    loaded.add(new WeightedSchematic(schematic, weight));
                    maxSpan = Math.max(maxSpan, schematic.maxHorizontalSpan());
                    logger.info(
                        "  - "
                            + schematic.name()
                            + " ("
                            + schematic.width()
                            + "x"
                            + schematic.height()
                            + "x"
                            + schematic.length()
                            + ", "
                            + schematic.nonAirBlocks()
                            + " blocks, weight="
                            + weight
                            + ")"
                    );
                } catch (IOException ex) {
                    logger.log(Level.WARNING, "Skipping invalid island schematic " + file.getFileName(), ex);
                }
            }
        }

        double weightSum = 0.0;
        for (WeightedSchematic entry : loaded) {
            weightSum += entry.weight();
        }

        this.schematics = List.copyOf(loaded);
        this.totalWeight = weightSum;

        // Guarantee every loaded schematic fits strictly inside a single grid cell with 1-block margin.
        int minCellForLargest = maxSpan > 0 ? (maxSpan + 2 + 15) / 16 : 1;
        this.cellChunks = Math.max(this.config.cellSizeChunks(), minCellForLargest);

        logger.info(
            "IslandVoidGenerator loaded "
                + this.schematics.size()
                + " schematic(s) from "
                + islandsDir
                + " (cell="
                + this.cellChunks
                + "x"
                + this.cellChunks
                + " chunks, chance="
                + this.config.spawnChance()
                + ", loot="
                + (this.config.loot().enabled() ? "enabled" : "disabled")
                + ")"
        );
    }

    @Override
    public void generateNoise(WorldInfo world, Random random, int chunkX, int chunkZ, ChunkData data) {
        if (this.config.keepSpawnBedrock() && chunkX == 0 && chunkZ == 0) {
            for (int x = 0; x < 5; x++) {
                for (int z = 0; z < 5; z++) {
                    data.setBlock(x, 64, z, Material.BEDROCK);
                }
            }
        }

        if (this.schematics.isEmpty() || this.totalWeight <= 0.0) {
            return;
        }

        int cellX = Math.floorDiv(chunkX, this.cellChunks);
        int cellZ = Math.floorDiv(chunkZ, this.cellChunks);
        Placement placement = this.placementForCell(world, cellX, cellZ);
        if (placement == null) {
            return;
        }

        int chunkMinX = chunkX * 16;
        int chunkMaxX = chunkMinX + 16;
        int chunkMinZ = chunkZ * 16;
        int chunkMaxZ = chunkMinZ + 16;

        int minX = Math.max(chunkMinX, placement.originX());
        int maxX = Math.min(chunkMaxX, placement.originX() + placement.rotWidth());
        int minZ = Math.max(chunkMinZ, placement.originZ());
        int maxZ = Math.min(chunkMaxZ, placement.originZ() + placement.rotLength());
        if (minX >= maxX || minZ >= maxZ) {
            return;
        }

        IslandSchematic schematic = placement.schematic();
        int worldMinY = world.getMinHeight();
        int worldMaxY = world.getMaxHeight();
        int yStart = Math.max(0, worldMinY - placement.originY());
        int yEnd = Math.min(schematic.height(), worldMaxY - placement.originY());

        for (int wx = minX; wx < maxX; wx++) {
            int localX = wx - chunkMinX;
            int relX = wx - placement.originX();
            for (int wz = minZ; wz < maxZ; wz++) {
                int localZ = wz - chunkMinZ;
                int relZ = wz - placement.originZ();
                int sx = placement.toSchematicX(relX, relZ);
                int sz = placement.toSchematicZ(relX, relZ);

                for (int sy = yStart; sy < yEnd; sy++) {
                    BlockData block = schematic.blockAt(sx, sy, sz, placement.rotation());
                    if (block != null) {
                        data.setBlock(localX, placement.originY() + sy, localZ, block);
                    }
                }
            }
        }
    }

    @Override
    public List<BlockPopulator> getDefaultPopulators(World world) {
        return List.of(new IslandBlockPopulator());
    }

    @Override
    public Location getFixedSpawnLocation(World world, Random random) {
        return new Location(world, 2.5, 65.0, 2.5);
    }

    private Placement placementForCell(WorldInfo world, int cellX, int cellZ) {
        if (this.schematics.isEmpty() || this.totalWeight <= 0.0) {
            return null;
        }

        long seed = mixCellSeed(world.getSeed(), cellX, cellZ);
        Random rng = new Random(seed);
        if (rng.nextDouble() >= this.config.spawnChance()) {
            return null;
        }

        IslandSchematic schematic = this.pickSchematic(rng);
        int rotation = this.config.randomRotation() ? rng.nextInt(4) : 0;
        int rotWidth = (rotation & 1) == 0 ? schematic.width() : schematic.length();
        int rotLength = (rotation & 1) == 0 ? schematic.length() : schematic.width();

        int cellBlocks = this.cellChunks * 16;
        int slackX = Math.max(0, cellBlocks - rotWidth - 2);
        int slackZ = Math.max(0, cellBlocks - rotLength - 2);

        int originX = cellX * cellBlocks + 1 + (slackX > 0 ? rng.nextInt(slackX + 1) : 0);
        int originZ = cellZ * cellBlocks + 1 + (slackZ > 0 ? rng.nextInt(slackZ + 1) : 0);

        // Ensure no corner of the island enters the spawn-safe radius around (0, 0).
        int safeBlocks = this.config.spawnSafeRadiusChunks() * 16;
        if (safeBlocks > 0) {
            int closestX = Math.clamp(0, originX, originX + rotWidth);
            int closestZ = Math.clamp(0, originZ, originZ + rotLength);
            if ((long) closestX * closestX + (long) closestZ * closestZ < (long) safeBlocks * safeBlocks) {
                return null;
            }
        }

        int minY = Math.max(world.getMinHeight(), this.config.minY());
        int maxY = Math.min(world.getMaxHeight() - schematic.height(), this.config.maxY());
        if (maxY < minY) {
            maxY = minY;
        }
        int originY = minY + (maxY > minY ? rng.nextInt(maxY - minY + 1) : 0);

        return new Placement(schematic, originX, originY, originZ, rotation, rotWidth, rotLength);
    }

    private IslandSchematic pickSchematic(Random rng) {
        double target = rng.nextDouble() * this.totalWeight;
        double running = 0.0;
        for (WeightedSchematic entry : this.schematics) {
            running += entry.weight();
            if (target < running) {
                return entry.schematic();
            }
        }
        return this.schematics.getLast().schematic();
    }

    private static long mixCellSeed(long worldSeed, int cellX, int cellZ) {
        long h = worldSeed;
        h ^= cellX * 0x9E3779B97F4A7C15L;
        h = Long.rotateLeft(h, 27) * 0xBF58476D1CE4E5B9L;
        h ^= cellZ * 0x94D049BB133111EBL;
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        return h ^ (h >>> 31);
    }

    private record WeightedSchematic(IslandSchematic schematic, double weight) {
    }

    private record Placement(
        IslandSchematic schematic,
        int originX,
        int originY,
        int originZ,
        int rotation,
        int rotWidth,
        int rotLength
    ) {
        // Maps rotated island-relative (rx, rz) -> original schematic (sx, sz)
        int toSchematicX(int rx, int rz) {
            return switch (this.rotation) {
                case 1 -> rz;
                case 2 -> this.schematic.width() - 1 - rx;
                case 3 -> this.schematic.width() - 1 - rz;
                default -> rx;
            };
        }

        int toSchematicZ(int rx, int rz) {
            return switch (this.rotation) {
                case 1 -> this.schematic.length() - 1 - rx;
                case 2 -> this.schematic.length() - 1 - rz;
                case 3 -> rx;
                default -> rz;
            };
        }

        // Maps original schematic (sx, sz) -> rotated island-relative (rx, rz)
        int fromSchematicX(int sx, int sz) {
            return switch (this.rotation) {
                case 1 -> this.schematic.length() - 1 - sz;
                case 2 -> this.schematic.width() - 1 - sx;
                case 3 -> sz;
                default -> sx;
            };
        }

        int fromSchematicZ(int sx, int sz) {
            return switch (this.rotation) {
                case 1 -> sx;
                case 2 -> this.schematic.length() - 1 - sz;
                case 3 -> this.schematic.width() - 1 - sx;
                default -> sz;
            };
        }
    }

    private final class IslandBlockPopulator extends BlockPopulator {
        @Override
        public void populate(WorldInfo world, Random random, int chunkX, int chunkZ, LimitedRegion region) {
            int cellX = Math.floorDiv(chunkX, IslandVoidGenerator.this.cellChunks);
            int cellZ = Math.floorDiv(chunkZ, IslandVoidGenerator.this.cellChunks);
            Placement placement = IslandVoidGenerator.this.placementForCell(world, cellX, cellZ);
            if (placement == null) {
                return;
            }

            IslandSchematic schematic = placement.schematic();
            IslandLoot loot = IslandVoidGenerator.this.config.loot();

            Map<IslandSchematic.BlockPos, IslandSchematic.TileEntity> teByPos = new HashMap<>();
            for (IslandSchematic.TileEntity te : schematic.blockEntities()) {
                teByPos.put(new IslandSchematic.BlockPos(te.x(), te.y(), te.z()), te);
            }

            Set<IslandSchematic.BlockPos> processedContainers = new HashSet<>();

            // 1. Process all schematic BlockEntities (chests, loot tables, spawners, signs, etc.)
            for (IslandSchematic.TileEntity te : schematic.blockEntities()) {
                int wx = placement.originX() + placement.fromSchematicX(te.x(), te.z());
                int wy = placement.originY() + te.y();
                int wz = placement.originZ() + placement.fromSchematicZ(te.x(), te.z());

                // Only populate tile entities owned by THIS chunk so multi-chunk islands never duplicate work.
                if ((wx >> 4) != chunkX || (wz >> 4) != chunkZ) {
                    continue;
                }
                if (!region.isInRegion(wx, wy, wz)) {
                    continue;
                }

                BlockState state = region.getBlockState(wx, wy, wz);
                boolean modified = false;

                if (state instanceof Container container && loot.isEligibleContainer(state.getType())) {
                    processedContainers.add(new IslandSchematic.BlockPos(te.x(), te.y(), te.z()));
                    modified |= populateContainer(container, te.data(), loot, world.getSeed(), wx, wy, wz);
                } else {
                    if (state instanceof Lootable lootable) {
                        modified |= applyLootTable(lootable, te.data());
                    }
                    if (state instanceof Container container) {
                        modified |= applyContainerItems(container, te.data());
                    }
                }

                if (state instanceof CreatureSpawner spawner) {
                    modified |= applySpawner(spawner, te.data());
                }
                if (state instanceof Sign sign) {
                    modified |= applySign(sign, te.data());
                }

                if (modified) {
                    region.setBlockState(wx, wy, wz, state);
                }
            }

            // 2. Also catch any empty chest/barrel blocks that the schematic exporter omitted from BlockEntities.
            if (loot.enabled()) {
                for (IslandSchematic.BlockPos pos : schematic.containerBlocks()) {
                    if (processedContainers.contains(pos) || teByPos.containsKey(pos)) {
                        continue;
                    }
                    int wx = placement.originX() + placement.fromSchematicX(pos.x(), pos.z());
                    int wy = placement.originY() + pos.y();
                    int wz = placement.originZ() + placement.fromSchematicZ(pos.x(), pos.z());

                    if ((wx >> 4) != chunkX || (wz >> 4) != chunkZ) {
                        continue;
                    }
                    if (!region.isInRegion(wx, wy, wz)) {
                        continue;
                    }

                    BlockState state = region.getBlockState(wx, wy, wz);
                    if (state instanceof Container container && loot.isEligibleContainer(state.getType())) {
                        if (loot.populateChest(container, world.getSeed(), wx, wy, wz, null)) {
                            region.setBlockState(wx, wy, wz, state);
                        }
                    }
                }
            }
        }

        private static boolean populateContainer(
            Container container,
            Map<String, Object> data,
            IslandLoot loot,
            long worldSeed,
            int wx,
            int wy,
            int wz
        ) {
            Component customName = parseComponent(data.get("CustomName"));
            IslandLoot.Tier pinnedTier = loot.matchTierByName(customName);

            // If the chest was renamed in the schematic to a tier name (e.g. "Legendary", "Epic", "Basic"),
            // always generate that exact tier.
            if (pinnedTier != null) {
                return loot.populateChest(container, worldSeed, wx, wy, wz, pinnedTier);
            }

            boolean hasSchematicLootTable = data.get("LootTable") instanceof String s && !s.isEmpty();
            List<Object> schematicItems = IslandSchematic.asList(data.get("Items"));
            boolean hasSchematicItems = schematicItems != null && !schematicItems.isEmpty();

            // Fill with random tiered loot if configured to replace all chests, or if the schematic chest is empty.
            if (loot.replaceExistingItems() || (!hasSchematicItems && !hasSchematicLootTable)) {
                return loot.populateChest(container, worldSeed, wx, wy, wz, null);
            }

            boolean modified = false;
            if (customName != null) {
                container.customName(customName);
                modified = true;
            }
            if (container instanceof Lootable lootable) {
                modified |= applyLootTable(lootable, data);
            }
            modified |= applyContainerItems(container, data);
            return modified;
        }

        private static boolean applyLootTable(Lootable lootable, Map<String, Object> data) {
            String tableId = IslandSchematic.asString(data.get("LootTable"));
            if (tableId == null || tableId.isEmpty()) {
                return false;
            }
            NamespacedKey key = NamespacedKey.fromString(tableId);
            if (key == null) {
                return false;
            }
            LootTable table = Bukkit.getLootTable(key);
            if (table == null) {
                return false;
            }
            lootable.setLootTable(table);
            return true;
        }

        private static boolean applyContainerItems(Container container, Map<String, Object> data) {
            List<Object> items = IslandSchematic.asList(data.get("Items"));
            if (items == null || items.isEmpty()) {
                return false;
            }

            Inventory inv = container.getInventory();
            boolean changed = false;
            for (Object rawItem : items) {
                Map<String, Object> itemTag = IslandSchematic.asCompound(rawItem);
                if (itemTag == null) {
                    continue;
                }
                int slot = IslandSchematic.asInt(itemTag.get("Slot"), -1);
                if (slot < 0 || slot >= inv.getSize()) {
                    continue;
                }
                ItemStack stack = parseItemStack(itemTag);
                if (stack != null) {
                    inv.setItem(slot, stack);
                    changed = true;
                }
            }
            return changed;
        }

        private static ItemStack parseItemStack(Map<String, Object> itemTag) {
            String id = IslandSchematic.asString(itemTag.get("id"));
            if (id == null || id.isEmpty()) {
                return null;
            }
            int count = IslandSchematic.asInt(itemTag.get("count"), IslandSchematic.asInt(itemTag.get("Count"), 1));
            if (count <= 0) {
                return null;
            }

            Material material = Material.matchMaterial(id);
            if (material == null || !material.isItem()) {
                return null;
            }

            ItemStack stack = new ItemStack(material, count);

            // Restore custom display name from 1.20.5+ 'components' or legacy 'tag.display'
            Map<String, Object> components = IslandSchematic.asCompound(itemTag.get("components"));
            Object rawName = components != null ? components.get("minecraft:custom_name") : null;
            if (rawName == null) {
                Map<String, Object> legacyTag = IslandSchematic.asCompound(itemTag.get("tag"));
                Map<String, Object> display = legacyTag != null ? IslandSchematic.asCompound(legacyTag.get("display")) : null;
                rawName = display != null ? display.get("Name") : null;
            }
            Component nameComp = parseComponent(rawName);
            if (nameComp != null) {
                ItemMeta meta = stack.getItemMeta();
                if (meta != null) {
                    meta.displayName(nameComp);
                    stack.setItemMeta(meta);
                }
            }
            return stack;
        }

        private static boolean applySpawner(CreatureSpawner spawner, Map<String, Object> data) {
            boolean changed = false;
            Map<String, Object> spawnData = IslandSchematic.asCompound(data.get("SpawnData"));
            if (spawnData != null) {
                Map<String, Object> entity = IslandSchematic.asCompound(spawnData.get("entity"));
                String entityId = entity != null
                    ? IslandSchematic.asString(entity.get("id"))
                    : IslandSchematic.asString(spawnData.get("id"));
                if (entityId != null) {
                    NamespacedKey key = NamespacedKey.fromString(entityId);
                    EntityType type = key != null ? Registry.ENTITY_TYPE.get(key) : null;
                    if (type != null) {
                        spawner.setSpawnedType(type);
                        changed = true;
                    }
                }
            }

            if (data.containsKey("Delay")) {
                spawner.setDelay(IslandSchematic.asInt(data.get("Delay"), spawner.getDelay()));
                changed = true;
            }
            if (data.containsKey("MinSpawnDelay")) {
                spawner.setMinSpawnDelay(IslandSchematic.asInt(data.get("MinSpawnDelay"), spawner.getMinSpawnDelay()));
                changed = true;
            }
            if (data.containsKey("MaxSpawnDelay")) {
                spawner.setMaxSpawnDelay(IslandSchematic.asInt(data.get("MaxSpawnDelay"), spawner.getMaxSpawnDelay()));
                changed = true;
            }
            if (data.containsKey("SpawnCount")) {
                spawner.setSpawnCount(IslandSchematic.asInt(data.get("SpawnCount"), spawner.getSpawnCount()));
                changed = true;
            }
            if (data.containsKey("MaxNearbyEntities")) {
                spawner.setMaxNearbyEntities(
                    IslandSchematic.asInt(data.get("MaxNearbyEntities"), spawner.getMaxNearbyEntities())
                );
                changed = true;
            }
            if (data.containsKey("RequiredPlayerRange")) {
                spawner.setRequiredPlayerRange(
                    IslandSchematic.asInt(data.get("RequiredPlayerRange"), spawner.getRequiredPlayerRange())
                );
                changed = true;
            }
            if (data.containsKey("SpawnRange")) {
                spawner.setSpawnRange(IslandSchematic.asInt(data.get("SpawnRange"), spawner.getSpawnRange()));
                changed = true;
            }
            return changed;
        }

        private static boolean applySign(Sign sign, Map<String, Object> data) {
            boolean changed = false;
            changed |= applySignSide(sign.getSide(Side.FRONT), IslandSchematic.asCompound(data.get("front_text")));
            changed |= applySignSide(sign.getSide(Side.BACK), IslandSchematic.asCompound(data.get("back_text")));

            // Legacy pre-1.20 Text1..Text4 fallback
            if (!changed) {
                SignSide front = sign.getSide(Side.FRONT);
                for (int i = 0; i < 4; i++) {
                    Component line = parseComponent(data.get("Text" + (i + 1)));
                    if (line != null) {
                        front.line(i, line);
                        changed = true;
                    }
                }
            }
            return changed;
        }

        private static boolean applySignSide(SignSide side, Map<String, Object> textTag) {
            if (textTag == null) {
                return false;
            }
            boolean changed = false;
            List<Object> messages = IslandSchematic.asList(textTag.get("messages"));
            if (messages != null) {
                for (int i = 0; i < Math.min(4, messages.size()); i++) {
                    Component line = parseComponent(messages.get(i));
                    if (line != null) {
                        side.line(i, line);
                        changed = true;
                    }
                }
            }
            if (textTag.containsKey("has_glowing_text")) {
                side.setGlowingText(IslandSchematic.asBoolean(textTag.get("has_glowing_text"), false));
                changed = true;
            }
            String colorName = IslandSchematic.asString(textTag.get("color"));
            if (colorName != null) {
                try {
                    side.setColor(DyeColor.valueOf(colorName.toUpperCase(Locale.ROOT)));
                    changed = true;
                } catch (IllegalArgumentException ignored) {
                }
            }
            return changed;
        }

        private static Component parseComponent(Object raw) {
            if (raw == null) {
                return null;
            }
            if (raw instanceof String s) {
                String trimmed = s.trim();
                if (trimmed.startsWith("{") || trimmed.startsWith("[") || (trimmed.startsWith("\"") && trimmed.endsWith("\""))) {
                    try {
                        return GsonComponentSerializer.gson().deserialize(trimmed);
                    } catch (RuntimeException ignored) {
                    }
                }
                return Component.text(s);
            }
            Map<String, Object> compound = IslandSchematic.asCompound(raw);
            if (compound != null) {
                StringBuilder out = new StringBuilder();
                extractNbtText(compound, out);
                return Component.text(out.toString());
            }
            return null;
        }

        private static void extractNbtText(Object node, StringBuilder out) {
            if (node instanceof String s) {
                out.append(s);
                return;
            }
            Map<String, Object> map = IslandSchematic.asCompound(node);
            if (map != null) {
                String text = IslandSchematic.asString(map.get("text"));
                if (text != null) {
                    out.append(text);
                }
                List<Object> extra = IslandSchematic.asList(map.get("extra"));
                if (extra != null) {
                    for (Object child : extra) {
                        extractNbtText(child, out);
                    }
                }
            }
        }
    }
}
