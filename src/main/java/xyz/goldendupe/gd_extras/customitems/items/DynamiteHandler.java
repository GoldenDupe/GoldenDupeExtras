package xyz.goldendupe.gd_extras.customitems.items;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;
import xyz.goldendupe.gd_extras.DataFlags;
import xyz.goldendupe.gd_extras.GoldenDupe;
import xyz.goldendupe.gd_extras.customitems.CustomItemHandler;

import java.util.List;

public class DynamiteHandler implements CustomItemHandler {
    private final GoldenDupe plugin;

    public DynamiteHandler(GoldenDupe plugin) { this.plugin = plugin; }

    @Override
    public void interactEvent(Player player, @Nullable Block block) {
        double[] velocities = {1.5, 1.1, 0.9, 0.7};
        for (double v : velocities) {
            TNTPrimed tnt = player.getWorld().spawn(player.getLocation(), TNTPrimed.class);
            tnt.setVelocity(player.getLocation().getDirection().multiply(v));
            tnt.setSource(player);
            tnt.getPersistentDataContainer().set(DataFlags.PLAYER_EXPLOSION_PDC_KEY, true);
        }
        var item = player.getInventory().getItemInMainHand();
        item.setAmount(item.getAmount() - 1);
    }

    @Override
    public ItemStack createItem() {
        ItemStack item = new ItemStack(Material.BLAZE_ROD);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("ᴅʏɴᴀᴍɪᴛᴇ", NamedTextColor.GOLD, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.empty(),
                Component.text("◆ Right click to use this dynamite", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false),
                Component.text("◆ Summons lots of TNT that go forward!", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false),
                Component.text("◆ It's TNT Cannon!", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                Component.text("ʀᴀʀɪᴛʏ: ", NamedTextColor.BLUE).append(Component.text("ᴇᴘɪᴄ", NamedTextColor.DARK_PURPLE, TextDecoration.BOLD)).decoration(TextDecoration.ITALIC, false)
        ));
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "custom_item_id"), PersistentDataType.STRING, getClass().getSimpleName());
        item.setItemMeta(meta);
        return item;
    }
}