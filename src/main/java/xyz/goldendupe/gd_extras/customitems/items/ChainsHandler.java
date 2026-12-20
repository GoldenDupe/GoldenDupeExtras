package xyz.goldendupe.gd_extras.customitems.items;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import xyz.goldendupe.gd_extras.GoldenDupe;
import xyz.goldendupe.gd_extras.customitems.CustomItemHandler;

import java.util.List;

public class ChainsHandler implements CustomItemHandler {
    private final GoldenDupe plugin;

    public ChainsHandler(GoldenDupe plugin) { this.plugin = plugin; }

    @Override
    public void attackEvent(Player player, LivingEntity entity) {
        if (entity.hasPotionEffect(PotionEffectType.LEVITATION)) {
            entity.removePotionEffect(PotionEffectType.LEVITATION);
            entity.setVelocity(new Vector(0, -0.3, 0));
            
            var item = player.getInventory().getItemInMainHand();
            item.setAmount(item.getAmount() - 1);
        }
    }

    @Override
    public ItemStack createItem() {
        ItemStack item = new ItemStack(Material.IRON_CHAIN);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("ᴄʜᴀɪɴꜱ", NamedTextColor.DARK_GRAY, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.empty(),
                Component.text("◆ Hit someone whos using a jetpack", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false),
                Component.text("◆ To pull them down and disable their jetpack!", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                Component.text("ʀᴀʀɪᴛʏ: ", NamedTextColor.BLUE).append(Component.text("ʀᴀʀᴇ", NamedTextColor.BLUE, TextDecoration.BOLD)).decoration(TextDecoration.ITALIC, false)
        ));
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "custom_item_id"), PersistentDataType.STRING, getClass().getSimpleName());
        item.setItemMeta(meta);
        return item;
    }
}