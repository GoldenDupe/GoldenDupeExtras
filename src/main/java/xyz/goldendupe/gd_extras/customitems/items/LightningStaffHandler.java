package xyz.goldendupe.gd_extras.customitems.items;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;
import xyz.goldendupe.gd_extras.GoldenDupe;
import xyz.goldendupe.gd_extras.customitems.CustomItemHandler;

import java.util.List;

public class LightningStaffHandler implements CustomItemHandler {
    private final GoldenDupe plugin;
    public LightningStaffHandler(GoldenDupe plugin) { this.plugin = plugin; }

    @Override
    public void interactEvent(Player player, @Nullable Block block) {
        Block target = player.getTargetBlockExact(30);
        if (target != null) {
            target.getWorld().strikeLightning(target.getLocation());
            player.getInventory().getItemInMainHand().setAmount(player.getInventory().getItemInMainHand().getAmount() - 1);
        }
    }

    @Override
    public ItemStack createItem() {
        ItemStack item = new ItemStack(Material.LIGHTNING_ROD);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("ʟɪɢʜᴛɴɪɴɢ ꜱᴛᴀꜰꜰ", NamedTextColor.YELLOW, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(Component.empty(), Component.text("◆ Strikes lightning where you look", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false)));
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "custom_item_id"), PersistentDataType.STRING, getClass().getSimpleName());
        item.setItemMeta(meta);
        return item;
    }
}