package xyz.goldendupe.gd_extras.economy.shop;

import bet.astral.guiman.clickable.Clickable;
import bet.astral.guiman.clickable.ClickableLike;
import bet.astral.guiman.gui.InventoryGUI;
import bet.astral.guiman.gui.builders.InventoryGUIBuilder;
import bet.astral.guiman.utils.ChestRows;
import bet.astral.messenger.v2.component.ComponentType;
import bet.astral.messenger.v2.placeholder.collection.PlaceholderList;
import bet.astral.messenger.v2.translation.TranslationKey;
import lombok.Getter;
import me.antritus.materialism.Materialism;
import me.antritus.materialism.api.Economy;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;
import xyz.goldendupe.gd_extras.GoldenDupe;
import xyz.goldendupe.gd_extras.economy.Causes;
import xyz.goldendupe.gd_extras.messenger.GoldenPlaceholderManager;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
public class ShopPage {
    private final GoldenDupe goldenDupe;
    private final Category category;
    private final TranslationKey title;
    private final TranslationKey description;
    private final ArrayList<Product> products;

    public ShopPage(GoldenDupe goldenDupe, Category category, TranslationKey title, TranslationKey description, ArrayList<Product> products) {
        this.goldenDupe = goldenDupe;
        this.category = category;
        this.title = title;
        this.description = description;
        this.products = products;
    }

    public ShopPage(GoldenDupe goldenDupe, Category category, TranslationKey title, TranslationKey description, Product... products) {
        this.goldenDupe = goldenDupe;
        this.category = category;
        this.title = title;
        this.description = description;
        this.products = new ArrayList<>(List.of(products));
    }

    public void open(Player player) {
        InventoryGUIBuilder builder = null;
        ChestRows rows = null;
        if (products.size() <= 9) rows = ChestRows.TWO;
        else if (products.size() <= 18) rows = ChestRows.THREE;
        else if (products.size() <= 27) rows = ChestRows.FOUR;
        else if (products.size() <= 36) rows = ChestRows.FIVE;
        else if (products.size() <= 45) rows = ChestRows.SIX;

        assert rows != null;
        builder = InventoryGUI.builder(rows)
                .messenger(goldenDupe.messenger())
                .title(title);

        int slot = 0;
        for (Product product : products) {
            builder.clickable(slot, productClickable(product));
            slot++;
        }

        builder.clickable(rows.getSlots()-5, Clickable.builder(Material.BARRIER)
                .title(TranslationKey.of("shop.return.shop"))
                .description(TranslationKey.of("shop.return.description"))
                .actionGeneral(context->{
                    ShopMainMenu.MAIN_MENU.open(player);
                })
        );

        builder.build().open(player);
    }

    private ClickableLike productClickable(Product product) {
        ItemStack clone = ItemStack.of(product.getItem().getType());
        return Clickable.builder(clone)
                .title(product.getTitle())
                .description(TranslationKey.of("shop.product.description"))
                .placeholderGenerator(p->{
                    PlaceholderList placeholders = new PlaceholderList();
                    placeholders.add("description", goldenDupe.messenger().parseComponent(
                                    product.getDescription(),
                                    goldenDupe.messenger().getLocale(),
                                    ComponentType.CHAT
                            )
                    );
                    placeholders.add("cost", product.getCost());
                    return placeholders;
                })
                .actionGeneral(ccontext -> {
                    if (product.isOneTimePurchase()) {

                        if (!product.getCanBuy().apply(ccontext.getWho())){
                            goldenDupe.messenger().message(ccontext.getWho(), TranslationKey.of("shop.product.one-time-purchase-only"));
                            return;
                        }

                        openProductOneTimePurchaseConfirm(ccontext.getWho(), product);
                        return;
                    }
                    openProductConfirm(ccontext.getWho(), product);
                })
                ;
    }

