package xyz.goldendupe.gd_extras.command.economy;

import bet.astral.cloudplusplus.annotations.Cloud;
import bet.astral.messenger.v2.delay.Delay;
import bet.astral.messenger.v2.placeholder.collection.PlaceholderList;
import bet.astral.messenger.v2.translation.TranslationKey;
import me.antritus.materialism.Materialism;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;
import xyz.goldendupe.gd_extras.DataFlags;
import xyz.goldendupe.gd_extras.GoldenDupeCommandRegister;
import xyz.goldendupe.gd_extras.command.cloud.GDCloudCommand;
import xyz.goldendupe.gd_extras.economy.Causes;
import xyz.goldendupe.gd_extras.messenger.GoldenPlaceholderManager;
import xyz.goldendupe.gd_extras.utils.MemberType;

import java.util.ArrayList;
import java.util.List;

@Cloud
public class SellHeadCommand extends GDCloudCommand {
    public SellHeadCommand(GoldenDupeCommandRegister registerer, PaperCommandManager.Bootstrapped<CommandSender> commandManager) {
        super(registerer, commandManager);

        RegistrableCommand<? extends CommandSender> root = command("sell", Description.of("Player"), b->
                b.senderType(Player.class)
                        .handler(this::handle)
        );
        root.register();

        command(root, "sell-heads", Description.EMPTY, b->
                b.senderType(Player.class)
                        .permission(MemberType.DEFAULT.cloudOf("sell-head"))
                        .handler(this::handle)
        );
        command("sell-heads", Description.EMPTY, b->
                b.senderType(Player.class)
                        .permission(MemberType.DEFAULT.cloudOf("sell-head"))
                        .handler(this::handle)
        );
    }

    public void handle(CommandContext<Player> context) {
        Player player = context.sender();

        Inventory inventory = player.getInventory();

        List<ItemStack> items = new ArrayList<>();
        for (ItemStack item : inventory.getStorageContents()) {
            if (item == null || item.isEmpty()) {
                continue;
            }
            if (item.getPersistentDataContainer().has(DataFlags.UNSELLABLE_SKULL_KEY)) {
                continue;
            }
            if (item.getPersistentDataContainer().has(DataFlags.SKULL_VALUE_KEY) || item.getPersistentDataContainer().has(DataFlags.SKULL_BOUNTY_VALUE_KEY)) {
                items.add(item);
            }
        }

        if (items.isEmpty()) {
            messenger.message(player, TranslationKey.of("head.sell.none"));
            return;
        }

        double totalValue = 0;
        double totalBounty = 0;
        double totalPayout = 0;
        int heads = 0;

        for (ItemStack itemStack : items) {
            if (itemStack == null) {
                continue;
            }
            PlaceholderList placeholders = new PlaceholderList();

            String owner = itemStack.getPersistentDataContainer().get(DataFlags.SKULL_OWNER_PDC_KEY);
            placeholders.add("owner", owner);

            final double bountyValue = getBountyValue(itemStack);
            placeholders.add(GoldenPlaceholderManager.doublePlaceholder("bounty", bountyValue));
            totalBounty += bountyValue;

            final double sellValue = getSellValue(itemStack);
            placeholders.add(GoldenPlaceholderManager.doublePlaceholder("payout", sellValue));
            totalPayout += sellValue;

            final double value = sellValue + bountyValue;
            placeholders.add(GoldenPlaceholderManager.doublePlaceholder("total", value));
            totalValue += value;

            inventory.removeItem(itemStack);

            Materialism.instance().getEconomy().deposit(player, value,
                    Causes.sellHead(
                            bountyValue,
                            sellValue
                    )
                    );
//            messenger.message(player, TranslationKey.of("head.sell.sold"), placeholders);
            heads++;
        }
        PlaceholderList placeholders = new PlaceholderList();
        placeholders.add(GoldenPlaceholderManager.doublePlaceholder("payout", totalPayout));
        placeholders.add(GoldenPlaceholderManager.doublePlaceholder("total", totalValue));
        placeholders.add(GoldenPlaceholderManager.doublePlaceholder("bounty", totalBounty));
        placeholders.add("heads", heads);

        messenger.message(player, Delay.ofTicks(2), TranslationKey.of("head.sell.total"), placeholders);
    }

    double getBountyValue(ItemStack itemStack) {
        return itemStack.getPersistentDataContainer().getOrDefault(DataFlags.SKULL_BOUNTY_VALUE_PDC_KEY, 0.0D);
    }
    double getSellValue(ItemStack itemStack) {
        return itemStack.getPersistentDataContainer().getOrDefault(DataFlags.SKULL_VALUE_PDC_KEY, 0.0D);
    }
}
