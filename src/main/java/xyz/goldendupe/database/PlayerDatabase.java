package xyz.goldendupe.database;

import org.bukkit.OfflinePlayer;
import org.bukkit.event.entity.PlayerDeathEvent;
import xyz.goldendupe.model.GDPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerDatabase {
    private final Map<UUID, GDPlayer> playerMap = new HashMap<>();

    public void load(OfflinePlayer player) {
        playerMap.put(player.getUniqueId(), new GDPlayer());
    }

    public GDPlayer fromPlayer(OfflinePlayer player) {
        if (playerMap.get(player.getUniqueId()) == null) {
            load(player);
        }
        return playerMap.get(player.getUniqueId());
    }
}