    public void openProductOneTimePurchaseConfirm(Player player, Product product) {
        ClickableLike confirm = buyProduct(product, 1);
        InventoryGUI.builder(ChestRows.ONE)
                .messenger(goldenDupe.messenger())
                .title(product.getTitle())
                .placeholderGenerator(p -> {
                    PlaceholderList placeholders = new PlaceholderList();
                    placeholders.add("name", product.getName());

                    return placeholders;
                })
                .clickable(0, confirm)
                .clickable(1, confirm)
                .clickable(2, confirm)
                .clickable(3, confirm)
                .clickable(4, confirm)
                .clickable(5, confirm)
                .clickable(6, confirm)
                .clickable(8, Clickable.builder(Material.BARRIER)
                        .title(TranslationKey.of("shop.return.shop"))
                        .description(TranslationKey.of("shop.return.description"))
                        .actionGeneral(context -> {
                            ShopMainMenu.MAIN_MENU.open(player, product.getCategory());
                        }))
                .build()
                .open(player);
        ;
    }


    public void openProductConfirm(Player player, Product product) {
        InventoryGUI.builder(ChestRows.ONE)
                .messenger(goldenDupe.messenger())
                .title(product.getTitle())
                .placeholderGenerator(p -> {
                    PlaceholderList placeholders = new PlaceholderList();
                    placeholders.add("name", product.getName());

                    return placeholders;
                })
                .clickable(0, buyProduct(product, 1))
                .clickable(1, buyProduct(product, 8))
                .clickable(2, buyProduct(product, 16))
                .clickable(3, buyProduct(product, 32))
                .clickable(4, buyProduct(product, 64))
                .clickable(5, buyProduct(product, 128))
                .clickable(6, buyProduct(product, 192))
                .clickable(8, Clickable.builder(Material.BARRIER)
                        .title(TranslationKey.of("shop.return.shop"))
                        .description(TranslationKey.of("shop.return.description"))
                        .actionGeneral(context -> {
                            ShopMainMenu.MAIN_MENU.open(player, product.getCategory());
                        }))
                .build()
                .open(player);
        ;
    }

    private @NonNull ClickableLike buyProduct(Product product, int amount) {
        return Clickable.builder(amount >= 64 ? Material.GREEN_STAINED_GLASS : Material.GREEN_STAINED_GLASS_PANE)
                .title(TranslationKey.of("shop.product.buy.amount.title"))
                .description(TranslationKey.of("shop.product.buy.amount.description"))
                .placeholderGenerator(p -> {
                    PlaceholderList placeholders = new PlaceholderList();
                    placeholders.add(GoldenPlaceholderManager.doublePlaceholder("cost", amount * product.getCost()));
                    placeholders.add("amount", amount);

                    return placeholders;
                })
                .actionGeneral(context -> {
                    Player player = context.getWho();

                    if (!product.getCanBuy().apply(player)) {
                        return;
                    }


                    Economy economy = Materialism.instance().getEconomy();
                    double balance = economy.getBalance(player);
                    BigDecimal cost = new BigDecimal(product.getCost()).multiply(BigDecimal.valueOf(amount));
                    if (balance < cost.doubleValue()) {
                        goldenDupe.messenger().message(player, TranslationKey.of("shop.buy.not-enough-money"));
                        return;
                    }

                    economy.withdraw(player, cost.doubleValue(), Causes.buyCause(product, amount));
                    goldenDupe.messenger().message(player, TranslationKey.of("shop.buy.success"));
                    product.getBuyEffect().accept(player, amount);

                    if (product.isOneTimePurchase()) {
                        ShopMainMenu.MAIN_MENU.open(player, product.getCategory());
                    }
                })
                ;
    }

    @Getter
    public enum Category {
        ENCHANTMENT_BOOKS(Material.ENCHANTED_BOOK),
        PERMISSIONS(Material.PAPER),
        KITS(Material.RED_SHULKER_BOX),
        CUSTOM_ITEM(Material.BLAZE_ROD)

        ;
        private final Material material;

        Category(Material material) {
            this.material = material;
        }
    }
}
