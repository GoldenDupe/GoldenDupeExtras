package xyz.goldendupe.gd_extras.listeners;

import me.antritus.materialism.api.Cause;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import xyz.goldendupe.gd_extras.GoldenDupe;

@Deprecated(forRemoval = true)
public class TempKillEconomyListener implements GDListener, Listener {
    private final GoldenDupe goldenDupe;

    public TempKillEconomyListener(GoldenDupe goldenDupe) {
        this.goldenDupe = goldenDupe;
    }

    @Override
    public GoldenDupe goldenDupe() {
        return goldenDupe;
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityDeath(PlayerDeathEvent event) {
        if (event.getDamageSource().getCausingEntity() != null){
            Entity entity = event.getDamageSource().getCausingEntity();
            if (entity instanceof Player player) {
                Player victim = event.getPlayer();
                double amount = GoldenDupe.RANDOM.nextDouble(10, 20);
                goldenDupe.economy().deposit(
                        player,
                        amount,
                        new Cause.CauseImpl(
                                "kill_reward",
                                true,
                                false,
                                "goldendupe-extras",
                                false,
                                false,
                                null,
                                "Victim: "+ victim.getUniqueId() + " ("+victim.getName()+") Attacker: "+ player.getUniqueId() + " ("+player.getName()+")"
                        )
                );
            }
        }
    }

}
