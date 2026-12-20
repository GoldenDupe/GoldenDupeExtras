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

public class GrapplingHookHandler implements CustomItemHandler {
    private final GoldenDupe plugin;
    private final NamespacedKey usesKey;

    public GrapplingHookHandler(GoldenDupe plugin) {
        this.plugin = plugin;
        this.usesKey = new NamespacedKey(plugin, "grappling_uses");
    }

    @Override
    public void interactEvent(Player player, @Nullable Block block) {
        ItemStack item = player.getInventory().getItemInMainHand();
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        int usesLeft = meta.getPersistentDataContainer().getOrDefault(usesKey, PersistentDataType.INTEGER, 10);
        if (usesLeft <= 0) {
            player.sendMessage(Component.text("This grappling hook has broken!", NamedTextColor.RED));
            item.setAmount(0);
            return;
        }

        player.setVelocity(player.getLocation().getDirection().multiply(1.8).setY(0.6));
        usesLeft--;

        if (usesLeft <= 0) {
            item.setAmount(0);
            player.sendMessage(Component.text("Your grappling hook shattered!", NamedTextColor.RED));
        } else {
            meta.getPersistentDataContainer().set(usesKey, PersistentDataType.INTEGER, usesLeft);
            meta.lore(List.of(
                    Component.empty(),
                    Component.text("◆ Right-click to launch yourself forward!", NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false),
                    Component.text("◆ Uses left: " + usesLeft + "/10", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false),
                    Component.empty(),
                    Component.text("ʀᴀʀɪᴛʏ: ", NamedTextColor.BLUE).append(Component.text("ʀᴀʀᴇ", NamedTextColor.BLUE, TextDecoration.BOLD)).decoration(TextDecoration.ITALIC, false)
            ));
            item.setItemMeta(meta);
        }
    }

    @Override
    public ItemStack createItem() {
        ItemStack item = new ItemStack(Material.FISHING_ROD);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("ɢʀᴀᴘᴘʟɪɴɢ ʜᴏᴏᴋ", NamedTextColor.AQUA, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false));
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "custom_item_id"), PersistentDataType.STRING, getClass().getSimpleName());
        meta.getPersistentDataContainer().set(usesKey, PersistentDataType.INTEGER, 10);
        meta.lore(List.of(
                Component.empty(),
                Component.text("◆ Right-click to launch yourself forward!", NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false),
                Component.text("◆ Uses left: 10/10", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                Component.text("ʀᴀʀɪᴛʏ: ", NamedTextColor.BLUE).append(Component.text("ʀᴀʀᴇ", NamedTextColor.BLUE, TextDecoration.BOLD)).decoration(TextDecoration.ITALIC, false)
        ));
        item.setItemMeta(meta);
        return item;
    }
}