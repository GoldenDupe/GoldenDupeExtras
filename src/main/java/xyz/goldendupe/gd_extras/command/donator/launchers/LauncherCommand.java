package xyz.goldendupe.gd_extras.command.donator.launchers;

import bet.astral.cloudplusplus.annotations.Cloud;
import bet.astral.cloudplusplus.minecraft.paper.bootstrap.InitAfterBootstrap;
import bet.astral.guiman.clickable.Clickable;
import bet.astral.guiman.clickable.ClickableLike;
import bet.astral.guiman.gui.InventoryGUI;
import bet.astral.guiman.utils.ChestRows;
import bet.astral.messenger.v2.component.ComponentType;
import bet.astral.messenger.v2.placeholder.collection.PlaceholderList;
import bet.astral.messenger.v2.translation.TranslationKey;
import bet.astral.messenger.v3.minecraft.paper.PaperMessenger;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import io.papermc.paper.persistence.PersistentDataKey;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;
import xyz.goldendupe.gd_extras.GoldenDupe;
import xyz.goldendupe.gd_extras.GoldenDupeCommandRegister;
import xyz.goldendupe.gd_extras.command.cloud.GDCloudCommand;
import xyz.goldendupe.gd_extras.utils.MemberType;
import xyz.goldendupe.gd_extras.utils.StringUtils;

import java.util.HashMap;
import java.util.Map;

@Cloud
public class LauncherCommand extends GDCloudCommand implements InitAfterBootstrap, Listener {
    private static PersistentDataKey<String> LAUNCHER_TYPE_KEY = PersistentDataKey.of(NamespacedKey.fromString("goldendupe-extras:launcher-type"), PersistentDataType.STRING);
    private static final Map<String, Launcher> LAUNCHERS = new HashMap<>();
    public static Launcher FIREBALL_SPIT_LAUNCHER;
    public static Launcher FIREBALL_LAUNCHER;
    public static Launcher DRAGON_FIREBALL_LAUNCHER;
    public static Launcher EGG_LAUNCHER;
    public static Launcher WIND_CHARGE_LAUNCHER;


    public LauncherCommand(GoldenDupeCommandRegister register, PaperCommandManager.Bootstrapped<CommandSender> commandManager) {
        super(register, commandManager);

/*
        abstractLauncherCommand("wind-charge-launcher", "launcher-wind-charge");
        abstractLauncherCommand("small-fireball-launcher", "launcher-small-fireball");
        abstractLauncherCommand("fireball-launcher", "launcher-fireball");
        abstractLauncherCommand("dragon-fireball-launcher", "launcher-dragon-fireball");
        abstractLauncherCommand("egg-launcher", "launcher-egg");
 */
        command("launchers", Description.EMPTY,
                b->
                        b.senderType(Player.class)
                                .handler(this::handle)
                ).register();
    }

    public void handle(CommandContext<Player> context){
        InventoryGUI.builder(ChestRows.ONE)
                .messenger(messenger)
                .title(TranslationKey.of("launchers.menu"))
                .clickable(0, launcherClickable(FIREBALL_SPIT_LAUNCHER))
                .clickable(2, launcherClickable(FIREBALL_LAUNCHER))
                .clickable(4, launcherClickable(DRAGON_FIREBALL_LAUNCHER))
                .clickable(6, launcherClickable(EGG_LAUNCHER))
                .clickable(8, launcherClickable(WIND_CHARGE_LAUNCHER))
                .build()
                .open(context.sender());
        ;
    }
    private ClickableLike launcherClickable(Launcher launcher) {
        return Clickable.builder(launcher.material)
                .title(launcher.translationName)
                .description(TranslationKey.of("launchers.item.description"))
                .placeholderGenerator(p -> {
                    PlaceholderList placeholders = new PlaceholderList();
                    boolean permission = p.hasPermission(launcher.permission);
                    TranslationKey key = TranslationKey.of("launchers.item." + permission);
                    placeholders.add("permission", goldenDupe().messenger().parseComponent(key,
                            messenger.getLocale(),
                            ComponentType.CHAT
                    ));
                    placeholders.add("description", goldenDupe().messenger().parseComponent(launcher.description,
                            messenger.getLocale(),
                            ComponentType.CHAT
                    ));

                    return placeholders;
                })
                .actionGeneral(context -> {
                            Player player = context.getWho();
                            if (!player.hasPermission(launcher.getPermission())){
                                return;
                            }
                            player.getInventory().addItem(launcher.getItem());
                        }
                )

                ;
    }

    void abstractLauncherCommand(String name, String... aliases) {
        commandManager.command(
                commandManager.commandBuilder(
                                name,
                                Description.of("Gives you " + StringUtils.properCase("name")),
                                aliases
                        )
                        .permission(MemberType.DONATOR.cloudOf("chat"))
                        .senderType(Player.class)
                        .handler(context -> {
                            Player sender = context.sender();

                            Launcher launcher = LAUNCHERS.get(name);

                            sender.getInventory().addItem(launcher.getItem());
                        })
        );
    }


