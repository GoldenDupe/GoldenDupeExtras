package xyz.goldendupe.gd_extras.customitems.enchants.bow;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.keys.EnchantmentKeys;
import io.papermc.paper.registry.keys.ItemTypeKeys;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.event.player.PlayerItemMendEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import xyz.goldendupe.gd_extras.customitems.CustomEnchantmentDefinition;

public class ExplosiveEnchantment extends CustomEnchantmentDefinition implements Listener {
    private final NamespacedKey explosiveKey;

    public ExplosiveEnchantment() {
        super(Key.key("goldendupe:explosive"),
                Component.text("explosive"), 1,
                1,
                4,
                null,
                null,
                new EquipmentSlotGroup[]{EquipmentSlotGroup.MAINHAND},
                new TypedKey[]{ItemTypeKeys.BOW, ItemTypeKeys.CROSSBOW},
                new TypedKey[]{ItemTypeKeys.BOW, ItemTypeKeys.CROSSBOW},
                new TypedKey[]{EnchantmentKeys.MENDING, EnchantmentKeys.UNBREAKING});
        this.explosiveKey = new NamespacedKey("bugkits", "explosive_tnt");
    }

    @Override
    public void init() {
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityShootBow(EntityShootBowEvent event) {
        if (event.getBow() == null) {
            return;
        }
        if (!event.getBow().containsEnchantment(asBukkitEnchantment())) {
            return;
        }

        Entity originalProjectile = event.getProjectile();

        // Real projectile: Bukkit's own collision system tracks this precisely.
        Snowball carrier = originalProjectile.getWorld().spawn(
                originalProjectile.getLocation(),
                Snowball.class,
                snowball -> {
                    snowball.setShooter(event.getEntity());
                    snowball.setVelocity(originalProjectile.getVelocity());
                    snowball.setGravity(true);
                    snowball.setInvisible(true);
                    snowball.getPersistentDataContainer().set(explosiveKey, PersistentDataType.BYTE, (byte) 1);
                }
        );

        // Visual-only TNT riding the actual projectile. It has no independent physics —
        // it just follows the snowball's hitbox, so it can never "bounce" on its own.
        TNTPrimed visualTnt = originalProjectile.getWorld().spawn(
                carrier.getLocation(),
                TNTPrimed.class,
                tntPrimed -> {
                    tntPrimed.setSource(event.getEntity());
                    tntPrimed.setFuseTicks(Integer.MAX_VALUE); // never auto-detonates on its own
                    tntPrimed.setGravity(false);
                    tntPrimed.setInvulnerable(true);
                }
        );
        carrier.addPassenger(visualTnt);

        event.setProjectile(carrier);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerItemDamage(PlayerItemDamageEvent event) {
        if (event.getItem().containsEnchantment(this.asBukkitEnchantment())) {
            event.setDamage(17);
        }
    }


    @EventHandler(ignoreCancelled = true)
    public void onPlayerItemMend(PlayerItemMendEvent event) {
        ItemStack itemStack = event.getItem();
        if (itemStack.containsEnchantment(asBukkitEnchantment())) {
            event.setCancelled(true);
        }
    }


    @EventHandler
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        AnvilInventory inventory = event.getInventory();
        ItemStack first = inventory.getFirstItem();
        ItemStack second = inventory.getSecondItem();
        ItemStack result = event.getResult();

        if (first == null || second == null || result == null) {
            return;
        }

        boolean isFirstEnchant = first.containsEnchantment(this.asBukkitEnchantment());
        boolean isSecondEnchant = second.containsEnchantment(this.asBukkitEnchantment());

        if (!isFirstEnchant && !isSecondEnchant) {
            return;
        }

        ItemStack source = isFirstEnchant ? first : second;
        Integer damage = source.getData(DataComponentTypes.DAMAGE);

        if (damage != null) {
            result.setData(DataComponentTypes.DAMAGE, damage);
            event.setResult(result);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();

        if (!(projectile instanceof Snowball snowball)) {
            return;
        }
        if (projectile.getPassengers().contains(event.getHitEntity())) {
            event.setCancelled(true);
            return;
        }
        Byte tag = snowball.getPersistentDataContainer().get(explosiveKey, PersistentDataType.BYTE);
        if (tag == null || tag != 1) {
            return;
        }

        Location impactLocation = snowball.getLocation();

        Player source = (snowball.getShooter() instanceof Player player) ? player : null;
        snowball.getWorld().createExplosion(impactLocation, 3.0F, false, false, source);

        // Passenger TNT rides along automatically; remove it explicitly to be safe
        snowball.getPassengers().forEach(Entity::remove);
        snowball.remove();
    }
}