package xyz.goldendupe.gd_extras.listeners;

import bet.astral.messenger.v2.placeholder.Placeholder;
import bet.astral.messenger.v2.translation.TranslationKey;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import xyz.goldendupe.gd_extras.GoldenDupe;
import xyz.goldendupe.gd_extras.utils.MemberType;

public class QuitListener implements GDListener, Listener {
    private final GoldenDupe goldenDupe;

    public QuitListener(GoldenDupe goldenDupe) {
        this.goldenDupe = goldenDupe;
    }

    @Override
    public GoldenDupe goldenDupe() {
        return goldenDupe;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerQuit(PlayerQuitEvent event) {
        goldenDupe.messenger().broadcast(MemberType.STAFF.messenger("view-quits"), TranslationKey.of("staff.view.quit"), Placeholder.of("player", event.getPlayer().getName()));
    }
/*
    @EventHandler(ignoreCancelled = true)
    public void onPlayerQuit(PlayerKickEvent event) {
        goldenDupe.messenger().broadcast(MemberType.STAFF.messenger("view-quits"), TranslationKey.of("staff.view.quit"), Placeholder.of("player", event.getPlayer().getName()));
    }
 */
}
