package xyz.goldendupe.gd_extras.world;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.GZIPInputStream;
import org.bukkit.Bukkit;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.structure.StructureRotation;

/**
 * Pure-Java Sponge Schematic (.schem v2 & v3) loader with lazy, thread-safe BlockData caching
 * and automatic empty-air bounding-box trimming.
 * Works safely during plugin load: STARTUP before WorldEdit is enabled, and on Folia worker threads.
 */
public final class IslandSchematic {
    private static final StructureRotation[] ROTATIONS = {
        StructureRotation.NONE,
        StructureRotation.CLOCKWISE_90,
        StructureRotation.CLOCKWISE_180,
        StructureRotation.COUNTERCLOCKWISE_90
    };

    private final String name;
    private final int width;
    private final int height;
    private final int length;
    private final int nonAirBlocks;
    private final String[] paletteStrings;
    private final int[] blocks; // -1 means air / skip; otherwise index into paletteStrings
    private final List<TileEntity> blockEntities;
    private final List<BlockPos> containerBlocks;
    private final AtomicReference<BlockData[][]> rotatedPaletteCache = new AtomicReference<>();

    private IslandSchematic(
        String name,
        int width,
        int height,
        int length,
        int nonAirBlocks,
        String[] paletteStrings,
        int[] blocks,
        List<TileEntity> blockEntities,
        List<BlockPos> containerBlocks
    ) {
        this.name = name;
        this.width = width;
        this.height = height;
        this.length = length;
        this.nonAirBlocks = nonAirBlocks;
        this.paletteStrings = paletteStrings;
        this.blocks = blocks;
        this.blockEntities = Collections.unmodifiableList(blockEntities);
        this.containerBlocks = Collections.unmodifiableList(containerBlocks);
    }

    public String name() {
        return this.name;
    }

    public int width() {
        return this.width;
    }

    public int height() {
        return this.height;
    }

    public int length() {
        return this.length;
    }

    public int nonAirBlocks() {
        return this.nonAirBlocks;
    }

    public int maxHorizontalSpan() {
        return Math.max(this.width, this.length);
    }

    public List<TileEntity> blockEntities() {
        return this.blockEntities;
    }

    /**
     * Local positions of all chest/barrel container blocks found in the schematic's block grid,
     * ensuring empty chests are always detected even if a schematic exporter omits empty BlockEntities.
     */
    public List<BlockPos> containerBlocks() {
        return this.containerBlocks;
    }

    /**
     * Returns the rotated BlockData at schematic-local (x, y, z), or null for air/empty blocks.
     * rotationStep must be 0 (0°), 1 (90° CW), 2 (180°), or 3 (270° CW).
     */
    public BlockData blockAt(int x, int y, int z, int rotationStep) {
        int paletteIndex = this.blocks[(y * this.length + z) * this.width + x];
        if (paletteIndex < 0) {
            return null;
        }
        return this.resolvedPalette()[rotationStep & 3][paletteIndex];
    }

    private BlockData[][] resolvedPalette() {
        BlockData[][] cached = this.rotatedPaletteCache.get();
        if (cached != null) {
            return cached;
        }

        int size = this.paletteStrings.length;
        BlockData[][] table = new BlockData[4][size];
        for (int i = 0; i < size; i++) {
            String state = this.paletteStrings[i];
            if (state == null || isAirState(state)) {
                continue;
            }
            BlockData base;
            try {
                base = Bukkit.createBlockData(state);
            } catch (IllegalArgumentException ignored) {
                continue;
            }
            table[0][i] = base;
            for (int r = 1; r < 4; r++) {
                BlockData rotated = base.clone();
                rotated.rotate(ROTATIONS[r]);
                table[r][i] = rotated;
            }
        }

        if (this.rotatedPaletteCache.compareAndSet(null, table)) {
            return table;
        }
        return this.rotatedPaletteCache.get();
    }

    private static String baseBlockId(String state) {
        int bracket = state.indexOf('[');
        return bracket >= 0 ? state.substring(0, bracket) : state;
    }

    private static boolean isAirState(String state) {
        String id = baseBlockId(state);
        return id.equals("minecraft:air")
            || id.equals("minecraft:cave_air")
            || id.equals("minecraft:void_air")
            || id.equals("minecraft:structure_void")
            || id.equals("air");
    }

    private static boolean isLootableContainerState(String state) {
        String id = baseBlockId(state);
        return id.equals("minecraft:chest")
            || id.equals("minecraft:trapped_chest")
            || id.equals("minecraft:barrel")
            || id.equals("chest")
            || id.equals("trapped_chest")
            || id.equals("barrel");
    }

