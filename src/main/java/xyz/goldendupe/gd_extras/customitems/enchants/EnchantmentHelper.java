package xyz.goldendupe.gd_extras.customitems.enchants;

import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.keys.ItemTypeKeys;
import org.bukkit.inventory.ItemType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EnchantmentHelper {
    public static final TypedKey<ItemType>[] HELMETS = new TypedKey[]{
        ItemTypeKeys.TURTLE_HELMET,
                ItemTypeKeys.CHAINMAIL_HELMET,
                ItemTypeKeys.COPPER_HELMET,
                ItemTypeKeys.DIAMOND_HELMET,
                ItemTypeKeys.GOLDEN_HELMET,
                ItemTypeKeys.IRON_HELMET,
                ItemTypeKeys.NETHERITE_HELMET,
                ItemTypeKeys.LEATHER_HELMET

    };
    public static final TypedKey<ItemType>[] CHESTPLATES = new TypedKey[]{
            ItemTypeKeys.CHAINMAIL_CHESTPLATE,
            ItemTypeKeys.COPPER_CHESTPLATE,
            ItemTypeKeys.DIAMOND_CHESTPLATE,
            ItemTypeKeys.GOLDEN_CHESTPLATE,
            ItemTypeKeys.IRON_CHESTPLATE,
            ItemTypeKeys.NETHERITE_CHESTPLATE,
            ItemTypeKeys.LEATHER_CHESTPLATE

    };
    public static final TypedKey<ItemType>[] LEGGINGS = new TypedKey[]{
            ItemTypeKeys.CHAINMAIL_LEGGINGS,
            ItemTypeKeys.COPPER_LEGGINGS,
            ItemTypeKeys.DIAMOND_LEGGINGS,
            ItemTypeKeys.GOLDEN_LEGGINGS,
            ItemTypeKeys.IRON_LEGGINGS,
            ItemTypeKeys.NETHERITE_LEGGINGS,
            ItemTypeKeys.LEATHER_LEGGINGS

    };
    public static final TypedKey<ItemType>[] BOOTS = new TypedKey[]{
            ItemTypeKeys.CHAINMAIL_BOOTS,
            ItemTypeKeys.COPPER_BOOTS,
            ItemTypeKeys.DIAMOND_BOOTS,
            ItemTypeKeys.GOLDEN_BOOTS,
            ItemTypeKeys.IRON_BOOTS,
            ItemTypeKeys.NETHERITE_BOOTS,
            ItemTypeKeys.LEATHER_BOOTS

    };

    public static final TypedKey<ItemType>[] SWORDS = new TypedKey[]{
            ItemTypeKeys.COPPER_SWORD,
            ItemTypeKeys.STONE_SWORD,
            ItemTypeKeys.WOODEN_SWORD,
            ItemTypeKeys.IRON_SWORD,
            ItemTypeKeys.DIAMOND_SWORD,
            ItemTypeKeys.GOLDEN_SWORD,
            ItemTypeKeys.NETHERITE_SWORD,
    };
    public static final TypedKey<ItemType>[] AXES = new TypedKey[]{
            ItemTypeKeys.COPPER_AXE,
            ItemTypeKeys.STONE_AXE,
            ItemTypeKeys.WOODEN_AXE,
            ItemTypeKeys.IRON_AXE,
            ItemTypeKeys.DIAMOND_AXE,
            ItemTypeKeys.GOLDEN_AXE,
            ItemTypeKeys.NETHERITE_AXE,
    };


    public static TypedKey<ItemType>[] ARMOR_ELYTRA() {
        List<TypedKey<ItemType>> itemTypeKeys = new ArrayList<>();
        itemTypeKeys.addAll(Arrays.asList(HELMETS));
        itemTypeKeys.addAll(Arrays.asList(CHESTPLATES));
        itemTypeKeys.addAll(Arrays.asList(LEGGINGS));
        itemTypeKeys.addAll(Arrays.asList(BOOTS));
        itemTypeKeys.add(ItemTypeKeys.ELYTRA);
        return itemTypeKeys.stream().toArray(TypedKey[]::new);
    }

    public static TypedKey<ItemType>[] ARMOR() {
        List<TypedKey<ItemType>> itemTypeKeys = new ArrayList<>();
        itemTypeKeys.addAll(Arrays.asList(HELMETS));
        itemTypeKeys.addAll(Arrays.asList(CHESTPLATES));
        itemTypeKeys.addAll(Arrays.asList(LEGGINGS));
        itemTypeKeys.addAll(Arrays.asList(BOOTS));
        return itemTypeKeys.stream().toArray(TypedKey[]::new);
    }
}
