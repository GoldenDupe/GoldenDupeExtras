package xyz.goldendupe.gd_extras.customitems.enchants.weapon.sword;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.AttackRange;
import io.papermc.paper.event.player.PlayerInventorySlotChangeEvent;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import xyz.goldendupe.gd_extras.customitems.CustomEnchantmentDefinition;
import xyz.goldendupe.gd_extras.customitems.enchants.EnchantmentHelper;

public class ReachEnchantment extends CustomEnchantmentDefinition implements Listener {
    public ReachEnchantment() {
        super(Key.key("goldendupe:reach"),
                Component.text("Reach", NamedTextColor.YELLOW), 2,
                1,
                4,
                null,
                null,
                new EquipmentSlotGroup[]{EquipmentSlotGroup.MAINHAND},
                EnchantmentHelper.SWORDS,
                EnchantmentHelper.SWORDS,
                null);
    }

    @Override
    public void init() {
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerSwapHandItems(EntityPickupItemEvent event) {
        if (!isPresent(event.getItem().getItemStack())) {
            return;
        }


        event.getItem().setItemStack(update(event.getItem().getItemStack()));
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventorySlotChange(PlayerInventorySlotChangeEvent event) {

        for (ItemStack itemStack : event.getPlayer().getInventory()) {
            if (itemStack == null) {
                continue;
            }
            update(itemStack);
        }


        update(event.getNewItemStack());
    }

    private ItemStack update(ItemStack itemStack) {
        if (itemStack == null) {
            return null;
        }

        if (!itemStack.containsEnchantment(asBukkitEnchantment())) {
            return itemStack;
        }

        Material material = itemStack.getType();
        AttackRange defaultRange = material.getDefaultData(DataComponentTypes.ATTACK_RANGE);

        if (defaultRange == null) {
            return itemStack;
        }

        int level = itemStack.getEnchantmentLevel(asBukkitEnchantment());
        float reach = (0.75f * level);

        AttackRange newRange = AttackRange
                .attackRange()
                        .hitboxMargin(defaultRange.hitboxMargin())
                                .maxCreativeReach(defaultRange.maxCreativeReach())
                                        .minCreativeReach(defaultRange.minCreativeReach())
                                                .mobFactor(defaultRange.mobFactor())
                                                        .hitboxMargin(defaultRange.hitboxMargin())
                                                                .minReach(defaultRange.minReach())
                                                                        .maxReach(
                                                                                defaultRange.maxReach()+reach
                                                                        ).build();


        itemStack.setData(DataComponentTypes.ATTACK_RANGE, newRange);

        return itemStack;
    }

    @Override
    public boolean isPresent(Player player) {
        return isPresent(player.getEquipment().getItemInMainHand());
    }

    public boolean isPresent(ItemStack itemStack) {
        if (itemStack == null) {
            return false;
        }
        return itemStack.containsEnchantment(asBukkitEnchantment());
    }
}