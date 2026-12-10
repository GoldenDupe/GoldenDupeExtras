package xyz.goldendupe.gd_extras.listeners;

import bet.astral.messenger.v2.component.ComponentType;
import bet.astral.messenger.v2.translation.TranslationKey;
import io.papermc.paper.event.player.AsyncChatEvent;
import me.antritus.materialism.Materialism;
import me.antritus.materialism.api.Economy;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import xyz.goldendupe.gd_extras.GoldenDupe;
import xyz.goldendupe.gd_extras.messenger.GoldenPlaceholderManager;

import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class ChatBalanceListener implements GDListener {
	private final Pattern[] patterns = new Pattern[]{
			Pattern.compile("((?i)\\[bal])"),
			Pattern.compile("((?i)\\[money])"),
			Pattern.compile("((?i)\\[balance])"),
			Pattern.compile("((?i)\\[rich])")
	};
	private final GoldenDupe goldenDupe;

	public ChatBalanceListener(GoldenDupe goldenDupe) {
		this.goldenDupe = goldenDupe;
	}

	@EventHandler
	private void chatItem(AsyncChatEvent event) {
		Player player = event.getPlayer();
		assert player != null;

		String plain = PlainTextComponentSerializer.plainText().serialize(event.message());
		for (Pattern pattern : patterns) {
			Matcher matcher = pattern.matcher(plain);
			if (!matcher.find()) {
				continue;
			}

			Economy	economy = Materialism.instance().getEconomy();
			double balance = economy.getBalance(player);

			Component parsed = goldenDupe.messenger().parseComponent(TranslationKey.of("chat.balance"), goldenDupe.messenger().getLocale(), ComponentType.CHAT,
					GoldenPlaceholderManager.doublePlaceholder("balance", balance),
					GoldenPlaceholderManager.doublePlaceholder("amount", balance));

			event.message(event.message().replaceText(builder ->
					builder.match(pattern).replacement(parsed)));
		}
	}

	                      @Override
	public GoldenDupe goldenDupe() {
		return goldenDupe;
	}
}
