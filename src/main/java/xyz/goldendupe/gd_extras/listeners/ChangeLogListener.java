package xyz.goldendupe.gd_extras.listeners;

import bet.astral.messenger.v2.component.ComponentType;
import bet.astral.messenger.v2.delay.Delay;
import bet.astral.messenger.v2.placeholder.Placeholder;
import bet.astral.messenger.v2.translation.TranslationKey;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import xyz.goldendupe.gd_extras.GoldenDupe;

public class ChangeLogListener implements GDListener, Listener {
    private final GoldenDupe goldenDupe;

    public ChangeLogListener(GoldenDupe goldenDupe) {
        this.goldenDupe = goldenDupe;
    }

    @Override
    public GoldenDupe goldenDupe() {
        return goldenDupe;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {

        goldenDupe
                .messenger()
                .message(
                        event.getPlayer(),
                        Delay.ofTicks(10),
                        TranslationKey.of("change-log.chat"),
                        Placeholder.of("last-update", goldenDupe.messenger().parseComponent(TranslationKey.of("change-log.latest"),
                                goldenDupe.messenger().getLocale(), ComponentType.CHAT)));
    }
}
