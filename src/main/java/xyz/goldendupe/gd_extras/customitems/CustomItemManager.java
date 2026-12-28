package xyz.goldendupe.gd_extras.customitems;

import io.github.classgraph.ClassGraph;
import io.github.classgraph.ClassInfoList;
import io.github.classgraph.ScanResult;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import xyz.goldendupe.gd_extras.DataFlags;
import xyz.goldendupe.gd_extras.GoldenDupe;

import java.lang.reflect.Constructor;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CustomItemManager implements Listener{
    private static final Map<String, CustomItemHandler> handlers = new HashMap<>();
    private final NamespacedKey itemKey;
    public static final NamespacedKey KEY_OWNED_ENTITY = new NamespacedKey("goldendupe", "custom_item_entity");

    public CustomItemManager(GoldenDupe plugin) {
        this.itemKey = new NamespacedKey(plugin, "custom_item_id");

        plugin.registerListener(this);

        try (ScanResult scanResult = new ClassGraph()
                .enableAllInfo().acceptPackages("xyz.goldendupe.gd_extras.customitems.items").scan()) {
            ClassInfoList classInfo = scanResult.getClassesImplementing(CustomItemHandler.class);
            List<String> classes = classInfo.getNames();
            for (String clazzName : classes) {
                Class<?> clazz = Class.forName(clazzName);
                Constructor<?> constructor = clazz.getDeclaredConstructor(GoldenDupe.class);
                constructor.setAccessible(true);

                CustomItemHandler handler = (CustomItemHandler) constructor.newInstance(plugin);

                if (handler instanceof Listener listener){
                    plugin.registerListener(listener);
                }
                registerHandler(handler.getClass().getSimpleName(), handler);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void registerHandler(String id, CustomItemHandler handler) {
        handlers.put(id, handler);
    }

    public CustomItemHandler getHandler(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        String id = item.getItemMeta().getPersistentDataContainer().get(itemKey, PersistentDataType.STRING);
        return handlers.get(id);
    }

    public CustomItemHandler getHandlerById(String id) {
        return handlers.get(id);
    }

    public Collection<CustomItemHandler> getAllHandlers() {
        return handlers.values();
    }

    public ItemStack tagItem(ItemStack item, String handlerName) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(itemKey, PersistentDataType.STRING, handlerName);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static CustomItemHandler getHandler(Class<? extends CustomItemHandler> clazz) {
        return handlers.get(clazz.getSimpleName());
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        if (event.getEntity().getPersistentDataContainer().has(DataFlags.PLAYER_EXPLOSION_PDC_KEY)) {
            event.blockList().clear();
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (!event.getAction().isRightClick()) return;
        var item = event.getItem();
        CustomItemHandler handler = this.getHandler(item);
        if (handler != null) {
            // Prevent vanilla block interactions/placements when using custom items
            if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
                event.setUseInteractedBlock(Event.Result.DENY);
            }
            handler.interactEvent(event.getPlayer(), event.getClickedBlock());
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        var item = event.getPlayer().getInventory().getItemInMainHand();
        CustomItemHandler handler = this.getHandler(item);
        if (handler != null && event.getRightClicked() instanceof LivingEntity living) {
            handler.interactEvent(event.getPlayer(), living);
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player player) {
            var item = player.getInventory().getItemInMainHand();
            CustomItemHandler handler = this.getHandler(item);
            if (handler != null && event.getEntity() instanceof LivingEntity living) {
                handler.attackEvent(player, living);
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        if (event.getEntity().getShooter() instanceof Player player) {
            if (event.getEntity().getPersistentDataContainer().has(KEY_OWNED_ENTITY)) {
                String id = event.getEntity().getPersistentDataContainer().get(KEY_OWNED_ENTITY, PersistentDataType.STRING);
                CustomItemHandler handler = this.getHandlerById(id);
                if (handler != null && event.getHitEntity() instanceof LivingEntity living) {
                    handler.attackEvent(player, living);
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        var item = event.getItemInHand();
        CustomItemHandler handler = this.getHandler(item);
        if (handler != null) {
            // Prevent the custom item from placing a block in the world
            event.setCancelled(true);
            handler.placeEvent(event.getPlayer(), event.getBlockPlaced());
        }
    }
}