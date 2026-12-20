package xyz.goldendupe.gd_extras.customitems;

import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

public interface CustomItemHandler {
    default void interactEvent(Player player, LivingEntity entity) {}
    default void interactEvent(Player player, @Nullable Block block) {}
    default void attackEvent(Player player, LivingEntity entity) {}
    default void placeEvent(Player player, Block block) {}

    ItemStack createItem();
}