    public static IslandSchematic load(Path file) throws IOException {
        Map<String, Object> root = readNbtRoot(file);
        Map<String, Object> schematic = asCompound(root.get("Schematic"));
        if (schematic == null) {
            schematic = root;
        }

        int version = asInt(schematic.get("Version"), 2);
        int rawWidth = asUnsignedShort(schematic.get("Width"));
        int rawHeight = asUnsignedShort(schematic.get("Height"));
        int rawLength = asUnsignedShort(schematic.get("Length"));
        if (rawWidth <= 0 || rawHeight <= 0 || rawLength <= 0) {
            throw new IOException("Invalid schematic dimensions " + rawWidth + "x" + rawHeight + "x" + rawLength);
        }

        Map<String, Object> paletteTag;
        byte[] rawBlockData;
        List<Object> rawBlockEntities;

        if (version >= 3 || schematic.containsKey("Blocks")) {
            Map<String, Object> blocksTag = asCompound(schematic.get("Blocks"));
            if (blocksTag == null) {
                throw new IOException("Sponge v3 schematic is missing 'Blocks' compound");
            }
            paletteTag = asCompound(blocksTag.get("Palette"));
            rawBlockData = asByteArray(blocksTag.get("Data"));
            rawBlockEntities = asList(blocksTag.get("BlockEntities"));
        } else {
            paletteTag = asCompound(schematic.get("Palette"));
            rawBlockData = asByteArray(schematic.get("BlockData"));
            rawBlockEntities = asList(schematic.get("BlockEntities"));
        }

        if (paletteTag == null || rawBlockData == null) {
            throw new IOException("Schematic is missing palette or block data");
        }

        int maxPaletteId = -1;
        for (Object value : paletteTag.values()) {
            maxPaletteId = Math.max(maxPaletteId, asInt(value, -1));
        }
        if (maxPaletteId < 0) {
            throw new IOException("Schematic palette is empty");
        }

        String[] paletteStrings = new String[maxPaletteId + 1];
        boolean[] isContainerPalette = new boolean[maxPaletteId + 1];
        for (Map.Entry<String, Object> entry : paletteTag.entrySet()) {
            int id = asInt(entry.getValue(), -1);
            if (id >= 0 && id < paletteStrings.length) {
                paletteStrings[id] = entry.getKey();
                isContainerPalette[id] = isLootableContainerState(entry.getKey());
            }
        }

        int volume = Math.multiplyExact(Math.multiplyExact(rawWidth, rawHeight), rawLength);
        int[] rawBlocks = decodeVarInts(rawBlockData, volume);

        // Compute tight bounding box of non-air blocks so oversized WorldEdit selections don't inflate cell size.
        int minX = rawWidth, minY = rawHeight, minZ = rawLength;
        int maxX = -1, maxY = -1, maxZ = -1;
        int nonAirCount = 0;

        for (int i = 0; i < rawBlocks.length; i++) {
            int id = rawBlocks[i];
            if (id < 0 || id >= paletteStrings.length || paletteStrings[id] == null || isAirState(paletteStrings[id])) {
                rawBlocks[i] = -1;
                continue;
            }
            int x = i % rawWidth;
            int rem = i / rawWidth;
            int z = rem % rawLength;
            int y = rem / rawLength;
            if (x < minX) minX = x;
            if (x > maxX) maxX = x;
            if (y < minY) minY = y;
            if (y > maxY) maxY = y;
            if (z < minZ) minZ = z;
            if (z > maxZ) maxZ = z;
            nonAirCount++;
        }

        if (nonAirCount == 0) {
            throw new IOException("Schematic contains only air blocks");
        }

        int width = maxX - minX + 1;
        int height = maxY - minY + 1;
        int length = maxZ - minZ + 1;

        int[] trimmedBlocks = new int[width * height * length];
        List<BlockPos> containerBlocks = new ArrayList<>();

        for (int y = 0; y < height; y++) {
            int srcY = y + minY;
            for (int z = 0; z < length; z++) {
                int srcZ = z + minZ;
                int srcRowOffset = (srcY * rawLength + srcZ) * rawWidth + minX;
                int dstRowOffset = (y * length + z) * width;
                for (int x = 0; x < width; x++) {
                    int id = rawBlocks[srcRowOffset + x];
                    trimmedBlocks[dstRowOffset + x] = id;
                    if (id >= 0 && isContainerPalette[id]) {
                        containerBlocks.add(new BlockPos(x, y, z));
                    }
                }
            }
        }

        List<TileEntity> tileEntities = new ArrayList<>();
        if (rawBlockEntities != null) {
            for (Object entry : rawBlockEntities) {
                Map<String, Object> teCompound = asCompound(entry);
                if (teCompound == null) {
                    continue;
                }
                int[] pos = asIntArray(teCompound.get("Pos"));
                if (pos == null || pos.length != 3) {
                    continue;
                }
                int x = pos[0] - minX;
                int y = pos[1] - minY;
                int z = pos[2] - minZ;
                if (x < 0 || x >= width || y < 0 || y >= height || z < 0 || z >= length) {
                    continue;
                }
                String id = asString(teCompound.get("Id"));
                Map<String, Object> data = version >= 3
                    ? asCompound(teCompound.get("Data"))
                    : teCompound;
                if (data == null) {
                    data = Map.of();
                }
                tileEntities.add(new TileEntity(x, y, z, id == null ? "" : id, data));
            }
        }

        return new IslandSchematic(
            file.getFileName().toString(),
            width,
            height,
            length,
            nonAirCount,
            paletteStrings,
            trimmedBlocks,
            tileEntities,
            containerBlocks
        );
    }

