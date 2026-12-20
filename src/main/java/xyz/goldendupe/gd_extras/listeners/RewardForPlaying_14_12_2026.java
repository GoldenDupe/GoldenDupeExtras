package xyz.goldendupe.gd_extras.listeners;

import bet.astral.messenger.v2.delay.Delay;
import bet.astral.messenger.v2.translation.TranslationKey;
import me.antritus.materialism.Materialism;
import me.antritus.materialism.api.Cause;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.persistence.PersistentDataContainer;
import xyz.goldendupe.gd_extras.DataFlags;
import xyz.goldendupe.gd_extras.GoldenDupe;

import java.util.Date;

public class RewardForPlaying_14_12_2026 implements GDListener, Listener {
    public static final long HAS_TO_PLAYED_BEFORE = new Date(126, 11, 14).toInstant().toEpochMilli();
    private final GoldenDupe goldenDupe;

    public static final Cause CAUSE = new Cause.CauseImpl(
            "played_before_14_12_2026",
            false,
            true,
            "GoldenDupeExtras",
            false,
            false,
            null,
            "Reward for playing before 14/12/2026"
    );

    public RewardForPlaying_14_12_2026(GoldenDupe goldenDupe) {
        this.goldenDupe = goldenDupe;
    }

    @Override
    public GoldenDupe goldenDupe() {
        return goldenDupe;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        long firstPlayed = player.getFirstPlayed();

        if (firstPlayed <= HAS_TO_PLAYED_BEFORE) {

            PersistentDataContainer container = event.getPlayer().getPersistentDataContainer();;
            if (container.has(DataFlags.PLAYED_BEFORE_14_12_2026_KEY)){
                return;
            }
            container.set(DataFlags.PLAYED_BEFORE_14_12_2026_PDC_KEY, true);

            Materialism.instance().getEconomy().deposit(player, 500, CAUSE);

            goldenDupe
                    .messenger()
                    .message(
                            player,
            Delay.ofTicks(10),
            TranslationKey.of("reward.14-12-2026"));
        }
    }
}