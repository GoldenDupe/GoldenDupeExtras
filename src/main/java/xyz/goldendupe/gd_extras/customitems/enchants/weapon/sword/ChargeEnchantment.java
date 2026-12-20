package xyz.goldendupe.gd_extras.customitems.enchants.weapon.sword;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.UseCooldown;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import xyz.goldendupe.gd_extras.customitems.CustomEnchantmentDefinition;
import xyz.goldendupe.gd_extras.customitems.enchants.EnchantmentHelper;

public class ChargeEnchantment extends CustomEnchantmentDefinition implements Listener {
    private final NamespacedKey KEY = new NamespacedKey("goldendupe", "last_charge");
    private final float cooldown = 1.5f;

    public ChargeEnchantment() {
        super(Key.key("goldendupe:charge"),
                Component.text("Charge", NamedTextColor.YELLOW), 2,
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

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        if (!event.getAction().isRightClick())
            return;

        if (!isPresent(event.getPlayer())) {
            return;
        }

        ItemStack itemStack = event.getPlayer().getInventory().getItemInMainHand();
        if (itemStack.getType().isAir()) {
            return;
        }

        updateItem(itemStack);

        if (event.getPlayer().hasCooldown(itemStack)) return;


        Vector launch = event.getPlayer().getLocation().getDirection().normalize().multiply(1.26);
        launch.setY(launch.getY() + 0.1);
        event.getPlayer().setVelocity(launch);

        event.getPlayer().setCooldown(itemStack, (int) (cooldown * 20) - (10 * (Math.min(0, getLevel(event.getPlayer()) - 1))));
    }

    private void updateItem(ItemStack itemStack) {
        if (itemStack.hasData(DataComponentTypes.USE_COOLDOWN)) {
            return;
        }
        itemStack.setData(DataComponentTypes.USE_COOLDOWN, UseCooldown.useCooldown(cooldown)
                .cooldownGroup(KEY)
                .build());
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