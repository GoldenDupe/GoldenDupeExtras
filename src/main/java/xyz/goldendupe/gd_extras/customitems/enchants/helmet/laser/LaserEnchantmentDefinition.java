package xyz.goldendupe.gd_extras.customitems.enchants.helmet.laser;

import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemType;
import xyz.goldendupe.gd_extras.customitems.CustomEnchantmentDefinition;

public abstract class LaserEnchantmentDefinition extends CustomEnchantmentDefinition {
    public LaserEnchantmentDefinition(Key key, Component displayName, int maxLevel, int weight, int anvilCost, EnchantmentRegistryEntry.EnchantmentCost minimumCost, EnchantmentRegistryEntry.EnchantmentCost maximumCost, EquipmentSlotGroup[] activeSlots, TypedKey<ItemType>[] supportedItems, TypedKey<ItemType>[] primaryItems, TypedKey<Enchantment>[] exclusiveWith) {
        super(key, displayName, maxLevel, weight, anvilCost, minimumCost, maximumCost, activeSlots, supportedItems, primaryItems, exclusiveWith);
    }

    public LaserEnchantmentDefinition(Key key, Component displayName, int maxLevel, int weight, int anvilCost, EnchantmentRegistryEntry.EnchantmentCost minimumCost, EnchantmentRegistryEntry.EnchantmentCost maximumCost, EquipmentSlotGroup[] activeSlots, ItemType.Typed<?>[] supportedItems, ItemType.Typed<?>[] primaryItems, TypedKey<Enchantment>[] exclusiveWith) {
        super(key, displayName, maxLevel, weight, anvilCost, minimumCost, maximumCost, activeSlots, supportedItems, primaryItems, exclusiveWith);
    }

    public abstract Lasers.LaserProfile getProfile(Player player);
}
