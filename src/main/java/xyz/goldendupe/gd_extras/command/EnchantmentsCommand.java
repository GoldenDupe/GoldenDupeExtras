package xyz.goldendupe.gd_extras.command;

import bet.astral.cloudplusplus.annotations.Cloud;
import bet.astral.cloudplusplus.minecraft.paper.bootstrap.InitAfterBootstrap;
import bet.astral.guiman.background.Background;
import bet.astral.guiman.clickable.ClickAction;
import bet.astral.guiman.clickable.Clickable;
import bet.astral.guiman.clickable.ClickableLike;
import bet.astral.guiman.gui.InventoryGUI;
import bet.astral.guiman.gui.builders.InventoryGUIBuilder;
import bet.astral.guiman.utils.ChestRows;
import bet.astral.messenger.v2.placeholder.collection.PlaceholderList;
import bet.astral.messenger.v2.translation.TranslationKey;
import me.antritus.materialism.Materialism;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;
import xyz.goldendupe.gd_extras.DataFlags;
import xyz.goldendupe.gd_extras.GoldenDupe;
import xyz.goldendupe.gd_extras.GoldenDupeCommandRegister;
import xyz.goldendupe.gd_extras.command.cloud.GDCloudCommand;
import xyz.goldendupe.gd_extras.economy.Causes;
import xyz.goldendupe.gd_extras.messenger.Translations;
import xyz.goldendupe.gd_extras.utils.MemberType;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

//@Cloud
public class EnchantmentsCommand extends GDCloudCommand implements InitAfterBootstrap {
    private List<Entry> enchantments = new ArrayList<>();

    public EnchantmentsCommand(GoldenDupeCommandRegister register, PaperCommandManager.Bootstrapped<CommandSender> commandManager) {
        super(register, commandManager);

        commandManager.command(
                commandManager.commandBuilder(
                                "enchants",
                                Description.of("Accesses the enchantment menu."),
                                "enchantments"
                        )
                        .permission(MemberType.ADMINISTRATOR.permissionOf("enchantments"))
                        .senderType(Player.class)
                        .handler(context -> {
                            Player sender = context.sender();
                            open(sender);
                        })
        );
    }

    @Override
    public void init() {
        enchantments.addAll(List.of(
                new Entry(Enchantment.MENDING, 1, false, Material.ANVIL, 2750, 100),
                new Entry(Enchantment.BINDING_CURSE, 1, false, Material.SPIDER_EYE, 500, 100),
                new Entry(Enchantment.VANISHING_CURSE, 1, false, Material.FERMENTED_SPIDER_EYE, 500, 100),
                new Entry(Enchantment.WIND_BURST, 1, false, Material.MACE, 7500, 1.25f, Set.of(Enchantment.MENDING), Set.of()),
                new Entry(Enchantment.SWIFT_SNEAK, 3, false, Material.DIAMOND_LEGGINGS, 2000, 0.75f),
                new Entry(Enchantment.SOUL_SPEED, 3, false, Material.SOUL_SAND, 2000, 0.75f),
                new Entry(Enchantment.FROST_WALKER, 2, false, Material.ICE, 1000, 0.75f, Set.of(Enchantment.DEPTH_STRIDER), Set.of())
        ));
    }


    public void open(Player player) {
        ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (itemStack.isEmpty()) {
            messenger.message(player, TranslationKey.of("enchantments.menu.air"));
            return;
        }

        InventoryGUIBuilder guiBuilder =
                InventoryGUI.builder(ChestRows.FOUR)
                        .title(Translations.ENCHANTMENTS_MENU)
                        .background(Background.border(ChestRows.FOUR, Material.BLACK_STAINED_GLASS_PANE, Material.AIR));

        int slot = 10;
        for (Entry entry : enchantments) {
            Enchantment enchantment = entry.enchantment;
            Material material = itemStack.getType();
            if (enchantment.canEnchantItem(ItemStack.of(material))){
                guiBuilder.clickable(slot, clickable(entry, player.getInventory().getItemInMainHand()));
                slot++;
            }
        }

        if (slot == 10) {
            messenger.message(player, TranslationKey.of("enchantments.menu.cannot-enchant-current-item"));
            return;
        }


        guiBuilder.replaceItemsEachOpen();

        guiBuilder
                .messenger(messenger)
                .build().open(player);
    }

