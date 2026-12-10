package xyz.goldendupe.gd_extras.listeners;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import xyz.goldendupe.gd_extras.GoldenDupe;

import java.util.regex.Pattern;


public class ChatItemListener implements GDListener {
	private final Pattern pattern = Pattern.compile("((?i)\\[item]|\\[i])");
	private final GoldenDupe goldenDupe;

	public ChatItemListener(GoldenDupe goldenDupe) {
		this.goldenDupe = goldenDupe;
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	private void chatItem(AsyncChatEvent event){
		Player player = event.getPlayer();
		assert player != null;
		String plain = PlainTextComponentSerializer.plainText().serialize(event.message());
		if (plain.toLowerCase().contains("[item]") || plain.toLowerCase().contains("[i]")){
			ItemStack itemStack = player.getInventory().getItemInMainHand();
			Component itemComponent;
			if (itemStack.isEmpty()){
				itemComponent = Component.text("1", NamedTextColor.GREEN)
						.append(Component.text("x", NamedTextColor.GRAY))
						.appendSpace()
						.append(Component.text(player.getName(), NamedTextColor.YELLOW))
						.append(Component.text("'s hand", NamedTextColor.WHITE))
						.hoverEvent(HoverEvent.showText(Component.text("Nothing to see here, it's just a hand.", NamedTextColor.WHITE)));
			} else {
				ItemMeta meta = itemStack.getItemMeta();
				Component displayname = meta.hasDisplayName() ? meta.displayName() : Component.translatable(itemStack.translationKey());

				itemComponent = Component.text(""+itemStack.getAmount(), NamedTextColor.GREEN)
						.append(Component.text("x", NamedTextColor.GRAY))
						.color(NamedTextColor.WHITE)
						.appendSpace().append(displayname)
						.hoverEvent(itemStack);
			}
			Component finalItemComponent = itemComponent;
			event.message(event.message().replaceText(builder->
							builder.match(pattern).replacement(finalItemComponent)));
		}
	}

	                      @Override
	public GoldenDupe goldenDupe() {
		return goldenDupe;
	}
}
