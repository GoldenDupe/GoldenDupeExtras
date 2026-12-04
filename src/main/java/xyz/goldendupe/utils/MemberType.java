package xyz.goldendupe.utils;

import org.bukkit.entity.Player;
import org.incendo.cloud.permission.Permission;

public enum MemberType {
	DEFAULT("all"),
	BOOSTER("booster"),
	DONATOR("donator"),
	OG("og"),
	STAFF("staff"),
	ADMINISTRATOR("admin"),
	OWNER("owner"),

	;

	public static MemberType of(Player player){
		if (player.hasPermission("goldendupe-extras.group.owner")){
			return OWNER;
		} else if (player.hasPermission("goldendupe-extras.group.admin")){
			return ADMINISTRATOR;
		} else if (player.hasPermission("goldendupe-extras.group.staff")){
			return STAFF;
		} else if (player.hasPermission("goldendupe-extras.group.og")){
			return OG;
		} else if (player.hasPermission("goldendupe-extras.group.donator")){
			return DONATOR;
		} else if (player.hasPermission("goldendupe-extras.group.booster")){
			return BOOSTER;
		} else {
			return DEFAULT;
		}
	}

	public bet.astral.messenger.v2.permission.Permission messenger(String perm){
		return bet.astral.messenger.v2.permission.Permission.of("goldendupe-extras."+type + "."+perm);
	}
	public org.incendo.cloud.permission.Permission cloudOf(String permission){
		return org.incendo.cloud.permission.Permission.permission("goldendupe-extras."+type+"."+permission);
	}

	private final String type;

	MemberType(String type) {
		this.type = type;
	}

	public String permission(){
		return "goldendupe-extras.group."+type;
	}

	public String permissionOf(String permission){
		return "goldendupe-extras."+type+"."+permission;
	}
}
