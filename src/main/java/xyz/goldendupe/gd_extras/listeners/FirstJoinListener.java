package xyz.goldendupe.gd_extras.listeners;

import bet.astral.fluffy.api.events.PlayerFirstJoinEvent;
import me.antritus.materialism.api.Economy;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import xyz.goldendupe.gd_extras.GoldenDupe;
import xyz.goldendupe.gd_extras.economy.Causes;

@IgnoreMeListenerSearcher
public class FirstJoinListener implements GDListener, Listener {
    private final GoldenDupe goldenDupe;

    public FirstJoinListener(GoldenDupe goldenDupe) {
        this.goldenDupe = goldenDupe;
    }

    @Override
    public GoldenDupe goldenDupe() {
        return goldenDupe;
    }

    @EventHandler(ignoreCancelled = true)
    public void firstJoinEvent(PlayerFirstJoinEvent event) {
        Player player = event.getPlayer();
        Economy economy = goldenDupe.economy();
        economy.deposit(player, 200, Causes.firstJoin());
    }
}
