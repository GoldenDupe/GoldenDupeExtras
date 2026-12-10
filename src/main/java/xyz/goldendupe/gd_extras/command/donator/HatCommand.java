package xyz.goldendupe.gd_extras.command.donator;

import bet.astral.cloudplusplus.annotations.Cloud;
import bet.astral.messenger.v2.translation.TranslationKey;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;
import xyz.goldendupe.gd_extras.DataFlags;
import xyz.goldendupe.gd_extras.GoldenDupeCommandRegister;
import xyz.goldendupe.gd_extras.command.cloud.GDCloudCommand;
import xyz.goldendupe.gd_extras.utils.MemberType;

@Cloud
public class HatCommand extends GDCloudCommand {
    public HatCommand(GoldenDupeCommandRegister register, PaperCommandManager.Bootstrapped<CommandSender> commandManager) {
        super(register, commandManager);
        commandManager.command(
                commandManager.commandBuilder(
                                "hat",
                                Description.of("Sets the player's hat to the player's item")
                        )
                        .senderType(Player.class)
                        .permission(MemberType.DONATOR.permissionOf("hat"))
                        .handler(context -> {
                            Player player = context.sender();
                            ItemStack currentHelmet = player.getInventory().getHelmet();
                            ItemStack slot = player.getInventory().getItemInMainHand();

                            if (slot.isEmpty()) {
                                messenger.message(player, TranslationKey.of("hat.no-item"));
                                return;
                            }
                            if (slot.getPersistentDataContainer().has(DataFlags.CANNOT_BE_A_HAT_KEY_PDC_KEY)) {
                                messenger.message(player, TranslationKey.of("hat.incompatible"));
                                return;
                            }

                            if (currentHelmet.containsEnchantment(Enchantment.BINDING_CURSE)){
                                messenger.message(player, TranslationKey.of("hat.curse"));
                                return;
                            }

                            player.getInventory().setHelmet(slot);
                            player.getInventory().setItemInMainHand(currentHelmet);
                            messenger.message(player, TranslationKey.of("hat.success"));
                        })
        );
    }
}
