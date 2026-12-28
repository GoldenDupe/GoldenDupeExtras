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
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.incendo.cloud.key.CloudKey;
import xyz.goldendupe.gd_extras.customitems.CustomEnchantmentDefinition;
import xyz.goldendupe.gd_extras.customitems.enchants.EnchantmentHelper;

public class SoulWeightEnchantment extends CustomEnchantmentDefinition implements Listener {
    public SoulWeightEnchantment() {
        super(Key.key("goldendupe:soul_weight"),
                Component.text("Soul Weight", NamedTextColor.YELLOW), 2,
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
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)){
            return;
        }

        ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (!itemStack.containsEnchantment(this.asBukkitEnchantment())){
            return;
        }

        int levels = player.getLevel();
        double damageAddon = (Math.min(levels, 275))*0.01;
        event.setDamage(damageAddon+event.getDamage());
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