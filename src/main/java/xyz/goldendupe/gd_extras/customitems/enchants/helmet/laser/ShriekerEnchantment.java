package xyz.goldendupe.gd_extras.customitems.enchants.helmet.laser;

import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.keys.ItemTypeKeys;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlotGroup;

public class ShriekerEnchantment extends LaserEnchantmentDefinition {
    public static Lasers.LaserProfile PROFILE_1 = null;
    public static Lasers.LaserProfile PROFILE_2 = null;
    public ShriekerEnchantment() {
        super(Key.key("goldendupe:shrieker"),
                Component.text("Shrieker"), 2,
                1,
                4,
                null,
                null,
                new EquipmentSlotGroup[]{EquipmentSlotGroup.HEAD},
                new TypedKey[]{ItemTypeKeys.LEATHER_HELMET, ItemTypeKeys.CHAINMAIL_HELMET, ItemTypeKeys.COPPER_HELMET, ItemTypeKeys.GOLDEN_HELMET, ItemTypeKeys.TURTLE_HELMET, ItemTypeKeys.IRON_HELMET, ItemTypeKeys.DIAMOND_HELMET, ItemTypeKeys.NETHERITE_HELMET},
                new TypedKey[]{ItemTypeKeys.LEATHER_HELMET, ItemTypeKeys.CHAINMAIL_HELMET, ItemTypeKeys.COPPER_HELMET, ItemTypeKeys.GOLDEN_HELMET, ItemTypeKeys.TURTLE_HELMET, ItemTypeKeys.IRON_HELMET, ItemTypeKeys.DIAMOND_HELMET, ItemTypeKeys.NETHERITE_HELMET},
                null);
    }


    @Override
    public void init() {
        Lasers.LASER_PROFILES.add(
                // Register PROFILE also
                PROFILE_1 = new Lasers.LaserProfile(4.0F,
                        0.0F,
                        false,
                        false,
                        false,
                        1.1f,
                        null,
                        Sound.BLOCK_SCULK_SHRIEKER_SHRIEK,
                        1.5F,
                        new Lasers.SpiralRenderProfile(Material.SCULK_SHRIEKER, false, true, false, false)));
        Lasers.LASER_PROFILES.add(
                // Register PROFILE also
                PROFILE_2 = new Lasers.LaserProfile(6.0F,
                        0.0F,
                        false,
                        false,
                        false,
                        1.1f,
                        null,
                        Sound.BLOCK_SCULK_SHRIEKER_SHRIEK,
                        1.5F,
                        new Lasers.SpiralRenderProfile(Material.SCULK_SHRIEKER, false, false, true, false),
                        new Lasers.SpiralRenderProfile(Material.SCULK_SHRIEKER, true, false, false, true)
                ));
    }

    @Override
    public Lasers.LaserProfile getProfile(Player player) {
        return switch (getLevel(player)) {
            case 2 -> PROFILE_2;
            case 1 -> PROFILE_1;
            default -> null;
        };
    }
}
