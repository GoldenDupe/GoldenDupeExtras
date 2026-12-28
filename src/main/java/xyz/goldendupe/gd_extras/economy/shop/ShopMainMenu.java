package xyz.goldendupe.gd_extras.economy.shop;

import bet.astral.guiman.clickable.Clickable;
import bet.astral.guiman.clickable.ClickableLike;
import bet.astral.guiman.gui.InventoryGUI;
import bet.astral.guiman.utils.ChestRows;
import bet.astral.messenger.v2.component.ComponentType;
import bet.astral.messenger.v2.translation.TranslationKey;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemContainerContents;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import xyz.goldendupe.gd_extras.DataFlags;
import xyz.goldendupe.gd_extras.GoldenDupe;
import xyz.goldendupe.gd_extras.command.donator.launchers.LauncherCommand;
import xyz.goldendupe.gd_extras.customitems.CustomItemHandler;
import xyz.goldendupe.gd_extras.customitems.CustomItemManager;
import xyz.goldendupe.gd_extras.customitems.enchants.GDEnchantment;
import xyz.goldendupe.gd_extras.customitems.items.*;

import java.util.ArrayList;
import java.util.Arrays;

public class ShopMainMenu {
    static ShopMainMenu MAIN_MENU;
    private GoldenDupe goldenDupe;
    private final ShopPage ENCHANTMENT;
    private final ShopPage PERMISSIONS;
    private final ShopPage KITS;
    private final ShopPage CUSTOM_ITEMS;
    public static final Product STARTER_KIT = kit(TranslationKey.of("product.kit.start.name"),
            TranslationKey.of("product.kit.start.description"),
            0,
            Material.IRON_HELMET,
            Material.IRON_CHESTPLATE,
            Material.IRON_LEGGINGS,
            Material.IRON_BOOTS,
            Material.IRON_SWORD,
            Material.IRON_AXE,
            Material.IRON_PICKAXE,
            Material.SHIELD,
            Material.COOKED_BEEF,
            Material.COBBLESTONE,
            Material.OAK_WOOD
    );

    public ShopMainMenu(GoldenDupe goldenDupe) {
        this.goldenDupe = goldenDupe;

        MAIN_MENU = this;

        ArrayList<Product> enchantmentProducts = new ArrayList<>();

        enchantmentProducts.add(enchantment(Enchantment.MENDING, 500, true, false));
        enchantmentProducts.add(enchantment(Enchantment.BINDING_CURSE, 10, true, false));
        enchantmentProducts.add(enchantment(Enchantment.VANISHING_CURSE, 10, true, false));
        enchantmentProducts.add(enchantment(Enchantment.WIND_BURST, 2000, true, true));
        enchantmentProducts.add(enchantment(Enchantment.SWIFT_SNEAK, 500, true, false));
        enchantmentProducts.add(enchantment(Enchantment.SOUL_SPEED, 500, true, false));
        enchantmentProducts.add(enchantment(Enchantment.FROST_WALKER, 500, true, false));
        enchantmentProducts.add(enchantment(GDEnchantment.ARROW_EXPLOSIVE, 6000, true, true));
        enchantmentProducts.add(enchantment(GDEnchantment.SOUL_WEIGHT, 6000, true, true));
        enchantmentProducts.add(enchantment(GDEnchantment.REACH, 6000, true, true));
        enchantmentProducts.add(enchantment(GDEnchantment.CHARGE, 6000, true, true));
        enchantmentProducts.add(enchantment(GDEnchantment.KILLING_BLOW, 6000, true, true));

        ENCHANTMENT = new ShopPage(goldenDupe,
                ShopPage.Category.ENCHANTMENT_BOOKS,
                TranslationKey.of("shop.page.enchantment.title"),
                TranslationKey.of("shop.page.enchantment.description"),
                enchantmentProducts
        );

        PERMISSIONS = new ShopPage(
                goldenDupe,
                ShopPage.Category.PERMISSIONS,
                TranslationKey.of("shop.page.permission.title"),
                TranslationKey.of("shop.page.permission.description"),
                Product.permissionProduct(goldenDupe, ShopPage.Category.PERMISSIONS,
                        LauncherCommand.FIREBALL_LAUNCHER.getTranslationName(),
                        TranslationKey.of("product.launcher.fireball-description"),
                        10000,
                        LauncherCommand.FIREBALL_LAUNCHER.getPermission()),
                Product.permissionProduct(goldenDupe, ShopPage.Category.PERMISSIONS,
                        LauncherCommand.DRAGON_FIREBALL_LAUNCHER.getTranslationName(),
                        TranslationKey.of("product.launcher.dragon_fireball-description"),
                        10000,
                        LauncherCommand.DRAGON_FIREBALL_LAUNCHER.getPermission()),
                Product.permissionProduct(goldenDupe, ShopPage.Category.PERMISSIONS,
                        LauncherCommand.EGG_LAUNCHER.getTranslationName(),
                        TranslationKey.of("product.launcher.egg-description"),
                        10000,
                        LauncherCommand.EGG_LAUNCHER.getPermission())
        );

        KITS = new ShopPage(
                goldenDupe,
                ShopPage.Category.KITS,
                TranslationKey.of("shop.page.kits.title"),
                TranslationKey.of("shop.page.kits.description"),
                STARTER_KIT,
                kit(TranslationKey.of("product.kit.enchantment.name"),
                        TranslationKey.of("product.kit.enchantment.description"),
                        500,
                        Material.ENCHANTING_TABLE,
                        Material.BOOKSHELF,
                        Material.ANVIL,
                        Material.GRINDSTONE,
                        Material.EXPERIENCE_BOTTLE,
                        Material.LAPIS_LAZULI,
                        Material.BOOK
                        )
        );

        CUSTOM_ITEMS = new ShopPage(
                goldenDupe,
                ShopPage.Category.CUSTOM_ITEM,
                TranslationKey.of("shop.page.custom_items.title"),
                TranslationKey.of("shop.page.custom_items.description"),
                customItem(DynamiteHandler.class, 250),
                customItem(GrapplingHookHandler.class, 700),
                customItem(NatureShieldHandler.class, 350),
                customItem(SonicFeatherHandler.class, 250),
                customItem(JetpackHandler.class, 250)
                );
    }

