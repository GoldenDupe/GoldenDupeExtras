package xyz.goldendupe.gd_extras.customitems.enchants.weapon.sword;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.BlocksAttacks;
import io.papermc.paper.datacomponent.item.blocksattacks.DamageReduction;
import io.papermc.paper.datacomponent.item.blocksattacks.ItemDamageFunction;
import io.papermc.paper.event.player.PlayerInventorySlotChangeEvent;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import xyz.goldendupe.gd_extras.customitems.CustomEnchantmentDefinition;
import xyz.goldendupe.gd_extras.customitems.enchants.EnchantmentHelper;

public class LegacyEnchantment extends CustomEnchantmentDefinition implements Listener {
    public LegacyEnchantment() {
        super(Key.key("goldendupe:legacy"),
                Component.text("Legacy", NamedTextColor.YELLOW), 2,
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

        if (!itemStack.containsEnchantment(asBukkitEnchantment())){
            return itemStack;
        }

        int level = itemStack.getEnchantmentLevel(asBukkitEnchantment());
        float damageReduction = 1.5f * level;

        BlocksAttacks.Builder blocksAttacks = BlocksAttacks.blocksAttacks()
                .addDamageReduction(DamageReduction.damageReduction()
                        .base(damageReduction)
                        .build())
                .blockSound(Registry.SOUNDS.getKey(Sound.BLOCK_CHAIN_BREAK))
                .blockDelaySeconds(1.f)
                .itemDamage(ItemDamageFunction.itemDamageFunction()
                        .threshold(5)
                        .base(1)
                        .factor(0.2f)
                        .build())

                ;

        itemStack.setData(DataComponentTypes.BLOCKS_ATTACKS, blocksAttacks);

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