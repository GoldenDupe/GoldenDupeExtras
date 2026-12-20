package xyz.goldendupe.gd_extras.customitems.enchants.helmet.laser;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import xyz.goldendupe.gd_extras.GoldenDupe;
import xyz.goldendupe.gd_extras.customitems.enchants.BootstrapEnchantment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class Lasers implements Listener {
    private static final long COOLDOWN_MS = 150L;
    private static final double MAX_DISTANCE = 40.0;
    private static final float THICKNESS = 0.12F;
    private static final float HALF_THICKNESS = THICKNESS / 2.0F;
    private static final double HEAD_SEPARATION = 0.22;
    private static final Vector3f Z_AXIS = new Vector3f(0.0F, 0.0F, 1.0F);
    private static final float ROLL_RADIANS = (float) Math.toRadians(45.0);

    public static final ArrayList<LaserProfile> LASER_PROFILES = new ArrayList<>();

    private final Map<UUID, Long> cooldowns = new HashMap<>();
    private final Set<UUID> firingGuards = new HashSet<>();
    private final GoldenDupe plugin;

    public Lasers(GoldenDupe plugin) {
        this.plugin = plugin;
    }

    private static BlockData getBlockData(Material mat) {
        if (mat != null && mat.isBlock()) {
            return mat.createBlockData();
        } else if (mat == Material.PRISMARINE_SHARD) {
            return Material.PRISMARINE_BRICKS.createBlockData();
        } else if (mat == Material.NETHER_STAR) {
            return Material.BEACON.createBlockData();
        } else {
            return Material.RED_STAINED_GLASS.createBlockData();
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() == EquipmentSlot.OFF_HAND) {
            return;
        }
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        if (!hasAnyLaserEnchant(player)) {
            return;
        }

        tryFireLaser(player);
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) {
            return;
        }
        if (firingGuards.contains(player.getUniqueId())) {
            return;
        }
        if (event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK
                && event.getCause() != EntityDamageEvent.DamageCause.ENTITY_SWEEP_ATTACK) {
            return;
        }
        if (!player.isSneaking() || !hasAnyLaserEnchant(player)) {
            return;
        }

        tryFireLaser(player);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        cooldowns.remove(id);
        firingGuards.remove(id);
    }

    private boolean hasAnyLaserEnchant(Player player) {
        return BootstrapEnchantment.NAILS.isPresent(player)
                || BootstrapEnchantment.LASER.isPresent(player)
                || BootstrapEnchantment.SHRIEKER.isPresent(player);
    }

    public boolean tryFireLaser(Player player) {
        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();
        Long readyAt = this.cooldowns.get(id);
        if (readyAt != null && now < readyAt) {
            return false;
        }

        this.cooldowns.put(id, now + COOLDOWN_MS);
        this.fireLaser(player);
        return true;
    }

    private void fireLaser(Player player) {
        if (BootstrapEnchantment.NAILS.isPresent(player)) {
            fireProfile(player, BootstrapEnchantment.NAILS.getProfile(player));
        }
        if (BootstrapEnchantment.LASER.isPresent(player)) {
            fireProfile(player, BootstrapEnchantment.LASER.getProfile(player));
        }
        if (BootstrapEnchantment.SHRIEKER.isPresent(player)) {
            fireProfile(player, BootstrapEnchantment.SHRIEKER.getProfile(player));
        }
    }

    public void fireProfile(Player player, @Nullable LaserProfile profile) {
        if (profile == null) {
            return;
        }

        World world = player.getWorld();
        Location eyeLoc = player.getEyeLocation();
        UUID playerId = player.getUniqueId();

        firingGuards.add(playerId);
        try {
            for (LaserRenderProfile laserRenderProfile : profile.profiles()) {
                if (laserRenderProfile != null) {
                    laserRenderProfile.render(plugin, this, player, profile);
                }
            }
        } finally {
            firingGuards.remove(playerId);
        }

        if (profile.fireSound() != null) {
            world.playSound(eyeLoc, profile.fireSound(), 0.6F, profile.soundPitch());
        }
    }

    private void applyHitEffects(LivingEntity hitEntity, Player player, LaserProfile profile) {
        UUID playerId = player.getUniqueId();
        boolean addedGuard = firingGuards.add(playerId);
        try {
            Location loc = hitEntity.getLocation();
            if (profile.heals()) {
                double healAmount = Math.abs(profile.damage());
                AttributeInstance maxHealthAttr = hitEntity.getAttribute(Attribute.MAX_HEALTH);
                double maxHealth = maxHealthAttr != null ? maxHealthAttr.getValue() : hitEntity.getMaxHealth();
                double newHealth = Math.min(maxHealth, hitEntity.getHealth() + healAmount);
                hitEntity.setHealth(newHealth);
            } else if (profile.damage() > 0.0) {
                hitEntity.damage(profile.damage(), player);
            }

            if (profile.explosionPower() > 0.0F) {
                loc.createExplosion(player, profile.explosionPower(), profile.setsFire(), false);
            }

            if (profile.setsFire()) {
                hitEntity.setFireTicks(Math.max(hitEntity.getFireTicks(), 100));
            }

            if (profile.strikesLightning() && loc.getWorld() != null) {
                loc.getWorld().strikeLightning(loc);
            }

            if (profile.knockbackPower() != 0.0) {
                Vector kb = loc.toVector().subtract(player.getLocation().toVector());
                if (kb.lengthSquared() < 1.0E-6) {
                    kb = player.getEyeLocation().getDirection();
                }
                kb.normalize();
                kb.setY(0.3);
                hitEntity.setVelocity(kb.multiply(profile.knockbackPower()));
            }

            if (profile.statusEffect() != null) {
                hitEntity.addPotionEffect(profile.statusEffect());
            }
        } finally {
            if (addedGuard) {
                firingGuards.remove(playerId);
            }
        }
    }

    private void applyBlockImpactEffects(@Nullable Location impactLoc, Player player, LaserProfile profile) {
        if (impactLoc == null || impactLoc.getWorld() == null) {
            return;
        }
        World world = impactLoc.getWorld();
        if (profile.explosionPower() > 0.0F) {
            impactLoc.createExplosion(player, profile.explosionPower(), profile.setsFire(), false);
        }
        if (profile.strikesLightning()) {
            world.strikeLightning(impactLoc);
        }
        world.spawnParticle(
                Particle.BLOCK,
                impactLoc,
                6,
                0.08,
                0.08,
                0.08,
                0.02,
                getBlockData(profile.primaryMaterial())
        );
    }

    public static void triggerMeteorEffect(Location targetLoc) {
        World world = targetLoc.getWorld();
        if (world == null) {
            return;
        }
        for (int x = -2; x <= 2; ++x) {
            for (int y = -2; y <= 1; ++y) {
                for (int z = -2; z <= 2; ++z) {
                    if (x * x + y * y + z * z <= 5) {
                        Location blockLoc = targetLoc.clone().add(x, y, z);
                        Block block = blockLoc.getBlock();
                        if (block.getType() != Material.BEDROCK) {
                            if (y <= 0) {
                                block.setType(Material.AIR);
                            } else {
                                block.setType(Math.random() < 0.6 ? Material.MAGMA_BLOCK : Material.FIRE);
                            }
                        }
                    }
                }
            }
        }

        world.spawnParticle(Particle.EXPLOSION_EMITTER, targetLoc, 1);
        world.spawnParticle(Particle.FLAME, targetLoc, 40, 1.0, 1.0, 1.0, 0.2);
        world.spawnParticle(Particle.SMOKE, targetLoc, 30, 1.0, 1.0, 1.0, 0.1);
        world.playSound(targetLoc, Sound.ENTITY_GENERIC_EXPLODE, 1.5F, 0.7F);
    }

    private static void spawnTerminalOrb(Plugin plugin, World world, @Nullable Location location, Material material) {
        if (world == null || location == null) {
            return;
        }
        BlockData blockData = getBlockData(material);
        BlockDisplay display = world.spawn(location, BlockDisplay.class, d -> {
            d.setBlock(blockData);
            d.setBrightness(new Display.Brightness(15, 15));
            d.setBillboard(Billboard.CENTER);
            d.setPersistent(false);
            Transformation transformation = new Transformation(
                    new Vector3f(-0.25F, -0.25F, -0.25F),
                    new Quaternionf(),
                    new Vector3f(0.5F, 0.5F, 0.5F),
                    new Quaternionf()
            );
            d.setTransformation(transformation);
        });
        display.getScheduler().runDelayed(plugin, (t) -> {
            if (display.isValid()) {
                display.remove();
            }
        }, null, 16L);
    }

    private static BlockDisplay spawnBeamSegment(
            World world,
            Location start,
            Vector segmentDirection,
            double segmentLength,
            BlockData blockData,
            @Nullable Color glowColor
    ) {
        Location spawnLoc = start.clone();
        spawnLoc.setYaw(0.0F);
        spawnLoc.setPitch(0.0F);

        BlockDisplay display = world.spawn(spawnLoc, BlockDisplay.class, d -> {
            d.setBlock(blockData);
            d.setBrightness(new Display.Brightness(15, 15));
            d.setBillboard(Billboard.FIXED);
            d.setShadowRadius(0.0F);
            d.setShadowStrength(0.0F);
            d.setPersistent(false);
            if (glowColor != null) {
                d.setGlowColorOverride(glowColor);
            }
            d.setInterpolationDuration(0);
            d.setInterpolationDelay(0);
        });

        Vector3f aim = new Vector3f(
                (float) segmentDirection.getX(),
                (float) segmentDirection.getY(),
                (float) segmentDirection.getZ()
        );
        if (aim.lengthSquared() > 0.0F) {
            aim.normalize();
        }

        Quaternionf rotation = new Quaternionf().rotationTo(Z_AXIS, aim);
        Quaternionf rollRotation = new Quaternionf().rotateZ(ROLL_RADIANS);
        Vector3f translation = new Vector3f(-HALF_THICKNESS, -HALF_THICKNESS, 0.0F);
        rotation.transform(translation);
        Transformation transformation = new Transformation(
                translation,
                rotation,
                new Vector3f(THICKNESS, THICKNESS, (float) segmentLength),
                rollRotation
        );
        display.setTransformation(transformation);
        return display;
    }

    private static Vector computeRightVector(Vector forward) {
        Vector right = forward.clone().crossProduct(new Vector(0, 1, 0));
        if (right.lengthSquared() < 1.0E-4) {
            return new Vector(1, 0, 0);
        }
        return right.normalize();
    }

    private static Location computeStartOrigin(Location eyeLoc, Vector rayDir, LaserStart laserStart) {
        Vector right = computeRightVector(rayDir);
        double separation = switch (laserStart) {
            case LEFT -> -HEAD_SEPARATION;
            case RIGHT -> HEAD_SEPARATION;
            case MIDDLE -> 0.0;
        };
        return eyeLoc.clone().add(right.multiply(separation));
    }

    private static BeamTraceResult traceBeam(Player player, LaserStart laserStart) {
        World world = player.getWorld();
        Location eyeLoc = player.getEyeLocation();
        Vector rayDir = eyeLoc.getDirection().normalize();
        Location origin = computeStartOrigin(eyeLoc, rayDir, laserStart);
        return traceSegment(world, player, eyeLoc, origin, rayDir, MAX_DISTANCE);
    }

    private static BeamTraceResult traceSegment(
            World world,
            Player shooter,
            Location traceOrigin,
            Location visualOrigin,
            Vector rayDir,
            double maxDistance
    ) {
        Vector rayOriginVec = traceOrigin.toVector();
        double distance = maxDistance;
        LivingEntity hitEntity = null;
        Location impactLocation = null;
        Vector hitNormal = null;

        RayTraceResult blockHit = world.rayTraceBlocks(traceOrigin, rayDir, maxDistance, FluidCollisionMode.NEVER, true);
        if (blockHit != null && blockHit.getHitPosition() != null) {
            distance = rayOriginVec.distance(blockHit.getHitPosition());
            impactLocation = blockHit.getHitPosition().toLocation(world);
            if (blockHit.getHitBlockFace() != null) {
                hitNormal = blockHit.getHitBlockFace().getDirection();
            }
        }

        BoundingBox searchBox = BoundingBox.of(traceOrigin, traceOrigin.clone().add(rayDir.clone().multiply(distance)))
                .expand(1.5);
        for (Entity entity : world.getNearbyEntities(searchBox)) {
            if (entity.equals(shooter) || !(entity instanceof LivingEntity living) || living.isDead()) {
                continue;
            }
            BoundingBox bb = living.getBoundingBox().expand(0.1);
            Vector min = new Vector(bb.getMinX(), bb.getMinY(), bb.getMinZ());
            Vector max = new Vector(bb.getMaxX(), bb.getMaxY(), bb.getMaxZ());
            double t = rayAABBIntersect(rayOriginVec, rayDir, min, max);
            if (t >= 0.0 && t < distance) {
                distance = t;
                hitEntity = living;
                impactLocation = rayOriginVec.clone().add(rayDir.clone().multiply(t)).toLocation(world);
                hitNormal = null;
            }
        }

        Location endPoint = impactLocation != null
                ? impactLocation
                : traceOrigin.clone().add(rayDir.clone().multiply(distance));
        Vector visualVec = endPoint.toVector().subtract(visualOrigin.toVector());
        double visualDistance = visualVec.length();
        Vector visualDir = visualDistance > 1.0E-4 ? visualVec.clone().multiply(1.0 / visualDistance) : rayDir;

        return new BeamTraceResult(visualOrigin, visualDir, visualDistance, hitEntity, impactLocation, hitNormal);
    }

    private static List<BeamTraceResult> traceAdvancedRicochet(Player player, LaserStart laserStart, int maxBounces) {
        List<BeamTraceResult> results = new ArrayList<>();
        World world = player.getWorld();
        Location eyeLoc = player.getEyeLocation();
        Vector currentDir = eyeLoc.getDirection().normalize();
        Location currentVisualOrigin = computeStartOrigin(eyeLoc, currentDir, laserStart);
        Location currentTraceOrigin = eyeLoc.clone();
        double remainingDistance = MAX_DISTANCE;

        for (int bounce = 0; bounce <= maxBounces && remainingDistance > 0.05; ++bounce) {
            BeamTraceResult segment = traceSegment(
                    world,
                    player,
                    currentTraceOrigin,
                    currentVisualOrigin,
                    currentDir,
                    remainingDistance
            );
            results.add(segment);

            if (segment.hitEntity() != null || segment.impactLocation() == null || segment.hitNormal() == null) {
                break;
            }

            Vector normal = segment.hitNormal();
            double dot = currentDir.dot(normal);
            currentDir = currentDir.clone().subtract(normal.clone().multiply(2.0 * dot)).normalize();
            currentTraceOrigin = segment.impactLocation().clone().add(currentDir.clone().multiply(0.05));
            currentVisualOrigin = currentTraceOrigin.clone();
            remainingDistance -= segment.distance();
        }

        return results;
    }

    private static double rayAABBIntersect(Vector origin, Vector dir, Vector min, Vector max) {
        double tMin = Double.NEGATIVE_INFINITY;
        double tMax = Double.POSITIVE_INFINITY;
        double[] o = new double[]{origin.getX(), origin.getY(), origin.getZ()};
        double[] d = new double[]{dir.getX(), dir.getY(), dir.getZ()};
        double[] bMin = new double[]{min.getX(), min.getY(), min.getZ()};
        double[] bMax = new double[]{max.getX(), max.getY(), max.getZ()};

        for (int i = 0; i < 3; ++i) {
            if (Math.abs(d[i]) < 1.0E-8) {
                if (o[i] < bMin[i] || o[i] > bMax[i]) {
                    return -1.0;
                }
            } else {
                double t1 = (bMin[i] - o[i]) / d[i];
                double t2 = (bMax[i] - o[i]) / d[i];
                if (t1 > t2) {
                    double tmp = t1;
                    t1 = t2;
                    t2 = tmp;
                }

                tMin = Math.max(tMin, t1);
                tMax = Math.min(tMax, t2);
                if (tMin > tMax) {
                    return -1.0;
                }
            }
        }

        return tMin >= 0.0 ? tMin : (tMax >= 0.0 ? tMax : -1.0);
    }

    private static void spawnParticlesAlongBeam(
            World world,
            Location origin,
            Vector direction,
            double length,
            LaserProfile profile
    ) {
        if (world == null || length <= 0.0) {
            return;
        }
        boolean hasParticleHalo = profile.heals() || profile.setsFire() || profile.strikesLightning();
        if (!hasParticleHalo) {
            return;
        }

        Vector dirNorm = direction.clone().normalize();
        Vector perp1 = computeRightVector(dirNorm);
        Vector perp2 = dirNorm.clone().crossProduct(perp1).normalize();
        double step = 1.8;
        double haloRadius = 0.28;

        for (double d = 0.0; d <= length; d += step) {
            Location centerLoc = origin.clone().add(dirNorm.clone().multiply(d));

            for (int i = 0; i < 3; ++i) {
                double angle = (double) i * (2.0 * Math.PI / 3.0) + d * 0.4;
                double xOff = Math.cos(angle) * haloRadius;
                double yOff = Math.sin(angle) * haloRadius;
                Location pLoc = centerLoc.clone()
                        .add(perp1.clone().multiply(xOff))
                        .add(perp2.clone().multiply(yOff));
                if (profile.heals()) {
                    world.spawnParticle(Particle.HAPPY_VILLAGER, pLoc, 1, 0.0, 0.0, 0.0, 0.0);
                } else if (profile.setsFire()) {
                    world.spawnParticle(Particle.FLAME, pLoc, 1, 0.0, 0.0, 0.0, 0.01);
                } else if (profile.strikesLightning()) {
                    world.spawnParticle(Particle.ELECTRIC_SPARK, pLoc, 1, 0.0, 0.0, 0.0, 0.02);
                }
            }
        }
    }

    public record LaserProfile(
            double damage,
            float explosionPower,
            boolean heals,
            boolean setsFire,
            boolean strikesLightning,
            double knockbackPower,
            @Nullable PotionEffect statusEffect,
            @Nullable Sound fireSound,
            float soundPitch,
            LaserRenderProfile... profiles
    ) {
        public Material primaryMaterial() {
            if (profiles != null && profiles.length > 0 && profiles[0] != null) {
                return profiles[0].material;
            }
            return Material.RED_STAINED_GLASS;
        }
    }

    public abstract static class LaserRenderProfile {
        protected final Material material;
        private final boolean renderLeft;
        private final boolean renderMiddle;
        private final boolean renderRight;

        protected LaserRenderProfile(
                Material material,
                boolean renderLeft,
                boolean renderMiddle,
                boolean renderRight
        ) {
            this.material = material;
            this.renderLeft = renderLeft;
            this.renderMiddle = renderMiddle;
            this.renderRight = renderRight;
        }

        public void render(Plugin plugin, Lasers lasers, Player player, LaserProfile profile) {
            if (renderLeft) {
                renderBeam(plugin, lasers, player, profile, LaserStart.LEFT);
            }
            if (renderMiddle) {
                renderBeam(plugin, lasers, player, profile, LaserStart.MIDDLE);
            }
            if (renderRight) {
                renderBeam(plugin, lasers, player, profile, LaserStart.RIGHT);
            }
        }

        protected abstract void renderBeam(
                Plugin plugin,
                Lasers lasers,
                Player player,
                LaserProfile profile,
                LaserStart laserStart
        );

        protected BeamTraceResult traceAndApply(
                Lasers lasers,
                Player player,
                LaserStart laserStart,
                LaserProfile profile,
                boolean applyImpact
        ) {
            BeamTraceResult result = Lasers.traceBeam(player, laserStart);
            if (applyImpact) {
                if (result.hitEntity() != null) {
                    lasers.applyHitEffects(result.hitEntity(), player, profile);
                } else if (result.impactLocation() != null) {
                    lasers.applyBlockImpactEffects(result.impactLocation(), player, profile);
                }
            }
            return result;
        }
    }

    public static class LaserBeamRenderProfile extends LaserRenderProfile {

        public LaserBeamRenderProfile(
                Material material,
                boolean renderLeft,
                boolean renderMiddle,
                boolean renderRight
        ) {
            super(material, renderLeft, renderMiddle, renderRight);
        }

        @Override
        protected void renderBeam(
                Plugin plugin,
                Lasers lasers,
                Player player,
                LaserProfile profile,
                LaserStart laserStart
        ) {
            BeamTraceResult initialTrace = traceAndApply(lasers, player, laserStart, profile, true);
            World world = initialTrace.origin().getWorld();
            if (world == null || initialTrace.distance() <= 0.001) {
                return;
            }

            BlockData blockData = getBlockData(material);
            BlockDisplay display = spawnBeamSegment(
                    world,
                    initialTrace.origin(),
                    initialTrace.direction(),
                    initialTrace.distance(),
                    blockData,
                    Color.RED
            );

            spawnParticlesAlongBeam(
                    world,
                    initialTrace.origin(),
                    initialTrace.direction(),
                    initialTrace.distance(),
                    profile
            );

            display.getScheduler().runDelayed(plugin, (t) -> {
                if (display.isValid()) {
                    display.remove();
                }
            }, null, 16L);
        }
    }

    public static class RicochetRenderProfile extends LaserRenderProfile {
        private final int maxBounces;
        private final boolean spawnOrbs;

        public RicochetRenderProfile(
                Material material,
                boolean renderLeft,
                boolean renderMiddle,
                boolean renderRight,
                int maxBounces,
                boolean spawnOrbs
        ) {
            super(material, renderLeft, renderMiddle, renderRight);
            this.maxBounces = Math.max(0, maxBounces);
            this.spawnOrbs = spawnOrbs;
        }

        @Override
        protected void renderBeam(
                Plugin plugin,
                Lasers lasers,
                Player player,
                LaserProfile profile,
                LaserStart laserStart
        ) {
            World world = player.getWorld();
            BlockData blockData = getBlockData(material);
            List<BeamTraceResult> segments = traceAdvancedRicochet(player, laserStart, maxBounces);
            List<BlockDisplay> displays = new ArrayList<>(segments.size());

            for (int i = 0; i < segments.size(); i++) {
                BeamTraceResult seg = segments.get(i);
                if (seg.distance() > 0.001) {
                    displays.add(spawnBeamSegment(
                            world,
                            seg.origin(),
                            seg.direction(),
                            seg.distance(),
                            blockData,
                            null
                    ));
                    spawnParticlesAlongBeam(world, seg.origin(), seg.direction(), seg.distance(), profile);
                }

                if (spawnOrbs && seg.impactLocation() != null) {
                    spawnTerminalOrb(plugin, world, seg.impactLocation(), material);
                }

                if (seg.hitEntity() != null) {
                    lasers.applyHitEffects(seg.hitEntity(), player, profile);
                } else if (i == segments.size() - 1 && seg.impactLocation() != null) {
                    lasers.applyBlockImpactEffects(seg.impactLocation(), player, profile);
                }
            }

            for (BlockDisplay display : displays) {
                display.getScheduler().runDelayed(plugin, (t) -> {
                    if (display.isValid()) {
                        display.remove();
                    }
                }, null, 16L);
            }
        }
    }

    public static class LightningRenderProfile extends LaserRenderProfile {

        public LightningRenderProfile(
                Material material,
                boolean renderLeft,
                boolean renderMiddle,
                boolean renderRight
        ) {
            super(material, renderLeft, renderMiddle, renderRight);
        }

        @Override
        protected void renderBeam(
                Plugin plugin,
                Lasers lasers,
                Player player,
                LaserProfile profile,
                LaserStart laserStart
        ) {
            BlockData blockData = getBlockData(material);
            new BukkitRunnable() {
                private final List<BlockDisplay> currentDisplays = new ArrayList<>();
                private long stepCount = 0L;
                private static final long MAX_STEPS = 5L;

                @Override
                public void run() {
                    clearDisplays();
                    if (!player.isOnline() || this.stepCount >= MAX_STEPS) {
                        this.cancel();
                        return;
                    }

                    BeamTraceResult trace = traceAndApply(lasers, player, laserStart, profile, this.stepCount == 0L);
                    Location start = trace.origin();
                    Vector direction = trace.direction();
                    double totalLength = trace.distance();
                    World world = player.getWorld();
                    if (this.stepCount == 0L) {
                        spawnParticlesAlongBeam(world, start, direction, totalLength, profile);
                    }

                    double segmentLength = 1.0;
                    int segments = (int) Math.max(1.0, totalLength / segmentLength);
                    Location currentLoc = start.clone();
                    Vector dirNormalized = direction.clone().normalize();
                    Vector perp1 = computeRightVector(dirNormalized);
                    Vector perp2 = dirNormalized.clone().crossProduct(perp1).normalize();

                    for (int i = 0; i < segments; ++i) {
                        double currentSegLen = segmentLength;
                        if (i == segments - 1) {
                            currentSegLen = totalLength - (double) i * segmentLength;
                            if (currentSegLen <= 0.0) {
                                break;
                            }
                        }

                        Location nextLoc;
                        if (i == segments - 1) {
                            nextLoc = start.clone().add(dirNormalized.clone().multiply(totalLength));
                        } else {
                            double jitterAmount = 0.35;
                            double j1 = (Math.random() - 0.5) * jitterAmount;
                            double j2 = (Math.random() - 0.5) * jitterAmount;
                            nextLoc = currentLoc.clone()
                                    .add(dirNormalized.clone().multiply(currentSegLen))
                                    .add(perp1.clone().multiply(j1))
                                    .add(perp2.clone().multiply(j2));
                        }

                        Vector segDir = nextLoc.toVector().subtract(currentLoc.toVector());
                        double segLen = segDir.length();
                        if (segLen > 0.001) {
                            segDir.multiply(1.0 / segLen);
                            this.currentDisplays.add(spawnBeamSegment(
                                    world,
                                    currentLoc,
                                    segDir,
                                    segLen,
                                    blockData,
                                    null
                            ));
                        }

                        currentLoc = nextLoc;
                    }

                    ++this.stepCount;
                }

                private void clearDisplays() {
                    for (BlockDisplay d : this.currentDisplays) {
                        if (d.isValid()) {
                            d.remove();
                        }
                    }
                    this.currentDisplays.clear();
                }
            }.runTaskTimer(plugin, 0L, 2L);
        }
    }

    public static class SpiralRenderProfile extends LaserRenderProfile {
        private final boolean reverse;

        public SpiralRenderProfile(
                Material material,
                boolean renderLeft,
                boolean renderMiddle,
                boolean renderRight,
                boolean reverse
        ) {
            super(material, renderLeft, renderMiddle, renderRight);
            this.reverse = reverse;
        }

        @Override
        protected void renderBeam(
                Plugin plugin,
                Lasers lasers,
                Player player,
                LaserProfile profile,
                LaserStart laserStart
        ) {
            BlockData blockData = getBlockData(material);
            final Set<BlockDisplay> currentDisplays = ConcurrentHashMap.newKeySet();
            final AtomicLong stepCount = new AtomicLong(0L);
            final long MAX_STEPS = 6L;

            Runnable clearDisplays = () -> {
                for (BlockDisplay d : currentDisplays) {
                    d.getScheduler().run(plugin, t -> {
                        if (d.isValid()) {
                            d.remove();
                        }
                    }, null);
                }
                currentDisplays.clear();
            };

// Note: Folia requires initialDelayTicks >= 1 (0L throws IllegalArgumentException)
            player.getScheduler().runAtFixedRate(plugin, task -> {
                clearDisplays.run();

                long currentStep = stepCount.get();
                if (!player.isOnline() || currentStep >= MAX_STEPS) {
                    task.cancel();
                    return;
                }

                BeamTraceResult trace = traceAndApply(lasers, player, laserStart, profile, currentStep == 0L);
                Location start = trace.origin();
                Vector direction = trace.direction();
                double totalLength = trace.distance();
                World world = player.getWorld();

                if (currentStep == 0L) {
                    spawnParticlesAlongBeam(world, start, direction, totalLength, profile);
                }

                double segmentLength = 0.5;
                int segments = (int) Math.max(1.0, totalLength / segmentLength);
                Vector dirNormalized = direction.clone().normalize();
                Vector perp1 = computeRightVector(dirNormalized);
                Vector perp2 = dirNormalized.clone().crossProduct(perp1).normalize();
                double radius = 0.55;
                double turnsPerBlock = 0.3;
                double turnSign = reverse ? -1.0 : 1.0;
                double phaseShift = (double) currentStep * 0.15 * turnSign;
                Location prevLoc = start.clone();

                for (int i = 1; i <= segments; ++i) {
                    double s = Math.min(totalLength, (double) i * segmentLength);
                    double angle = s * turnsPerBlock * Math.PI * 2.0 * turnSign + phaseShift;
                    double xOffset = Math.cos(angle) * radius;
                    double yOffset = Math.sin(angle) * radius;
                    Location nextLoc = start.clone()
                            .add(dirNormalized.clone().multiply(s))
                            .add(perp1.clone().multiply(xOffset))
                            .add(perp2.clone().multiply(yOffset));
                    Vector segDir = nextLoc.toVector().subtract(prevLoc.toVector());
                    double segLen = segDir.length();

                    if (segLen > 0.001) {
                        segDir.multiply(1.0 / segLen);
                        Location spawnLoc = prevLoc.clone();
                        Vector finalSegDir = segDir.clone();

                        // Spawn on the target location's region thread in case the beam crosses region borders
                        Bukkit.getRegionScheduler().run(plugin, spawnLoc, regionTask -> {
                            BlockDisplay display = spawnBeamSegment(
                                    world,
                                    spawnLoc,
                                    finalSegDir,
                                    segLen,
                                    blockData,
                                    null
                            );
                            if (display != null) {
                                currentDisplays.add(display);
                            }
                        });
                    }

                    prevLoc = nextLoc;
                    if (s >= totalLength) {
                        break;
                    }
                }

                stepCount.incrementAndGet();
            }, clearDisplays, 1L, 2L);
        }
    }

    public static class DoubleHelixRenderProfile extends LaserRenderProfile {

        public DoubleHelixRenderProfile(
                Material material,
                boolean renderLeft,
                boolean renderMiddle,
                boolean renderRight
        ) {
            super(material, renderLeft, renderMiddle, renderRight);
        }

        @Override
        protected void renderBeam(
                Plugin plugin,
                Lasers lasers,
                Player player,
                LaserProfile profile,
                LaserStart laserStart
        ) {
            BlockData blockData = getBlockData(material);
            final Set<BlockDisplay> currentDisplays = ConcurrentHashMap.newKeySet();
            final AtomicLong stepCount = new AtomicLong(0L);
            final long MAX_STEPS = 6L;

            Runnable clearDisplays = () -> {
                for (BlockDisplay d : currentDisplays) {
                    d.getScheduler().run(plugin, t -> {
                        if (d.isValid()) {
                            d.remove();
                        }
                    }, null);
                }
                currentDisplays.clear();
            };

            player.getScheduler().runAtFixedRate(plugin, task -> {
                clearDisplays.run();

                long currentStep = stepCount.get();
                if (!player.isOnline() || currentStep >= MAX_STEPS) {
                    task.cancel();
                    return;
                }

                BeamTraceResult trace = traceAndApply(lasers, player, laserStart, profile, currentStep == 0L);
                Location start = trace.origin();
                Vector direction = trace.direction();
                double totalLength = trace.distance();
                World world = player.getWorld();

                if (currentStep == 0L) {
                    spawnParticlesAlongBeam(world, start, direction, totalLength, profile);
                }

                double segmentLength = 0.5;
                int segments = (int) Math.max(1.0, totalLength / segmentLength);
                Vector dirNormalized = direction.clone().normalize();
                Vector perp1 = computeRightVector(dirNormalized);
                Vector perp2 = dirNormalized.clone().crossProduct(perp1).normalize();
                double radius = 0.45;
                double turnsPerBlock = 0.25;
                double phaseShift = (double) currentStep * 0.12;

                for (int strand = 0; strand < 2; ++strand) {
                    double strandSign = strand == 0 ? 1.0 : -1.0;
                    double strandPhase = phaseShift * strandSign + (strand == 0 ? 0.0 : Math.PI);
                    Location prevLoc = start.clone();

                    for (int i = 1; i <= segments; ++i) {
                        double s = Math.min(totalLength, (double) i * segmentLength);
                        double angle = s * turnsPerBlock * Math.PI * 2.0 * strandSign + strandPhase;
                        double xOffset = Math.cos(angle) * radius;
                        double yOffset = Math.sin(angle) * radius;
                        Location nextLoc = start.clone()
                                .add(dirNormalized.clone().multiply(s))
                                .add(perp1.clone().multiply(xOffset))
                                .add(perp2.clone().multiply(yOffset));
                        Vector segDir = nextLoc.toVector().subtract(prevLoc.toVector());
                        double segLen = segDir.length();

                        if (segLen > 0.001) {
                            segDir.multiply(1.0 / segLen);
                            Location spawnLoc = prevLoc.clone();
                            Vector finalSegDir = segDir.clone();

                            Bukkit.getRegionScheduler().run(plugin, spawnLoc, regionTask -> {
                                BlockDisplay display = spawnBeamSegment(
                                        world,
                                        spawnLoc,
                                        finalSegDir,
                                        segLen,
                                        blockData,
                                        null
                                );
                                if (display != null) {
                                    currentDisplays.add(display);
                                }
                            });
                        }

                        prevLoc = nextLoc;
                        if (s >= totalLength) {
                            break;
                        }
                    }
                }

                stepCount.incrementAndGet();
            }, clearDisplays, 1L, 2L);
        }
    }

    public static class WaveRenderProfile extends LaserRenderProfile {

        public WaveRenderProfile(
                Material material,
                boolean renderLeft,
                boolean renderMiddle,
                boolean renderRight
        ) {
            super(material, renderLeft, renderMiddle, renderRight);
        }

        @Override
        protected void renderBeam(
                Plugin plugin,
                Lasers lasers,
                Player player,
                LaserProfile profile,
                LaserStart laserStart
        ) {
            BlockData blockData = getBlockData(material);
            final Set<BlockDisplay> currentDisplays = ConcurrentHashMap.newKeySet();
            final AtomicLong stepCount = new AtomicLong(0L);
            final long MAX_STEPS = 6L;

            Runnable clearDisplays = () -> {
                for (BlockDisplay d : currentDisplays) {
                    d.getScheduler().run(plugin, t -> {
                        if (d.isValid()) {
                            d.remove();
                        }
                    }, null);
                }
                currentDisplays.clear();
            };

            player.getScheduler().runAtFixedRate(plugin, task -> {
                clearDisplays.run();

                long currentStep = stepCount.get();
                if (!player.isOnline() || currentStep >= MAX_STEPS) {
                    task.cancel();
                    return;
                }

                BeamTraceResult trace = traceAndApply(lasers, player, laserStart, profile, currentStep == 0L);
                Location start = trace.origin();
                Vector direction = trace.direction();
                double totalLength = trace.distance();
                World world = player.getWorld();

                if (currentStep == 0L) {
                    spawnParticlesAlongBeam(world, start, direction, totalLength, profile);
                }

                double segmentLength = 0.5;
                int segments = (int) Math.max(1.0, totalLength / segmentLength);
                Vector dirNormalized = direction.clone().normalize();
                Vector perp1 = computeRightVector(dirNormalized);
                Vector perp2 = dirNormalized.clone().crossProduct(perp1).normalize();
                double waveAmplitude = 0.5;
                double waveFrequency = 0.4;
                double timePhase = (double) currentStep * 0.25;
                Location prevLoc = start.clone();

                for (int i = 1; i <= segments; ++i) {
                    double s = Math.min(totalLength, (double) i * segmentLength);
                    double xOffset = Math.sin(s * waveFrequency + timePhase) * waveAmplitude;
                    double yOffset = Math.cos(s * waveFrequency * 0.8 - timePhase) * waveAmplitude;
                    Location nextLoc = start.clone()
                            .add(dirNormalized.clone().multiply(s))
                            .add(perp1.clone().multiply(xOffset))
                            .add(perp2.clone().multiply(yOffset));
                    Vector segDir = nextLoc.toVector().subtract(prevLoc.toVector());
                    double segLen = segDir.length();

                    if (segLen > 0.001) {
                        segDir.multiply(1.0 / segLen);
                        Location spawnLoc = prevLoc.clone();
                        Vector finalSegDir = segDir.clone();

                        Bukkit.getRegionScheduler().run(plugin, spawnLoc, regionTask -> {
                            BlockDisplay display = spawnBeamSegment(
                                    world,
                                    spawnLoc,
                                    finalSegDir,
                                    segLen,
                                    blockData,
                                    null
                            );
                            if (display != null) {
                                currentDisplays.add(display);
                            }
                        });
                    }

                    prevLoc = nextLoc;
                    if (s >= totalLength) {
                        break;
                    }
                }

                stepCount.incrementAndGet();
            }, clearDisplays, 1L, 2L);
        }
    }

    public static class PulsarRenderProfile extends LaserRenderProfile {

        public PulsarRenderProfile(
                Material material,
                boolean renderLeft,
                boolean renderMiddle,
                boolean renderRight
        ) {
            super(material, renderLeft, renderMiddle, renderRight);
        }

        @Override
        protected void renderBeam(
                Plugin plugin,
                Lasers lasers,
                Player player,
                LaserProfile profile,
                LaserStart laserStart
        ) {
            BlockData blockData = getBlockData(material);
            final Set<BlockDisplay> currentDisplays = ConcurrentHashMap.newKeySet();
            final AtomicLong stepCount = new AtomicLong(0L);
            final long MAX_STEPS = 6L;

            Runnable clearDisplays = () -> {
                for (BlockDisplay d : currentDisplays) {
                    d.getScheduler().run(plugin, t -> {
                        if (d.isValid()) {
                            d.remove();
                        }
                    }, null);
                }
                currentDisplays.clear();
            };

            player.getScheduler().runAtFixedRate(plugin, task -> {
                clearDisplays.run();

                long currentStep = stepCount.get();
                if (!player.isOnline() || currentStep >= MAX_STEPS) {
                    task.cancel();
                    return;
                }

                BeamTraceResult trace = traceAndApply(lasers, player, laserStart, profile, currentStep == 0L);
                Location start = trace.origin();
                Vector direction = trace.direction();
                double totalLength = trace.distance();
                World world = player.getWorld();

                if (currentStep == 0L) {
                    spawnParticlesAlongBeam(world, start, direction, totalLength, profile);
                }

                double dashLength = 1.0;
                double gapLength = 0.6;
                double period = dashLength + gapLength;
                double travelOffset = ((double) currentStep * 0.3) % period;
                Vector dirNormalized = direction.clone().normalize();

                for (double currentS = -period + travelOffset; currentS < totalLength; currentS += period) {
                    double startS = Math.max(0.0, currentS);
                    double endS = Math.min(totalLength, currentS + dashLength);
                    if (endS > startS) {
                        Location segStart = start.clone().add(dirNormalized.clone().multiply(startS));
                        double segLen = endS - startS;

                        if (segLen > 0.001) {
                            Location spawnLoc = segStart.clone();
                            Vector finalDir = dirNormalized.clone();

                            Bukkit.getRegionScheduler().run(plugin, spawnLoc, regionTask -> {
                                BlockDisplay display = spawnBeamSegment(
                                        world,
                                        spawnLoc,
                                        finalDir,
                                        segLen,
                                        blockData,
                                        null
                                );
                                if (display != null) {
                                    currentDisplays.add(display);
                                }
                            });
                        }
                    }
                }

                stepCount.incrementAndGet();
            }, clearDisplays, 1L, 2L);
        }
    }

    public enum LaserStart {
        LEFT,
        RIGHT,
        MIDDLE
    }

    public record BeamTraceResult(
            Location origin,
            Vector direction,
            double distance,
            @Nullable LivingEntity hitEntity,
            @Nullable Location impactLocation,
            @Nullable Vector hitNormal
    ) {
    }
}
