package xyz.goldendupe.gd_extras.customitems.enchants.weapon.axe;

import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import xyz.goldendupe.gd_extras.customitems.CustomEnchantmentDefinition;
import xyz.goldendupe.gd_extras.customitems.enchants.EnchantmentHelper;

public class KillingBlowEnchantment extends CustomEnchantmentDefinition implements Listener {
    public KillingBlowEnchantment() {
        super(Key.key("goldendupe:killing_blow"),
                Component.text("Killing blow"), 1,
                1,
                4,
                null,
                null,
                new EquipmentSlotGroup[]{EquipmentSlotGroup.MAINHAND},
                EnchantmentHelper.AXES,
                EnchantmentHelper.AXES,
                null);
    }

    @Override
    public void init() {
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof LivingEntity damager) || !(event.getEntity() instanceof LivingEntity victim)) {
            return;
        }
        if (victim.isDead()) { // Possible loop stop?
            return;
        }

        if (!isPresentEntity(damager)) {
            return;
        }

        if (event.getFinalDamage() > victim.getHealth()) {
            return;
        }
        double health = victim.getHealth() - event.getFinalDamage();
        if (health > 1.5) {
            return;
        }

        Location location = damager.getLocation();
        World world = location.getWorld();
//        world.playSound(location, Sound.ITEM_AXE_STRIP, 1.5F, 3f);
        world.playSound(location, Sound.ITEM_AXE_SCRAPE, 1.5F, 3f);
        victim.damage(10, victim);

        ItemStack itemStack = damager.getEquipment().getItemInMainHand();

        int currentDamage = itemStack.getData(DataComponentTypes.DAMAGE);
        int newDamage = currentDamage - 5;

        itemStack.setData(DataComponentTypes.DAMAGE, newDamage);
    }

    @Override
    public boolean isPresent(Player player) {
        return isPresentEntity(player);
    }

    public boolean isPresentEntity(LivingEntity entity) {
        if (entity == null || entity.getEquipment() == null) {
            return false;
        }
        return
                entity.getEquipment().getItemInMainHand().containsEnchantment(asBukkitEnchantment());
    }

}