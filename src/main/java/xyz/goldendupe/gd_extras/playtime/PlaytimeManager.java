package xyz.goldendupe.gd_extras.playtime;

import bet.astral.messenger.v2.placeholder.collection.PlaceholderList;
import bet.astral.messenger.v2.translation.TranslationKey;
import me.antritus.materialism.Materialism;
import me.antritus.materialism.api.Cause;
import org.bukkit.Bukkit;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.persistence.PersistentDataContainer;
import xyz.goldendupe.gd_extras.DataFlags;
import xyz.goldendupe.gd_extras.GoldenDupe;
import xyz.goldendupe.gd_extras.messenger.GoldenPlaceholderManager;

import java.math.BigDecimal;

public class PlaytimeManager implements Listener {
    public static final double MONEY_PER_HOUR = 200;
    private static final long TICKS_PER_HOUR = 20L * 60L * 60L; // 72,000 ticks

    private final GoldenDupe plugin;

    public PlaytimeManager(GoldenDupe plugin) {
        this.plugin = plugin;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);

        for (Player player : Bukkit.getOnlinePlayers()) {
            player.getScheduler().run(plugin, _ -> checkAndSchedule(player), null);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        event.getPlayer().getScheduler().runDelayed(plugin, t->checkAndSchedule(event.getPlayer()), null, 10);
    }

    private void checkAndSchedule(Player player) {
        if (!player.isOnline()) {
            return;
        }

        long playtimeTicks = player.getStatistic(Statistic.PLAY_ONE_MINUTE);
        int currentHours = (int) (playtimeTicks / TICKS_PER_HOUR);

        PersistentDataContainer pdc = player.getPersistentDataContainer();
        int lastGranted = pdc.getOrDefault(DataFlags.PLAYTIME_PDC_KEY, 0);
        int hoursToGrant = currentHours - lastGranted;

        if (hoursToGrant > 0) {
            pdc.set(DataFlags.PLAYTIME_PDC_KEY, currentHours);
            grantRewards(player, hoursToGrant, currentHours);
        }

        long ticksUntilNextHour = TICKS_PER_HOUR - (playtimeTicks % TICKS_PER_HOUR);
        player.getScheduler().runDelayed(
                plugin,
                task -> checkAndSchedule(player),
                null,
                Math.max(1L, ticksUntilNextHour)
        );
    }

    private void grantRewards(Player player, int hoursToGrant, int totalHours) {
        if (totalHours <= 0) {
            return;
        }
        if (hoursToGrant <= 0) {
            return;
        }
        BigDecimal moneyToGrant = BigDecimal.valueOf(MONEY_PER_HOUR).multiply(BigDecimal.valueOf(hoursToGrant));
        Materialism.instance().getEconomy().deposit(player, moneyToGrant, playtimeCause(hoursToGrant));
        PlaceholderList placeholders = new PlaceholderList();
        placeholders.add("playtime", totalHours);
        placeholders.add(GoldenPlaceholderManager.doublePlaceholder("reward", moneyToGrant.doubleValue()));
        plugin.messenger().message(player, TranslationKey.of("playtime.awarded"), placeholders);
    }

    private Cause playtimeCause(int hoursGranted) {
        return new Cause.CauseImpl(
                "playtime_reward",
                false,
                true,
                "goldendupe-extras",
                false,
                false,
                null,
                "Granted " + hoursGranted + "x hour rewards."
        );
    }
}
