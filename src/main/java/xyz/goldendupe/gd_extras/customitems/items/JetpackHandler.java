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

public class JetpackHandler implements CustomItemHandler {
    private final GoldenDupe plugin;

    public JetpackHandler(GoldenDupe plugin) { this.plugin = plugin; }

    @Override
    public void interactEvent(Player player, @Nullable Block block) {
        player.setVelocity(player.getVelocity().setY(0.75));
        player.addPotionEffect(new PotionEffect(PotionEffectType.LEVITATION, 70, 5));
        
        var item = player.getInventory().getItemInMainHand();
        item.setAmount(item.getAmount() - 1);
    }

    @Override
    public ItemStack createItem() {
        ItemStack item = new ItemStack(Material.DARK_OAK_FENCE);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("ᴊᴇᴛᴘᴀᴄᴋ", NamedTextColor.DARK_GRAY, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.empty(),
                Component.text("◆ Right click to use this jetpack!", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false),
                Component.text("◆ Escape near death situations!", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                Component.text("ʀᴀʀɪᴛʏ: ", NamedTextColor.BLUE).append(Component.text("ᴇᴘɪᴄ", NamedTextColor.DARK_PURPLE, TextDecoration.BOLD)).decoration(TextDecoration.ITALIC, false)
        ));
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "custom_item_id"), PersistentDataType.STRING, getClass().getSimpleName());
        item.setItemMeta(meta);
        return item;
    }
}