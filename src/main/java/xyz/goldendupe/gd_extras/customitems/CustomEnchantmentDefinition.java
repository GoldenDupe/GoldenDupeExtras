package xyz.goldendupe.gd_extras.customitems;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemEnchantments;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry;
import io.papermc.paper.registry.event.RegistryEvents;
import io.papermc.paper.registry.keys.EnchantmentKeys;
import io.papermc.paper.registry.set.RegistryKeySet;
import io.papermc.paper.registry.set.RegistrySet;
import lombok.Getter;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;

import java.util.*;

public abstract class CustomEnchantmentDefinition implements Listener {
    public static final Key KEY_BOOK = Key.key("goldendupe:ce_book");
    private static final Set<CustomEnchantmentDefinition> CUSTOM_ENCHANTMENT_DEFINITIONS = new HashSet<>();

    @Getter
    private final Key key;
    @Getter
    private final Component displayName;
    @Getter
    private final int maxLevel;
    private final int weight;
    private final int anvilCost;
    private final EnchantmentRegistryEntry.EnchantmentCost minimumCost;
    private final EnchantmentRegistryEntry.EnchantmentCost maximumCost;
    private final EquipmentSlotGroup[] activeSlots;
    private final RegistryKeySet<ItemType> supportedItems;
    private final RegistryKeySet<ItemType> primaryItems;
    private final RegistryKeySet<Enchantment> exclusiveWith;

    public CustomEnchantmentDefinition(
            Key key,
            Component displayName,
            int maxLevel,
            int weight,
            int anvilCost,
            EnchantmentRegistryEntry.EnchantmentCost minimumCost,
            EnchantmentRegistryEntry.EnchantmentCost maximumCost,
            EquipmentSlotGroup[] activeSlots,
            TypedKey<ItemType>[] supportedItems,
            TypedKey<ItemType>[] primaryItems,
            TypedKey<Enchantment>[] exclusiveWith
    ) {
        this.key = key;
        this.displayName = displayName;
        this.maxLevel = maxLevel;
        this.weight = weight;
        this.anvilCost = anvilCost;
        this.minimumCost = minimumCost;
        this.maximumCost = maximumCost;
        this.activeSlots = activeSlots;
        this.supportedItems = RegistrySet.keySet(RegistryKey.ITEM, (supportedItems != null ? supportedItems : new TypedKey[]{}));
        this.primaryItems = RegistrySet.keySet(RegistryKey.ITEM, (primaryItems != null ? primaryItems : new TypedKey[]{}));
        this.exclusiveWith = RegistrySet.keySet(RegistryKey.ENCHANTMENT, (exclusiveWith != null ? exclusiveWith : new TypedKey[]{}));
    }

    public CustomEnchantmentDefinition(
            Key key,
            Component displayName,
            int maxLevel,
            int weight,
            int anvilCost,
            EnchantmentRegistryEntry.EnchantmentCost minimumCost,
            EnchantmentRegistryEntry.EnchantmentCost maximumCost,
            EquipmentSlotGroup[] activeSlots,
            ItemType.Typed<?>[] supportedItems,
            ItemType.Typed<?>[] primaryItems,
            TypedKey<Enchantment>[] exclusiveWith
    ) {
        this(
                key,
                displayName,
                maxLevel,
                weight,
                anvilCost,
                minimumCost,
                maximumCost,
                activeSlots,
                handleItemTypeTyped(supportedItems),
                handleItemTypeTyped(primaryItems),
                exclusiveWith
        );
    }

    private static TypedKey<ItemType>[] handleItemTypeTyped(ItemType.Typed<?>... typedItemsArray) {
        if (true) {
            throw new RuntimeException("THIS CONSTRUCTOR IS NOT WORKING PROPERLY!");
        }
        if (typedItemsArray == null) {
            return new TypedKey[0];
        }
        List<TypedKey<ItemType>> typedKeys = new ArrayList<>();
        for (ItemType.Typed<?> typed : typedItemsArray) {
            typedKeys.add(TypedKey.create(RegistryKey.ITEM, typed.getKey()));
        }

        return typedKeys.toArray(new TypedKey[0]);
    }


    /**
     * Auto-registers this specific enchantment definition into Paper's native server registry.
     */
    public void registerToRegistry(BootstrapContext context) {
        context.getLifecycleManager().registerEventHandler(
                RegistryEvents.ENCHANTMENT.compose().newHandler(event -> {
                    event.registry().register(
                            EnchantmentKeys.create(key),
                            builder -> builder
                                    .description(displayName) // FIXED: Uses dynamic display name now!
                                    .maxLevel(maxLevel)
                                    .anvilCost(anvilCost)
                                    .activeSlots(activeSlots)
                                    .primaryItems(primaryItems)
                                    .minimumCost(minimumCost != null ? minimumCost : EnchantmentRegistryEntry.EnchantmentCost.of(100, 100))
                                    .maximumCost(maximumCost != null ? maximumCost : EnchantmentRegistryEntry.EnchantmentCost.of(100, 100))
                                    .weight(weight)
                                    .supportedItems(supportedItems)
                                    .exclusiveWith(exclusiveWith));
                })
        );
        CUSTOM_ENCHANTMENT_DEFINITIONS.add(this);
    }

    public Enchantment asBukkitEnchantment() {
        return RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT).get(getKey());
    }

    public ItemStack createBook(int level) {
        ItemStack itemStack = new ItemStack(Material.ENCHANTED_BOOK);
        itemStack.setData(DataComponentTypes.STORED_ENCHANTMENTS, ItemEnchantments.itemEnchantments(Map.of(asBukkitEnchantment(), level)));
        return itemStack;
    }

    public boolean isPresent(Player player) {
        return getLevel(player) > 0;
    }
    public int getLevel(Player player) {
        ItemStack helmet = player.getInventory().getHelmet();
        if (helmet == null || helmet.isEmpty()) {
            return 0;
        }
        Enchantment enchantment = asBukkitEnchantment();
        return enchantment != null ? helmet.getEnchantmentLevel(enchantment) : 0;
    }



    public void init(){

    }
}