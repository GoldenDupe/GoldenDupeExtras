package xyz.goldendupe.gd_extras.economy.shop;

import bet.astral.messenger.v2.translation.TranslationKey;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemEnchantments;
import lombok.Getter;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.Node;
import net.luckperms.api.node.NodeType;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import xyz.goldendupe.gd_extras.DataFlags;
import xyz.goldendupe.gd_extras.GoldenDupe;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

@Getter
public class Product {
    private static final TranslationKey DESCRIPTION = TranslationKey.of("shop.product.description");
    private static GoldenDupe GOLDEN_DUPE;
    private final ShopPage.Category category;
    private final TranslationKey title;
    private final TranslationKey description;
    private final String name;
    private final double cost;
    private final ItemStack item;
    private final BiConsumer<Player, Integer> buyEffect;
    private final Function<Player, Boolean> canBuy;
    private boolean oneTimePurchase = false;

    public Product(GoldenDupe goldenDupe, ShopPage.Category category, TranslationKey title, TranslationKey description, double cost, ItemStack item, BiConsumer<Player, Integer> buyEffect, Function<Player, Boolean> canBuy) {
        GOLDEN_DUPE = goldenDupe;
        this.category = category;
        this.title = title;
        this.description = description;
        this.name = title.getKey();
        this.cost = cost;
        this.item = item;
        this.buyEffect = buyEffect;
        this.canBuy = canBuy;
    }
    public static @NonNull Product itemProduct(GoldenDupe goldenDupe, ShopPage.Category category, String name, double cost, ItemStack item) {
        return itemProduct(goldenDupe, category, name, cost, item, false);
    }
    @Contract("_, _, _, _, _, _ -> new")
    public static @NonNull Product itemProduct(GoldenDupe goldenDupe, ShopPage.Category category, TranslationKey title, TranslationKey description, double cost, ItemStack item) {
        return itemProduct(goldenDupe, category, title, description, cost, item, false);
    }

    public static @NonNull Product itemProduct(GoldenDupe goldenDupe, ShopPage.Category category, String name, double cost, ItemStack item, boolean undupable) {
        return itemProduct(goldenDupe, category, TranslationKey.of("product."+name+".name"), TranslationKey.of("product."+name+".description"), cost, item, undupable);
    }
    @Contract("_, _, _, _, _, _ -> new")
    public static @NonNull Product itemProduct(GoldenDupe goldenDupe, ShopPage.Category category, TranslationKey title, TranslationKey description, double cost, ItemStack item, boolean undupable){
        return new Product(
                goldenDupe,
                category,
                title, description,
                cost,
                item,
                (p, amount)->{
                    int newAmount = item.getAmount()* amount;
                    ItemStack clone = item.clone();
                    if (undupable){
                        clone.editPersistentDataContainer(pdc->pdc.set(DataFlags.UNDUPABLE_PDC_KEY, true));
                    }
                    clone.setAmount(newAmount);
                    HashMap<Integer, ItemStack> leftOver = p.getInventory().addItem(clone);
                    for (Map.Entry<Integer, ItemStack> entry : leftOver.entrySet()) {
                        p.getScheduler().run(goldenDupe, t->{
                            p.getWorld().dropItemNaturally(p.getLocation(),
                                    entry.getValue());
                        }, null);
                    }
                },
                p->handleCanHoldItem(p, item));
    }
    @Contract("_, _, _, _, _, _, _ -> new")
    public static @NonNull Product permissionProduct(GoldenDupe goldenDupe, ShopPage.Category category, TranslationKey title, TranslationKey description, double cost, String permission){
        Product product = new Product(
                goldenDupe,
                category,
                title,
                description,
                cost,
                ItemStack.of(Material.PAPER),
                (p, amount)->{
                    goldenDupe.luckPerms().getUserManager().modifyUser(p.getUniqueId(), (User user) -> {
                        Node node = Node.builder(permission).build();
                        user.data().add(node);
                    });
                },
                p-> goldenDupe.luckPerms().getUserManager().getUser(p.getUniqueId())
                        .getNodes(NodeType.PERMISSION)
                        .stream().noneMatch(permissionNode -> permissionNode.getPermission().equals(permission)));

        product.oneTimePurchase = true;
        return product;
    }
    public static @NonNull Product enchantedBook(GoldenDupe goldenDupe, ShopPage.Category category, TranslationKey title, TranslationKey description, double cost, Enchantment enchantment, boolean isUndupable, boolean isUndupableAfterApplying){
        ItemStack itemStack = ItemStack.of(Material.ENCHANTED_BOOK);
        itemStack.setData(DataComponentTypes.STORED_ENCHANTMENTS, ItemEnchantments.itemEnchantments()
                .add(enchantment, 1)
                .build());
        itemStack.editPersistentDataContainer(pdc->{
            if (isUndupable)
                pdc.set(DataFlags.UNDUPABLE_PDC_KEY, true);
            if (isUndupableAfterApplying)
                pdc.set(DataFlags.UNDUPABLE_AFTER_APPLYING_ENCHANTMENT_PDC_KEY, true);
        });
        return itemProduct(goldenDupe, category, title, description, cost, itemStack);
    }
    private static boolean handleCanHoldItem(Player player, ItemStack item) {
        boolean canHold = canHoldItem(player, item);
        if (!canHold){
            GOLDEN_DUPE.messenger().message(player, TranslationKey.of("shop.product.buy.not-enough-space"));
        }

        return canHold;
    }

    public static boolean canHoldItem(@NonNull Player player, ItemStack target) {
        PlayerInventory inv = player.getInventory();

        if (inv.firstEmpty() != -1) {
            return true;
        }

        for (ItemStack slotItem : inv.getStorageContents()) {
            if (slotItem != null && slotItem.isSimilar(target)) {
                int maxStack = Math.min(slotItem.getMaxStackSize(), inv.getMaxStackSize());
                if (slotItem.getAmount() + target.getAmount() <= maxStack) {
                    return true;
                }
            }
        }

        return false;
    }

}
