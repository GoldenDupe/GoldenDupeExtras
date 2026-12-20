package xyz.goldendupe.gd_extras.customitems.enchants.armor;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import xyz.goldendupe.gd_extras.customitems.CustomEnchantmentDefinition;
import xyz.goldendupe.gd_extras.customitems.enchants.EnchantmentHelper;

public class LastStandEnchantment extends CustomEnchantmentDefinition implements Listener {
    public LastStandEnchantment() {
        super(Key.key("goldendupe:last_stand"),
                Component.text("Last stand"), 1,
                1,
                4,
                null,
                null,
                new EquipmentSlotGroup[]{EquipmentSlotGroup.ARMOR},
                EnchantmentHelper.ARMOR(),
                EnchantmentHelper.ARMOR(),
                null);
    }

    @Override
    public void init() {
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getPlayer();
        if (!isPresent(player)) {
            return;
        }

        player.getLocation().createExplosion(player, 4.0f, false, false);
    }

    @Override
    public boolean isPresent(Player player) {
        return
                hasEnchant(player.getInventory().getHelmet()) ||
                        hasEnchant(player.getInventory().getChestplate()) ||
                        hasEnchant(player.getInventory().getLeggings()) ||
                        hasEnchant(player.getInventory().getBoots())
                ;
    }

    private boolean hasEnchant(ItemStack itemStack) {
        if (itemStack == null) {
            return false;
        }
        return itemStack.containsEnchantment(asBukkitEnchantment());
    }

    @EventHandler(ignoreCancelled = true)
    public void onProjectileHit(ProjectileHitEvent event) {
    }
}