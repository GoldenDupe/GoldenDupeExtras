package xyz.goldendupe.gd_extras.listeners;

import me.antritus.materialism.api.event.BanknoteCreateEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import xyz.goldendupe.gd_extras.DataFlags;

public class BanknodeListener implements Listener {
    @EventHandler(ignoreCancelled = true)
    public void onBanknoteCreate(BanknoteCreateEvent event) {
        event.editPersistentDataContainer(pdc->{
            pdc.set(DataFlags.UNDUPABLE_PDC_KEY, true);
        });
    }
}
