package xyz.goldendupe.gd_extras.listeners;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.event.EventHandler;
import xyz.goldendupe.gd_extras.GoldenDupe;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.regex.Pattern;

public class ChatUwUListener implements GDListener{
	private static final Random random = new Random(System.nanoTime()*321);
	private static GoldenDupe goldenDupe;
	private static List<Pattern> uwuPatterns = new ArrayList<>();
	private static List<String> randomUwuStrings = new ArrayList<>();
	protected ChatUwUListener(GoldenDupe goldenDupe) {
		this.goldenDupe = goldenDupe;

		uwuPatterns.add(Pattern.compile("(?i)doop"));
		uwuPatterns.add(Pattern.compile("(?i)doowp"));
		uwuPatterns.add(Pattern.compile("(?i)gowdenwupe"));
		uwuPatterns.add(Pattern.compile("(?i)uwu"));

		randomUwuStrings.add("I weally weally luv <gold><bold>Gowden<white><bold>Duwpe");
		randomUwuStrings.add("I weally luv <gold><bold>Gowden<white><bold>Doop");
		randomUwuStrings.add("I FUCKING LOVE <gold><bold>Gowden<white><bold>Doop");
	}

	public static Component uwu() {
		boolean reverse = random.nextInt(1, 2) == 1;
		String newString = randomUwuStrings.get((randomUwuStrings.size()>2? random.nextInt(1, randomUwuStrings.size())-1 : 0));
		return MiniMessage.miniMessage().deserialize("<rainbow:"+(reverse ? "!" : "") + random.nextInt(1, 7)+">"+newString+"</rainbow>");
	}

	@Override
	public GoldenDupe goldenDupe() {
		return goldenDupe;
	}

	@EventHandler
	private void onChat(AsyncChatEvent chatDecorateEvent){
		if (randomUwuStrings.isEmpty()){
			return;
		}
		Component component = uwu();
		Component message = chatDecorateEvent.message();
;
		for (Pattern pattern : uwuPatterns){
			message = message.replaceText(builder -> {
				builder.match(pattern).replacement(component);
			});
		}
		chatDecorateEvent.message(message);
	}
}
