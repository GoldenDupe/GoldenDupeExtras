package xyz.goldendupe.gd_extras.messenger;

import bet.astral.messenger.v2.component.ComponentType;
import bet.astral.messenger.v2.translation.Translation;
import com.google.gson.Gson;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class Translations {
	private static final Map<String, Translation> translation = new HashMap<>();
	private static final Gson gson = new Gson();
	private static final MiniMessage mm = MiniMessage.miniMessage();

	public static final Translation ENCHANTMENTS_MENU = new Translation("enchantments.menu").add(ComponentType.CHAT, text("<!i><white>Enchantments"));
	public static final Translation ENCHANTMENTS_MENU_ENCHANTMENT_NAME = new Translation("enchantments.menu.enchantment.name").add(ComponentType.CHAT, text("<!i><yellow>%enchantment%"));
//	public static final Translation ENCHANTMENTS_MENU_ENCHANTMENT_DESCRIPTION = new Translation("enchantments.menu.enchantment.description").add(ComponentType.CHAT, text("<!i><yellow>Enchantment: <white>%enchantment_display%\n<yellow>Levels: <white>%levels%\n<yellow>Max Level: <white>%max_level%"));
//	public static final Translation ENCHANTMENTS_MENU_ENCHANTMENT_DESCRIPTION_MAX = new Translation("enchantments.menu.enchantment.description.max-level");

	public static final Translation LAUNCHER_DESCRIPTION = new Translation("launcher.description").add(ComponentType.CHAT, text("<!i><white>Projectile Launcher"));
	public static final Translation LAUNCHER_FIREBALL = new Translation("launcher.fireball.name").add(ComponentType.CHAT, text("<green>The chat has been unmuted!"));

	public static final Translation VOTE_BROADCAST_RESULT = new Translation("vote.broadcast.result");
	public static final Translation VOTE_BROADCAST_VOTING = new Translation("vote.broadcast.voting");
	public static final Translation VOTE_NO = new Translation("vote.voted.no");
	public static final Translation VOTE_YES = new Translation("vote.voted.yes");
	public static final Translation VOTE_ALREADY_RUNNING = new Translation("vote.admin.already-running");
	public static final Translation VOTE_STOP = new Translation("vote.admin.stop");
	public static final Translation VOTE_STOP_SILENT = new Translation("vote.admin.stop-silent");

	// mute chat
	public static final Translation COMMAND_MUTECHAT_UNMUTED = new Translation("commands.mutechat.unmuted").add(ComponentType.CHAT, text("<green>The chat has been unmuted!"));
	public static final Translation COMMAND_MUTECHAT_MUTED = new Translation("commands.mutechat.muted").add(ComponentType.CHAT, text("<red>The chat has been muted!"));
	public static final Translation COMMAND_MUTECHAT_BYPASS = new Translation("commands.mutechat.bypass").add(ComponentType.CHAT, text("<yellow>You have permission to bypass chat mute."));
	public static final Translation LISTENER_MUTECHAT_MUTED = new Translation("listener.mutechat.muted").add(ComponentType.CHAT, text("<yellow>The chat is currently muted!."));
	public static final Translation TIMED_MUTECHAT_REMINDER_1 = new Translation("timed.mutechat.second").add(ComponentType.ACTION_BAR, text("<red>The chat is currently muted!"));
	public static final Translation TIMED_MUTECHAT_REMINDER_30 = new Translation("timed.mutechat.half_minute").add(ComponentType.CHAT, text("<red>The chat is currently muted!"));

	private static Component text(@NotNull String val){
		return MiniMessage.miniMessage().deserialize(val);
	}

	public static Translation get(@NotNull String key){
		return translation.containsKey(key) ? translation.get(key) : new Translation(key).add(ComponentType.CHAT, text(key));
	}

	public static Collection<Translation> translations(){
		return translation.values();
	}
}
