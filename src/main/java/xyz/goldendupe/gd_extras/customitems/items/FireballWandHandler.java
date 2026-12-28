package xyz.goldendupe.gd_extras.customitems.items;


import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;
import xyz.goldendupe.gd_extras.DataFlags;
import xyz.goldendupe.gd_extras.GoldenDupe;
import xyz.goldendupe.gd_extras.customitems.CustomItemHandler;

import java.util.List;

public class FireballWandHandler implements CustomItemHandler {
    private final GoldenDupe plugin;
    public FireballWandHandler(GoldenDupe plugin) { this.plugin = plugin; }

    @Override
    public void interactEvent(Player player, @Nullable Block block) {
        player.launchProjectile(Fireball.class).getPersistentDataContainer().set(DataFlags.PLAYER_EXPLOSION_PDC_KEY, true);
        player.getInventory().getItemInMainHand().setAmount(player.getInventory().getItemInMainHand().getAmount() - 1);
    }

    @Override
    public ItemStack createItem() {
        ItemStack item = new ItemStack(Material.FIRE_CHARGE);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("ꜰɪʀᴇʙᴀʟʟ ᴡᴀɴᴅ", NamedTextColor.RED, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(Component.empty(), Component.text("◆ Shoots a fiery fireball projectile", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false)));
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "custom_item_id"), PersistentDataType.STRING, getClass().getSimpleName());
        item.setItemMeta(meta);
        return item;
    }
}