package xyz.goldendupe.messenger;

import bet.astral.messenger.v2.placeholder.Placeholder;
import bet.astral.messenger.v2.placeholder.collection.PlaceholderList;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import xyz.goldendupe.GoldenDupe;

import javax.xml.crypto.Data;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;

public final class GoldenPlaceholderManager {
	private static final GoldenDupe gd;
	private static final boolean vaultExists;
	private static final boolean luckPermsExists;
	private static final DateFormat DATE_FORMAT = new SimpleDateFormat("hh/mm dd/MM/yyyyy");
	private static final DecimalFormat FORMAT = new DecimalFormat("0.0");

	static  {
		gd = GoldenDupe.getPlugin(GoldenDupe.class);
		vaultExists = gd.vaultChat() != null;
		luckPermsExists = gd.luckPerms() != null;
	}
	public static Component prefixComp(Player player){
		return LegacyComponentSerializer.legacyAmpersand().deserialize(prefix(player));
	}
	public static String prefix(Player player){
		if (vaultExists && !luckPermsExists){
			return gd.vaultChat().getPlayerPrefix(player);
		} else if (luckPermsExists){
			String prefix = gd.luckPerms().getUserManager().getUser(player.getUniqueId()).getCachedData().getMetaData().getPrefix();
			if (prefix == null) {
				prefix = gd.luckPerms().getUserManager().getUser(player.getUniqueId()).getCachedData().getMetaData().getPrimaryGroup();
				prefix = gd.luckPerms().getGroupManager().getGroup(prefix).getCachedData().getMetaData().getPrefix();
				if (prefix == null){
					prefix = "";
				}
			}
			return prefix;
		}
		return "";
	}
	public static Component prefixName(Player player){
		return LegacyComponentSerializer.legacyAmpersand().deserialize(prefix(player)+player.getName());
	}
	public static Component suffixName(Player player){
		return LegacyComponentSerializer.legacyAmpersand().deserialize(suffix(player)+player.getName());
	}
	public static Component prefixNameSuffix(Player player) {
		return LegacyComponentSerializer.legacyAmpersand().deserialize(prefix(player) + player.getName()+suffix(player));
	}
	public static Component prefixDisplaynameSuffix(Player player) {
		return LegacyComponentSerializer.legacyAmpersand().deserialize(prefix(player) + LegacyComponentSerializer.legacyAmpersand().serialize(player.displayName())+suffix(player));
	}	public static String suffix(Player player){
		if (vaultExists && !luckPermsExists){
			return gd.vaultChat().getPlayerPrefix(player);
		} else if (luckPermsExists){
			String suffix = gd.luckPerms().getUserManager().getUser(player.getUniqueId()).getCachedData().getMetaData().getSuffix();
			if (suffix == null) {
				suffix = gd.luckPerms().getUserManager().getUser(player.getUniqueId()).getCachedData().getMetaData().getPrimaryGroup();
				suffix = gd.luckPerms().getGroupManager().getGroup(suffix).getCachedData().getMetaData().getSuffix();
				if (suffix == null){
					suffix = "";
				}
			}
			return suffix;
		}
		return "";
	}

	public static Placeholder date(String name) {
		return date(name, Date.from(Instant.now()));
	}

	public static Placeholder date(String name, Date date){
		return Placeholder.of(name, DATE_FORMAT.format(date));
	}

    public static @NotNull Placeholder doublePlaceholder(String name, double bounty) {
        return Placeholder.of(name, FORMAT.format(bounty));
    }
}
