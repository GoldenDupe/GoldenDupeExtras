package xyz.goldendupe.command.staff;

import bet.astral.cloudplusplus.annotations.Cloud;
import bet.astral.messenger.v2.translation.TranslationKey;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;
import xyz.goldendupe.DataFlags;
import xyz.goldendupe.GoldenDupeCommandRegister;
import xyz.goldendupe.command.cloud.GDCloudCommand;
import xyz.goldendupe.utils.MemberType;

import java.util.ArrayList;
import java.util.List;

//@Cloud
public class UnhattableCommand extends GDCloudCommand {
    public UnhattableCommand(GoldenDupeCommandRegister register, PaperCommandManager.Bootstrapped<CommandSender> commandManager) {
        super(register, commandManager);
        commandManager.command(
                commandManager.commandBuilder(
                                "unhattable",
                                Description.of("Mark's player's tool as unhattable ( No hat for you )")
                        )
                        .senderType(Player.class)
                        .permission(MemberType.ADMINISTRATOR.permissionOf("unhattable"))
                        .handler(context -> {
                            Player player = context.sender();
                            ItemStack slot = player.getInventory().getItemInMainHand();

                            if (slot.isEmpty()) {
                                messenger.message(player, TranslationKey.of("unhattable.no-item"));
                                return;
                            }
                            if (slot.getPersistentDataContainer().has(DataFlags.CANNOT_BE_A_HAT_KEY_PDC_KEY)) {
                                slot.editPersistentDataContainer(pdc->pdc.remove(DataFlags.CANNOT_BE_A_HAT_KEY_PDC_KEY));
                                slot.lore(new ArrayList<>());

                                player.getInventory().setItemInMainHand(slot);
                                messenger.message(player, TranslationKey.of("unhattable.unset"));
                                return;
                            }

                            slot.editPersistentDataContainer(pdc->pdc.set(DataFlags.CANNOT_BE_A_HAT_KEY_PDC_KEY, true));
                            slot.lore(List.of(
                                    Component.text("Use /hat to equip me").color(NamedTextColor.RED)
                            ));
                            player.getInventory().setItemInMainHand(slot);
                            messenger.message(player, TranslationKey.of("unhattable.set"));
                        })
        );
    }
}
