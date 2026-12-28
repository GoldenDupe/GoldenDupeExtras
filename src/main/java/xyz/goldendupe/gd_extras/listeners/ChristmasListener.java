package xyz.goldendupe.gd_extras.listeners;

import bet.astral.messenger.v2.delay.Delay;
import bet.astral.messenger.v2.translation.TranslationKey;
import me.antritus.materialism.Materialism;
import me.antritus.materialism.api.Cause;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.node.types.PrefixNode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.persistence.PersistentDataContainer;
import xyz.goldendupe.gd_extras.DataFlags;
import xyz.goldendupe.gd_extras.GoldenDupe;

import java.time.Duration;
import java.util.Calendar;
import java.util.UUID;

public class ChristmasListener implements GDListener, Listener {
    private static final int[] christmasDay = {20, 21, 22, 23, 24, 25, 26};
    private static final int christmasMonth = Calendar.DECEMBER;
    private static final String PREFIX = "&x&f&f&0&0&0&0&lC&x&f&f&3&c&3&c&lh&x&f&f&7&8&7&8&lr&x&f&f&b&c&b&c&li&x&f&f&f&f&f&f&ls&x&c&7&f&2&c&c&lt&x&9&8&e&6&a&1&lm&x&7&4&d&6&8&0&la&x&5&c&d&6&6&9&ls&r ";
    private static final int PREFIX_PRIORITY = 100;
    private static final double MONEY = 5000;
    private final GoldenDupe goldenDupe;

    public static final Cause CAUSE = new Cause.CauseImpl(
            "christmas_gift_2026",
            false,
            true,
            "GoldenDupeExtras",
            false,
            false,
            null,
            "Reward for playing in christmas 2026"
    );

    public ChristmasListener(GoldenDupe goldenDupe) {
        this.goldenDupe = goldenDupe;
    }

    @Override
    public GoldenDupe goldenDupe() {
        return goldenDupe;
    }

    public void giveTempChristmasPrefix(UUID playerUuid) {
        LuckPerms luckPerms = goldenDupe.luckPerms();
        luckPerms.getUserManager().modifyUser(playerUuid, user -> {
            PrefixNode prefixNode = PrefixNode.builder(PREFIX, PREFIX_PRIORITY)
                    .priority(10)
                    .expiry(Duration.ofDays(5))
                    .build();
            user.data().add(prefixNode);
        });
    }

    private static boolean isChristmasDay(int day) {
        for (int configuredDay : christmasDay) {
            if (configuredDay == day) {
                return true;
            }
        }
        return false;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Calendar calendar = Calendar.getInstance();
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        int month = calendar.get(Calendar.MONTH);

        if (month == christmasMonth && isChristmasDay(day)) {
            PersistentDataContainer container = player.getPersistentDataContainer();
            if (container.has(DataFlags.CHRISTMAS_2026_PDC_KEY)) {
                return;
            }
            container.set(DataFlags.CHRISTMAS_2026_PDC_KEY, true);

            Materialism.instance().getEconomy().deposit(player, MONEY, CAUSE);

            giveTempChristmasPrefix(player.getUniqueId());

            goldenDupe
                    .messenger()
                    .message(
                            player,
                            Delay.ofTicks(10),
                            TranslationKey.of("reward.christmas"));
        }
    }
}