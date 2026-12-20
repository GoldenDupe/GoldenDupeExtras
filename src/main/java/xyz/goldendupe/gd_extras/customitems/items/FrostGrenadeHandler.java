package xyz.goldendupe.gd_extras.customitems.items;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.Nullable;
import xyz.goldendupe.gd_extras.GoldenDupe;
import xyz.goldendupe.gd_extras.customitems.CustomItemHandler;

import java.util.List;

import static xyz.goldendupe.gd_extras.customitems.CustomItemManager.KEY_OWNED_ENTITY;

public class FrostGrenadeHandler implements CustomItemHandler {
    private final GoldenDupe plugin;

    public FrostGrenadeHandler(GoldenDupe plugin) { this.plugin = plugin; }

    @Override
    public void interactEvent(Player player, @Nullable Block block) {
        Snowball snowball = player.launchProjectile(Snowball.class);
        snowball.getPersistentDataContainer().set(KEY_OWNED_ENTITY, PersistentDataType.BOOLEAN, true);

        var item = player.getInventory().getItemInMainHand();
        item.setAmount(item.getAmount() - 1);
    }

    @Override
    public void attackEvent(Player player, LivingEntity entity) {
        entity.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 80, 3));
        entity.setFreezeTicks(140);
    }

    @Override
    public ItemStack createItem() {
        ItemStack item = new ItemStack(Material.SNOWBALL);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("ꜰʀᴏꜱᴛ ɢʀᴇɴᴀᴅᴇ", NamedTextColor.BLUE, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.empty(),
                Component.text("◆ Throw or hit enemies to freeze them!", NamedTextColor.BLUE).decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                Component.text("ʀᴀʀɪᴛʏ: ", NamedTextColor.BLUE).append(Component.text("ᴇᴘɪᴄ", NamedTextColor.DARK_PURPLE, TextDecoration.BOLD)).decoration(TextDecoration.ITALIC, false)
        ));
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "custom_item_id"), PersistentDataType.STRING, getClass().getSimpleName());
        item.setItemMeta(meta);
        return item;
    }
}