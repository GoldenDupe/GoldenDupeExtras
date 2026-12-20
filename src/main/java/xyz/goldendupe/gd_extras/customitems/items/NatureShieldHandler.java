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
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.Nullable;
import xyz.goldendupe.gd_extras.GoldenDupe;
import xyz.goldendupe.gd_extras.customitems.CustomItemHandler;

import java.util.List;

public class NatureShieldHandler implements CustomItemHandler {
    private final GoldenDupe plugin;

    public NatureShieldHandler(GoldenDupe plugin) { this.plugin = plugin; }

    @Override
    public void interactEvent(Player player, @Nullable Block block) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 200, 1));
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 80, 1));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 120, 1));
        player.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 120, 1));
        
        var item = player.getInventory().getItemInMainHand();
        item.setAmount(item.getAmount() - 1);

        new BukkitRunnable() {
            @Override
            public void run() {
                player.removePotionEffect(PotionEffectType.SLOWNESS);
                player.removePotionEffect(PotionEffectType.REGENERATION);
                player.removePotionEffect(PotionEffectType.ABSORPTION);
            }
        }.runTaskLater(plugin, 200L);
    }

    @Override
    public ItemStack createItem() {
        ItemStack item = new ItemStack(Material.LILY_PAD);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("ɴᴀᴛᴜʀᴇ ꜱʜɪᴇʟᴅ", NamedTextColor.DARK_GREEN, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.empty(),
                Component.text("◆ Gain Effects temporarily", NamedTextColor.DARK_GREEN).decoration(TextDecoration.ITALIC, false),
                Component.text("◆ 4 Extra hearts, Regeneration 2, glowing", NamedTextColor.DARK_GREEN).decoration(TextDecoration.ITALIC, false),
                Component.text("◆ But also gain slowness.", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                Component.text("ʀᴀʀɪᴛʏ: ", NamedTextColor.BLUE).append(Component.text("ʟᴇɢᴇɴᴅᴀʀʏ", NamedTextColor.YELLOW, TextDecoration.BOLD)).decoration(TextDecoration.ITALIC, false)
        ));
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "custom_item_id"), PersistentDataType.STRING, getClass().getSimpleName());
        item.setItemMeta(meta);
        return item;
    }
}