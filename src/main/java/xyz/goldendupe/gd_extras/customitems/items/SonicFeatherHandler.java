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
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.Nullable;
import xyz.goldendupe.gd_extras.GoldenDupe;
import xyz.goldendupe.gd_extras.customitems.CustomItemHandler;

import java.util.List;

public class SonicFeatherHandler implements CustomItemHandler {
    private final GoldenDupe plugin;

    public SonicFeatherHandler(GoldenDupe plugin) { this.plugin = plugin; }

    @Override
    public void interactEvent(Player player, @Nullable Block block) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 80, 5));
        player.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 80, 0));
        
        var item = player.getInventory().getItemInMainHand();
        item.setAmount(item.getAmount() - 1);
    }

    @Override
    public ItemStack createItem() {
        ItemStack item = new ItemStack(Material.FEATHER);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("ꜱᴏɴɪᴄꜱ ꜰᴇᴀᴛʜᴇʀ", NamedTextColor.BLUE, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.empty(),
                Component.text("◆ Right click to use the Sonics feather!", NamedTextColor.BLUE).decoration(TextDecoration.ITALIC, false),
                Component.text("◆ Escape near death situations!", NamedTextColor.BLUE).decoration(TextDecoration.ITALIC, false),
                Component.text("◆ Gain Enhanced Speed", NamedTextColor.BLUE).decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                Component.text("ʀᴀʀɪᴛʏ: ", NamedTextColor.BLUE).append(Component.text("ʀᴀʀᴇ", NamedTextColor.BLUE, TextDecoration.BOLD)).decoration(TextDecoration.ITALIC, false)
        ));
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "custom_item_id"), PersistentDataType.STRING, getClass().getSimpleName());
        item.setItemMeta(meta);
        return item;
    }
}