    private Product customItem(Class<? extends CustomItemHandler> clazz, double cost) {
        ItemStack itemStack = CustomItemManager.getHandler(clazz).createItem();
        itemStack.editPersistentDataContainer(pdc->pdc.set(DataFlags.UNDUPABLE_PDC_KEY, true));
        return Product.itemProduct(goldenDupe, ShopPage.
                Category.CUSTOM_ITEM,
                clazz.getSimpleName().replace("Handler", "").toLowerCase(),
                cost,
                itemStack,
                true
                );
    }

    public static Product kit(TranslationKey title, TranslationKey description, int cost, Material... items) {
        return kit(title, description, cost, Arrays.stream(items).map(material -> {
            ItemStack item = ItemStack.of(material);
            item.setAmount(item.getMaxStackSize());
            return item;
        }).toArray(ItemStack[]::new));
    }

    public static Product kit(TranslationKey title, TranslationKey description, int cost, ItemStack... items) {
        ItemStack shulker = ItemStack.of(Material.SHULKER_BOX);
        shulker.setData(DataComponentTypes.CONTAINER, ItemContainerContents.containerContents(
                Arrays.stream(items).toList()
                )
        );
        shulker.setData(DataComponentTypes.CUSTOM_NAME,
                GoldenDupe.instance().messenger().parseComponent(title, GoldenDupe.instance().messenger().getLocale(), ComponentType.CHAT));

        return Product.itemProduct(GoldenDupe.instance(),
                ShopPage.Category.KITS,
                title,
                description,
                cost,
                shulker
        );
    }

    ;

    public Product enchantment(Enchantment enchantment, double cost, boolean undupable, boolean undupableAfterAnvil) {
        return Product.enchantedBook(
                goldenDupe,
                ShopPage.Category.ENCHANTMENT_BOOKS,
                TranslationKey.of("product.enchantment." + enchantment.getKey() + ".title"),
                TranslationKey.of("product.enchantment." + enchantment.getKey() + ".description"),
                cost,
                enchantment,
                undupable,
                undupableAfterAnvil
        );
    }

    public void open(Player player, ShopPage.Category category) {
        switch (category) {
            case ENCHANTMENT_BOOKS -> {
                ENCHANTMENT.open(player);
            }
            case PERMISSIONS -> {
                PERMISSIONS.open(player);
            }
            case KITS -> {
                KITS.open(player);
            }
            case CUSTOM_ITEM -> {
                CUSTOM_ITEMS.open(player);
            }
        }
    }

    public void open(Player player) {
        InventoryGUI.builder(ChestRows.ONE)
                .title(TranslationKey.of("shop.main-menu.title"))
                .clickable(0, shopPage(ENCHANTMENT))
                .clickable(1, shopPage(PERMISSIONS))
                .clickable(2, shopPage(KITS))
                .clickable(3, shopPage(CUSTOM_ITEMS))
                .messenger(goldenDupe.messenger())
                .build().open(player);
        ;
    }

    private ClickableLike shopPage(ShopPage shopPage) {
        return Clickable.builder(shopPage.getCategory().getMaterial())
                .title(shopPage.getTitle())
                .description(shopPage.getDescription())
                .actionGeneral(context -> {
                    shopPage.open(context.getWho());
                });
    }
}