    @Override
    public void init() {
        goldenDupe().registerListener(this);

        FIREBALL_SPIT_LAUNCHER = new Launcher(
                "spit-fireball-launcher",
                NamespacedKey.fromString("goldendupe_extras:fireball_spit_launcher"),
                TranslationKey.of("launcher.spit_fireball.name"),
                TranslationKey.of("launcher.spit_fireball.description"),
                Material.RESIN_BRICK,
                100,
                MemberType.DONATOR.permissionOf("fireball_spit"),
                0.1
                ) {
            @Override
            protected EntityType getProjectile() {
                return EntityType.SMALL_FIREBALL;
            }
        };

        FIREBALL_LAUNCHER = new Launcher(
                "fireball-launcher",
                NamespacedKey.fromString("goldendupe_extras:fireball_launcher"),
                TranslationKey.of("launcher.fireball.name"),
                TranslationKey.of("launcher.fireball.description"),
                Material.BLAZE_ROD,
                50,
                MemberType.DONATOR.permissionOf("fireball"),
                1
                ) {
            @Override
            protected EntityType getProjectile() {
                return EntityType.FIREBALL;
            }
        };

        DRAGON_FIREBALL_LAUNCHER = new Launcher("dragon-fireball-launcher",
                NamespacedKey.fromString("goldendupe_extras:dragon_fireball_launcher"),
                TranslationKey.of("launcher.dragon_fireball.name"),
                TranslationKey.of("launcher.dragon_fireball.description"),
                Material.END_ROD,
                20,
                MemberType.DONATOR.permissionOf("dragon-fireball-launcher"),
                15.0
        ) {
            @Override
            protected EntityType getProjectile() {
                return EntityType.DRAGON_FIREBALL;
            }
        };

        EGG_LAUNCHER = new Launcher("egg-launcher",
                NamespacedKey.fromString("goldendupe_extras:egg_launcher"),
                TranslationKey.of("launcher.egg.name"),
                TranslationKey.of("launcher.egg.description"),
                Material.BONE,
                50,
                MemberType.DONATOR.permissionOf("egg-launcher"),
                0
                ) {
            @Override
            protected EntityType getProjectile() {
                return EntityType.EGG;
            }
        };

        WIND_CHARGE_LAUNCHER = new Launcher("wind-charge-launcher",
                NamespacedKey.fromString("goldendupe_extras:windcharge_launcher"),
                TranslationKey.of("launcher.windcharge.name"),
                TranslationKey.of("launcher.windcharge.description"),
                Material.BREEZE_ROD,
                50,
                MemberType.DONATOR.permissionOf("wind-charge-launcher"),
                3.0
                ) {
            @Override
            protected EntityType getProjectile() {
                return EntityType.BREEZE_WIND_CHARGE;
            }
        };
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        if (item == null) {
            return;
        }

        if (item.getPersistentDataContainer().has(LAUNCHER_TYPE_KEY)) {
            if (player.hasCooldown(item)){
                return;
            }
            String key = item.getPersistentDataContainer().get(LAUNCHER_TYPE_KEY);
            Launcher launcher = LAUNCHERS.get(key);
            if (launcher == null) {
                return;
            }

            if (!player.hasPermission(launcher.permission)) {
                return;
            }

            event.setCancelled(true);
            launcher.launch(player);
            player.setCooldown(item, launcher.cooldown);
        }
    }


    public static abstract class Launcher {
        private NamespacedKey id;
        @Getter
        private TranslationKey translationName;
        private TranslationKey description;
        private Material material;
        private CustomModelData customModelData;
        private int durability;
        @Getter
        private String permission;
        private int cooldown;

        public Launcher(String commandName, NamespacedKey id, TranslationKey translationName, TranslationKey description, Material material, int durability, String permission, double cooldown) {
            LAUNCHERS.put(commandName, this);
            LAUNCHERS.put(id.toString(), this);
            this.translationName = translationName;
            this.description = description;
            this.id = id;
            this.material = material;
            this.durability = durability;
            this.permission = permission;
            this.cooldown = (int) (cooldown*20);
        }

        public Launcher(String commandName, NamespacedKey id, TranslationKey translationName, TranslationKey description, Material material, CustomModelData customModelData, int durability, String permission, double cooldown) {
            LAUNCHERS.put(commandName, this);
            LAUNCHERS.put(id.toString(), this);
            this.id = id;
            this.translationName = translationName;
            this.description = description;
            this.material = material;
            this.customModelData = customModelData;
            this.durability = durability;
            this.permission = permission;
            this.cooldown = (int) (cooldown*20);
        }

        public ItemStack getItem() {
            ItemStack itemStack = new ItemStack(material);
            itemStack.editPersistentDataContainer(pdc -> {
                pdc.set(LAUNCHER_TYPE_KEY, id.toString());
            });
            itemStack.setData(DataComponentTypes.MAX_DAMAGE, durability);
            itemStack.setData(DataComponentTypes.DAMAGE, 0);

            GoldenDupe goldenDupe = GoldenDupe.instance();
            PaperMessenger paperMessenger = goldenDupe.messenger();

            Component itemTitle = paperMessenger.parseComponent(translationName, paperMessenger.getLocale(), ComponentType.CHAT);
            itemStack.setData(DataComponentTypes.ITEM_NAME, itemTitle);

            itemStack.setData(DataComponentTypes.LORE,
                    paperMessenger.itemLore(description)
            );

            return itemStack;
        }

        public final void launch(Player player) {
            Vector direction = player.getEyeLocation().getDirection().normalize();
            Projectile projectile = player.launchProjectile((Class<? extends Projectile>) getProjectile().getEntityClass(), direction.multiply(1.5));
//            projectile.setYield(2.0f);
//            projectile.setIsIncendiary(false);

        }

        protected abstract EntityType getProjectile();
    }
}
