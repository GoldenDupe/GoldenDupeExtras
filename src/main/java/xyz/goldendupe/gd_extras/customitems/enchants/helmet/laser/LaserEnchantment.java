package xyz.goldendupe.gd_extras.customitems.enchants.helmet.laser;

import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.keys.ItemTypeKeys;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlotGroup;

public class LaserEnchantment extends LaserEnchantmentDefinition {
    public static Lasers.LaserProfile PROFILE_1 = null;
    public static Lasers.LaserProfile PROFILE_2 = null;
    public static Lasers.LaserProfile PROFILE_3 = null;
    public LaserEnchantment() {
        super(Key.key("goldendupe:laser"),
                Component.text("Laser"), 3,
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
                PROFILE_1 = new Lasers.LaserProfile(2.0F,
                        0.0F,
                        false,
                        false,
                        false,
                        1.1f,
                        null,
                        Sound.BLOCK_BEACON_ACTIVATE,
                        1.5F,
                        new Lasers.LaserBeamRenderProfile(Material.RED_STAINED_GLASS, false, true, false)
                ));
        Lasers.LASER_PROFILES.add(
                // Register PROFILE also
                PROFILE_2 = new Lasers.LaserProfile(3.0F,
                        0.0F,
                        false,
                        false,
                        false,
                        1.1f,
                        null,
                        Sound.BLOCK_BEACON_ACTIVATE,
                        1.5F,
                        new Lasers.LaserBeamRenderProfile(Material.RED_STAINED_GLASS, true, false, true)
                ));
        Lasers.LASER_PROFILES.add(
                // Register PROFILE also
                PROFILE_3 = new Lasers.LaserProfile(4.0F,
                        0.0F,
                        false,
                        false,
                        false,
                        1.1f,
                        null,
                        Sound.BLOCK_BEACON_ACTIVATE,
                        1.5F,
                        new Lasers.LaserBeamRenderProfile(Material.RED_STAINED_GLASS, true, true, true),
                        new Lasers.LaserBeamRenderProfile(Material.PINK_STAINED_GLASS, true, true, true)
                ));
    }

    @Override
    public Lasers.LaserProfile getProfile(Player player) {
        return switch (getLevel(player)) {
            case 3 -> PROFILE_3;
            case 2 -> PROFILE_2;
            case 1 -> PROFILE_1;
            default -> null;
        };
    }
}