    public int getCurrentLevel(Player player, Entry entry) {
        return player.getInventory().getItemInMainHand().getEnchantmentLevel(entry.enchantment);
    }
    public int getCurrentLevel(ItemStack itemStack, Entry entry) {
        return itemStack.getEnchantmentLevel(entry.enchantment);
    }
    public ClickableLike clickable(Entry entry, ItemStack initialItem) {
        int currentEnchantmentLevel = getCurrentLevel(initialItem, entry);

        AtomicInteger currentModifiableEnchantmentLevel = new AtomicInteger(currentEnchantmentLevel);


        ClickAction action = context -> {
            Player player = context.getWho();
            ItemStack item = context.getWho().getInventory().getItemInMainHand();
            PlaceholderList placeholders = new PlaceholderList();
            placeholders.add("enchantment", entry.enchantment.description());
            placeholders.add("max_level", entry.maxLevel);

            int currentLevel = item.getEnchantmentLevel(entry.enchantment);
            placeholders.add("current_level", currentLevel);
            if (!entry.isCompatible(item)) {
                int nextLevel = currentLevel + 1;
                placeholders.add("next_level", nextLevel);
                if (nextLevel > entry.maxLevel) {
                    messenger.message(player, TranslationKey.of("enchantments.max-level-reached"), placeholders);
                    return;
                }

                double currentBalance = Materialism.instance().getEconomy().getBalance(player);
                double cost = entry.getCost(nextLevel);
                boolean canAfford = entry.hasEnoughBalance(player, nextLevel);

                placeholders.add("cost", cost);
                placeholders.add("currennt_balance", currentBalance);

                if (canAfford) {

                    item.addEnchantment(entry.enchantment, nextLevel);

                    if (entry.undupable) {
                        makeUndupable(item);
                    }

                    placeholders.add("new_level", nextLevel);
                    placeholders.add("previous_level", currentLevel);

                    if (entry.undupable) {
                        messenger.message(player, TranslationKey.of("enchantments.success.undupable"), placeholders);
                    } else {
                        messenger.message(player, TranslationKey.of("enchantments.success"), placeholders);
                    }

                    // Use materialism economy over vault
                    Materialism.instance().getEconomy().withdraw(player, cost, Causes.buyEnchantment(entry.enchantment));

                    currentModifiableEnchantmentLevel.set(item.getEnchantmentLevel(entry.enchantment));

                    context.getWho().getScheduler().runDelayed(
                            goldenDupe(),
                            t -> {
                                open(context.getWho());
                            },
                            null,
                            1
                    );
                } else {
                    messenger.message(player, TranslationKey.of("enchantments.cannot-afford"), placeholders);
                }
            }
        };


        ItemStack itemStack = new ItemStack(entry.material);

        boolean isEnchantmentConflicts = entry.isCompatible(itemStack);

        boolean isMaxLevel = currentEnchantmentLevel >= entry.maxLevel;
        TranslationKey description = TranslationKey.of("enchantments.menu.enchantment.description.max-level");
        if (!isMaxLevel) {
            if (entry.undupable) {
                description = TranslationKey.of("enchantments.menu.enchantment.description.undupable");
            } else {
                description = TranslationKey.of("enchantments.menu.enchantment.description");
            }
        }

        if (isEnchantmentConflicts) {
            description = TranslationKey.of("enchantments.menu.enchantment.description.incompatible");
        }

        return Clickable.builder(itemStack)
                .title(Translations.ENCHANTMENTS_MENU_ENCHANTMENT_NAME)
                .description(description)
                .placeholderGenerator(p -> {
                    int currentLevel = getCurrentLevel(p, entry);
                    int nextLevel = currentLevel + 1;

                    if (currentLevel >= entry.maxLevel) {
                        nextLevel = entry.maxLevel;
                    }

                    double cost = entry.getCost(nextLevel);

                    PlaceholderList placeholders = new PlaceholderList();
                    placeholders.add("enchantment", entry.enchantment.description());
                    placeholders.add("max_level", entry.maxLevel);
                    placeholders.add("current_level", currentLevel);
                    placeholders.add("next_level", nextLevel);
                    placeholders.add("enchantment_display", entry.enchantment.displayName(nextLevel));
                    placeholders.add("cost", cost);
                    return placeholders;
                })
                .actionGeneral(action);
    }

    public void makeUndupable(ItemStack itemStack) {
        itemStack.editPersistentDataContainer(pdc -> {
            pdc.set(DataFlags.UNDUPABLE_PDC_KEY, true);
        });
//        itemStack.setData(DataComponentTypes.LORE, messenger.itemLore(TranslationKey.of("undupable")));
    }

    public static class Entry {
        final Enchantment enchantment;
        final int maxLevel;
        final boolean undupable;
        final Material material;
        final double costPerLevel;
        final float costPerLevelMultiplier;
        final Set<Enchantment> incompatibleEnchantments;
        final Set<Material> supportedMaterials;

        public Entry(Enchantment enchantment, int maxLevel, boolean undupable, Material material, double costPerLevel, float costPerLevelMultiplier) {
            this(enchantment, maxLevel, undupable, material, costPerLevel, costPerLevelMultiplier, Set.of(), Set.of());
        }

        public Entry(Enchantment enchantment, int maxLevel, boolean undupable, Material material, double costPerLevel, float costPerLevelMultiplier, Set<Enchantment> incompatibleEnchantments, Set<Material> supportedMaterials) {
            this.enchantment = enchantment;
            this.maxLevel = maxLevel;
            this.undupable = undupable;
            this.material = material;
            this.costPerLevel = costPerLevel;
            this.costPerLevelMultiplier = costPerLevelMultiplier;
            this.incompatibleEnchantments = incompatibleEnchantments;
            this.supportedMaterials = supportedMaterials;
        }

        public double getCost(int level) {
            if (level >= maxLevel) {
                level = maxLevel;
            }

            float multiplier = level > 1 ? (level * costPerLevelMultiplier) : 1;

            return (int) (costPerLevel * multiplier);
        }

        public boolean hasEnoughBalance(Player player, int tier) {
            return Materialism.instance().getEconomy().has(player, getCost(tier));
        }

        public boolean isCompatible(Enchantment enchantment) {
            return incompatibleEnchantments.contains(enchantment);
        }

        public boolean isCompatible(Material material) {
            return supportedMaterials.contains(material);
        }

        public boolean isCompatible(ItemStack itemStack) {
            Set<Enchantment> itemEnchantments = itemStack.getEnchantments().keySet();
            if (!itemEnchantments.isEmpty()) {
                boolean anyIncompatible = itemEnchantments.stream().anyMatch(this::isCompatible);
                if (anyIncompatible) {
                    return false;
                }
            }

            return isCompatible(itemStack.getType());
        }
    }
}