    private static int[] decodeVarInts(byte[] raw, int expectedCount) throws IOException {
        int[] out = new int[expectedCount];
        int index = 0;
        int pos = 0;

        while (index < expectedCount && pos < raw.length) {
            int value = 0;
            int shift = 0;
            while (true) {
                if (pos >= raw.length) {
                    throw new IOException("Truncated VarInt block data at index " + index);
                }
                int b = raw[pos++] & 0xFF;
                value |= (b & 0x7F) << shift;
                if ((b & 0x80) == 0) {
                    break;
                }
                shift += 7;
                if (shift > 35) {
                    throw new IOException("Malformed VarInt in schematic block data");
                }
            }
            out[index++] = value;
        }

        if (index != expectedCount) {
            throw new IOException("Expected " + expectedCount + " blocks, decoded " + index);
        }
        return out;
    }

    // -------------------------------------------------------------------------
    // Minimal pure-Java binary NBT reader (supports all 13 standard NBT tags)
    // -------------------------------------------------------------------------

    private static Map<String, Object> readNbtRoot(Path file) throws IOException {
        try (InputStream raw = Files.newInputStream(file);
             BufferedInputStream buffered = new BufferedInputStream(raw)) {
            buffered.mark(2);
            int b1 = buffered.read();
            int b2 = buffered.read();
            buffered.reset();

            InputStream source = (b1 == 0x1F && b2 == 0x8B)
                ? new GZIPInputStream(buffered)
                : buffered;

            try (DataInputStream in = new DataInputStream(source)) {
                int rootType = in.readUnsignedByte();
                if (rootType != 10) {
                    throw new IOException("Expected root TAG_Compound (10), got " + rootType);
                }
                in.readUTF(); // root name
                return readCompound(in);
            }
        }
    }

    private static Map<String, Object> readCompound(DataInputStream in) throws IOException {
        Map<String, Object> map = new LinkedHashMap<>();
        while (true) {
            int tagType = in.readUnsignedByte();
            if (tagType == 0) { // TAG_End
                return map;
            }
            String key = in.readUTF();
            map.put(key, readPayload(in, tagType));
        }
    }

    private static Object readPayload(DataInputStream in, int tagType) throws IOException {
        return switch (tagType) {
            case 1 -> in.readByte();
            case 2 -> in.readShort();
            case 3 -> in.readInt();
            case 4 -> in.readLong();
            case 5 -> in.readFloat();
            case 6 -> in.readDouble();
            case 7 -> {
                int len = in.readInt();
                byte[] bytes = new byte[len];
                in.readFully(bytes);
                yield bytes;
            }
            case 8 -> in.readUTF();
            case 9 -> {
                int elementType = in.readUnsignedByte();
                int len = in.readInt();
                List<Object> list = new ArrayList<>(Math.max(0, len));
                for (int i = 0; i < len; i++) {
                    list.add(readPayload(in, elementType));
                }
                yield list;
            }
            case 10 -> readCompound(in);
            case 11 -> {
                int len = in.readInt();
                int[] ints = new int[len];
                for (int i = 0; i < len; i++) {
                    ints[i] = in.readInt();
                }
                yield ints;
            }
            case 12 -> {
                int len = in.readInt();
                long[] longs = new long[len];
                for (int i = 0; i < len; i++) {
                    longs[i] = in.readLong();
                }
                yield longs;
            }
            default -> throw new IOException("Unsupported NBT tag type: " + tagType);
        };
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> asCompound(Object value) {
        return value instanceof Map<?, ?> map ? (Map<String, Object>) map : null;
    }

    @SuppressWarnings("unchecked")
    public static List<Object> asList(Object value) {
        return value instanceof List<?> list ? (List<Object>) list : null;
    }

    public static byte[] asByteArray(Object value) {
        return value instanceof byte[] bytes ? bytes : null;
    }

    public static int[] asIntArray(Object value) {
        return value instanceof int[] ints ? ints : null;
    }

    public static String asString(Object value) {
        return value instanceof String s ? s : null;
    }

    public static int asInt(Object value, int fallback) {
        return value instanceof Number n ? n.intValue() : fallback;
    }

    public static boolean asBoolean(Object value, boolean fallback) {
        if (value instanceof Number n) {
            return n.intValue() != 0;
        }
        return value instanceof Boolean b ? b : fallback;
    }

    private static int asUnsignedShort(Object value) {
        return value instanceof Number n ? Short.toUnsignedInt(n.shortValue()) : 0;
    }

    public record BlockPos(int x, int y, int z) {
    }

    public record TileEntity(int x, int y, int z, String id, Map<String, Object> data) {
    }
}
