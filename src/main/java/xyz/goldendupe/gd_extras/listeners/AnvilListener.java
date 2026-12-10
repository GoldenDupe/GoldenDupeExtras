package xyz.goldendupe.gd_extras.listeners;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;
import xyz.goldendupe.gd_extras.DataFlags;
import xyz.goldendupe.gd_extras.GoldenDupe;

public class AnvilListener implements GDListener, Listener {
    private final GoldenDupe goldenDupe;

    public AnvilListener(GoldenDupe goldenDupe) {
        this.goldenDupe = goldenDupe;
    }

    @Override
    public GoldenDupe goldenDupe() {
        return goldenDupe;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        AnvilInventory inventory = event.getInventory();

        if (inventory.getSecondItem() == null) {
            return;
        }
        if (inventory.getSecondItem().getType() == Material.ENCHANTED_BOOK) {
            ItemStack itemStack = inventory.getSecondItem();
            if (itemStack.getPersistentDataContainer().has(DataFlags.UNDUPABLE_AFTER_APPLYING_ENCHANTMENT_PDC_KEY)) {
                ItemStack result = inventory.getResult();

                if (result == null) {
                    return;
                }

                result.editPersistentDataContainer(pdc->{
                    pdc.set(DataFlags.UNDUPABLE_PDC_KEY,  true);
                });

                event.setResult(result);
            }
        }
    }
}
