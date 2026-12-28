package xyz.goldendupe.gd_extras.customitems.enchants;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.slf4j.Logger;
import xyz.goldendupe.gd_extras.GoldenDupe;
import xyz.goldendupe.gd_extras.customitems.CustomEnchantmentDefinition;
import xyz.goldendupe.gd_extras.customitems.enchants.armor.LastStandEnchantment;
import xyz.goldendupe.gd_extras.customitems.enchants.bow.ExplosiveEnchantment;
import xyz.goldendupe.gd_extras.customitems.enchants.bow.WebifyEnchantment;
import xyz.goldendupe.gd_extras.customitems.enchants.helmet.laser.*;
import xyz.goldendupe.gd_extras.customitems.enchants.weapon.axe.KillingBlowEnchantment;
import xyz.goldendupe.gd_extras.customitems.enchants.weapon.sword.ChargeEnchantment;
import xyz.goldendupe.gd_extras.customitems.enchants.weapon.sword.LegacyEnchantment;
import xyz.goldendupe.gd_extras.customitems.enchants.weapon.sword.ReachEnchantment;
import xyz.goldendupe.gd_extras.customitems.enchants.weapon.sword.SoulWeightEnchantment;

import java.lang.reflect.Field;

public final class BootstrapEnchantment {
    private static final Logger logger = ComponentLogger.logger();
    // Helmet
    public static final LaserEnchantmentDefinition NAILS = new NailsEnchantment();
    public static final LaserEnchantmentDefinition LASER = new LaserEnchantment();
    public static final LaserEnchantmentDefinition SHRIEKER = new ShriekerEnchantment();
    // Chestplate
    public static final LastStandEnchantment LAST_STAND = new LastStandEnchantment();

    // Arrow
    public static final ExplosiveEnchantment ARROW_EXPLOSIVE = new ExplosiveEnchantment();
    public static final WebifyEnchantment WEBIFY = new WebifyEnchantment();

    public static final KillingBlowEnchantment KILLING_BLOW = new KillingBlowEnchantment();

    public static final LegacyEnchantment LEGACY = new LegacyEnchantment();
    public static final ReachEnchantment REACH = new ReachEnchantment();
    public static final ChargeEnchantment CHARGE = new ChargeEnchantment();
    public static final SoulWeightEnchantment SOUL_WEIGHT = new SoulWeightEnchantment();

    public static void registerBoostrap(BootstrapContext context) {
        logger.info("Registering bootstrap enchantmentss");

        Class<BootstrapEnchantment> bootstrapEnchantmentClass = BootstrapEnchantment.class;
        for (Field field : bootstrapEnchantmentClass.getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (CustomEnchantmentDefinition.class.isAssignableFrom(field.getType())) {
                    logger.info("Loading enchantment "+ field.getType().getName());
                    CustomEnchantmentDefinition val = (CustomEnchantmentDefinition) field.get(null);
                    if (val != null) {
                        val.registerToRegistry(context);
                    }
                }
            } catch (IllegalAccessException e) {
                logger.info("Caught error loading enchantment! "+ field.getType().getName(), e);
                throw new RuntimeException(e);
            }
        }
    }

    public static void registerPlugin(GoldenDupe plugin) {
        plugin.registerListener(new Lasers(plugin));

        Class<BootstrapEnchantment> bootstrapEnchantmentClass = BootstrapEnchantment.class;
        for (Field field : bootstrapEnchantmentClass.getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (CustomEnchantmentDefinition.class.isAssignableFrom(field.getType())) {
                    CustomEnchantmentDefinition val = (CustomEnchantmentDefinition) field.get(null);
                    if (val != null) {
                        plugin.getServer().getPluginManager().registerEvents(val, plugin);
                        val.init();
                    }
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
    }
}