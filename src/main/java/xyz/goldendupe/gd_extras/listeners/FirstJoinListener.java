package xyz.goldendupe.gd_extras.listeners;

import bet.astral.fluffy.api.events.PlayerFirstJoinEvent;
import bet.astral.messenger.v2.delay.Delay;
import bet.astral.messenger.v2.translation.TranslationKey;
import me.antritus.materialism.Materialism;
import me.antritus.materialism.api.Economy;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import xyz.goldendupe.gd_extras.GoldenDupe;
import xyz.goldendupe.gd_extras.economy.Causes;
import xyz.goldendupe.gd_extras.economy.shop.ShopMainMenu;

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
    public void onPlayerJoin(PlayerJoinEvent event) {
        event.getPlayer().sendMessage(event.getPlayer().hasPlayedBefore()+"");
    }


    @EventHandler(ignoreCancelled = true)
    public void firstJoinEvent(PlayerFirstJoinEvent event) {
        Player player = event.getPlayer();
        Economy economy = Materialism.instance().getEconomy();
        economy.deposit(player, 400, Causes.firstJoin());
        ShopMainMenu.STARTER_KIT.getBuyEffect().accept(player, 1);

        goldenDupe.messenger().message(player, Delay.ofTicks(15), TranslationKey.of("new-player"));
    }
}
