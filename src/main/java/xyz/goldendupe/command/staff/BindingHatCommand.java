package xyz.goldendupe.command.staff;

import bet.astral.cloudplusplus.annotations.Cloud;
import bet.astral.messenger.v2.translation.TranslationKey;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;
import xyz.goldendupe.GoldenDupeCommandRegister;
import xyz.goldendupe.command.cloud.GDCloudCommand;
import xyz.goldendupe.utils.MemberType;

//@Cloud
public class BindingHatCommand extends GDCloudCommand {
    public BindingHatCommand(GoldenDupeCommandRegister register, PaperCommandManager.Bootstrapped<CommandSender> commandManager) {
        super(register, commandManager);
        commandManager.command(
                commandManager.commandBuilder(
                                "bindinghat",
                                Description.of("Mark's player's tool as unhattable ( No hat for you )")
                        )
                        .senderType(Player.class)
                        .permission(MemberType.ADMINISTRATOR.permissionOf("unhattable"))
                        .handler(context -> {
                            Player player = context.sender();
                            ItemStack slot = player.getInventory().getItemInMainHand();

                            if (slot.isEmpty()) {
                                messenger.message(player, TranslationKey.of("binding-hat.no-item"));
                                return;
                            }
                            if (slot.containsEnchantment(Enchantment.BINDING_CURSE)) {
                                slot.removeEnchantment(Enchantment.BINDING_CURSE);
                                slot.removeItemFlags(ItemFlag.HIDE_ENCHANTS);
                                player.getInventory().setItemInMainHand(slot);
                                messenger.message(player, TranslationKey.of("binding-hat.unset"));
                                return;
                            }

                            slot.addUnsafeEnchantment(Enchantment.BINDING_CURSE, 1);
                            slot.addItemFlags(ItemFlag.HIDE_ENCHANTS);
                            player.getInventory().setItemInMainHand(slot);
                            messenger.message(player, TranslationKey.of("binding-hat.set"));
                        })
        );
    }
}
