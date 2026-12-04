package xyz.goldendupe.economy.shop;

import bet.astral.guiman.clickable.Clickable;
import bet.astral.guiman.clickable.ClickableLike;
import bet.astral.guiman.gui.InventoryGUI;
import bet.astral.guiman.utils.ChestRows;
import bet.astral.messenger.v2.component.ComponentType;
import bet.astral.messenger.v2.translation.TranslationKey;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemContainerContents;
import org.bukkit.Material;
import org.bukkit.block.Container;
import org.bukkit.block.data.BlockData;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import xyz.goldendupe.GoldenDupe;
import xyz.goldendupe.command.donator.launchers.LauncherCommand;

import java.util.ArrayList;
import java.util.Arrays;

public class ShopMainMenu {
    static ShopMainMenu MAIN_MENU;
    private GoldenDupe goldenDupe;
    private final ShopPage ENCHANTMENT;
    private final ShopPage PERMISSIONS;
    private final ShopPage KITS;

    public ShopMainMenu(GoldenDupe goldenDupe) {
        this.goldenDupe = goldenDupe;

        MAIN_MENU = this;

        ArrayList<Product> enchantmentProducts = new ArrayList<>();

        enchantmentProducts.add(enchantment(Enchantment.MENDING, 250, true, false));
        enchantmentProducts.add(enchantment(Enchantment.BINDING_CURSE, 50, true, false));
        enchantmentProducts.add(enchantment(Enchantment.VANISHING_CURSE, 50, true, false));
        enchantmentProducts.add(enchantment(Enchantment.WIND_BURST, 2000, true, true));
        enchantmentProducts.add(enchantment(Enchantment.MENDING, 250, true, false));
        enchantmentProducts.add(enchantment(Enchantment.SWIFT_SNEAK, 250, true, false));
        enchantmentProducts.add(enchantment(Enchantment.SOUL_SPEED, 250, true, false));
        enchantmentProducts.add(enchantment(Enchantment.FROST_WALKER, 250, true, false));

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
                kit(TranslationKey.of("product.kit.start.name"),
                                TranslationKey.of("product.kit.start.description"),
                        50,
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
                        )
        );
    }

    public Product kit(TranslationKey title, TranslationKey description, int cost, Material... items) {
        return kit(title, description, cost, Arrays.stream(items).map(material -> {
            ItemStack item = ItemStack.of(material);
            item.setAmount(item.getMaxStackSize());
            return item;
        }).toArray(ItemStack[]::new));
    }

    public Product kit(TranslationKey title, TranslationKey description, int cost, ItemStack... items) {
        ItemStack shulker = ItemStack.of(Material.SHULKER_BOX);
        shulker.setData(DataComponentTypes.CONTAINER, ItemContainerContents.containerContents(
                Arrays.stream(items).toList()
                )
        );
        shulker.setData(DataComponentTypes.CUSTOM_NAME,
                goldenDupe.messenger().parseComponent(title, goldenDupe.messenger().getLocale(), ComponentType.CHAT));

        return Product.itemProduct(goldenDupe,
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
        }
    }

    public void open(Player player) {
        InventoryGUI.builder(ChestRows.ONE)
                .title(TranslationKey.of("shop.main-menu.title"))
                .clickable(0, shopPage(ENCHANTMENT))
                .clickable(1, shopPage(PERMISSIONS))
                .clickable(2, shopPage(KITS))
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

