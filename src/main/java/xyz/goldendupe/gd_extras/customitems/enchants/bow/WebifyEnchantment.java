package xyz.goldendupe.gd_extras.customitems.enchants.bow;

import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.keys.ItemTypeKeys;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Transformation;
import org.joml.Vector3f;
import xyz.goldendupe.gd_extras.GoldenDupe;
import xyz.goldendupe.gd_extras.customitems.CustomEnchantmentDefinition;

import java.util.Random;

public class WebifyEnchantment extends CustomEnchantmentDefinition implements Listener {
    private static final String ID = "webify";
    private static final String NAME = "Webify";
    private final NamespacedKey key;

    public WebifyEnchantment() {
        super(Key.key("goldendupe:"+ID),
                Component.text(NAME), 1,
                1,
                4,
                null,
                null,
                new EquipmentSlotGroup[]{EquipmentSlotGroup.MAINHAND},
                new TypedKey[]{ItemTypeKeys.BOW, ItemTypeKeys.CROSSBOW},
                new TypedKey[]{ItemTypeKeys.BOW, ItemTypeKeys.CROSSBOW},
                null);
        this.key = new NamespacedKey("bugkits", ID);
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


        Snowball carrier = originalProjectile.getWorld().spawn(
                originalProjectile.getLocation(),
                Snowball.class,
                snowball -> {
                    snowball.setVelocity(originalProjectile.getVelocity());
                    snowball.setGravity(true);
                    snowball.setInvisible(true);
                    snowball.setShooter(event.getEntity());
                    snowball.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
                }
        );
        BlockDisplay itemDisplay = originalProjectile.getWorld().spawn(
                carrier.getLocation(),
                BlockDisplay.class,
                display->{
                    display.setBlock(Material.COBWEB.createBlockData());
                    display.setTransformation(
                            new Transformation(
                                    display.getTransformation().getTranslation(),
                                    display.getTransformation().getLeftRotation(),
                                    new Vector3f(0.5f, 0.5f, 0.5f),
                                    display.getTransformation().getRightRotation()

                            )
                    );
                }
                );
        carrier.addPassenger(itemDisplay);

        event.setProjectile(carrier);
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
        Byte tag = snowball.getPersistentDataContainer().get(key, PersistentDataType.BYTE);
        if (tag == null || tag != 1) {
            return;
        }

        Location impactLocation = snowball.getLocation();

        Player source = (snowball.getShooter() instanceof Player player) ? player : null;


        websplosion(projectile, 2);

        // Passenger TNT rides along automatically; remove it explicitly to be safe
        snowball.getPassengers().forEach(entity->{
            snowball.removePassenger(entity);
            if (entity instanceof Display display) {
                display.remove();
            }
        });
        snowball.remove();
    }

    public void websplosion(Projectile projectile, int radius) {
        ProjectileSource source =  projectile.getShooter();
        Player player = (Player) source;
        player.sendMessage("NEED TO ADD THE WORLD GUARD FLAG CHECK");
        if (true){
            return;
        }
        // TODO ADD WORLDGUARD FLAG CHECK

        Location center = projectile.getLocation();
        World world = center.getWorld();
        if (world == null) return;

        int centerX = center.getBlockX();
        int centerY = center.getBlockY();
        int centerZ = center.getBlockZ();

        Random random = GoldenDupe.RANDOM;

        // Iterate through a cube around the projectile location
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius/2; y <= radius/2; y++) {
                for (int z = -radius; z <= radius; z++) {
                    // Sphere math: check if block is within the explosion radius
                    if ((x * x + y * y + z * z) <= radius * radius) {
                        Block block = world.getBlockAt(centerX + x, centerY + y, centerZ + z);
                        if (block.getType().isAir()) {
                            if (random.nextBoolean()) {
                                block.setType(Material.COBWEB);
                            }
                        }
                    }
                }
            }
        }

        // Optional: Add visual & sound effects for the explosion impact
        world.spawnParticle(Particle.ELECTRIC_SPARK, center, 1, 1.5, 1.5, 1.5);
        world.playSound(center, Sound.BLOCK_COBWEB_BREAK, 1.0f, 1.2f);
    }
}