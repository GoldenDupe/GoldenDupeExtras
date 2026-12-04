package xyz.goldendupe.command.staff;

import bet.astral.cloudplusplus.annotations.Cloud;
import bet.astral.messenger.v2.info.MessageInfoBuilder;
import bet.astral.messenger.v2.translation.TranslationKey;
import com.destroystokyo.paper.profile.ProfileProperty;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.incendo.cloud.bukkit.parser.OfflinePlayerParser;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;
import xyz.goldendupe.DataFlags;
import xyz.goldendupe.GoldenDupeCommandRegister;
import xyz.goldendupe.command.cloud.GDCloudCommand;
import xyz.goldendupe.utils.HeadUtils;
import xyz.goldendupe.utils.MemberType;

@Cloud
public class SkullCommand extends GDCloudCommand {
    public SkullCommand(GoldenDupeCommandRegister register, PaperCommandManager.Bootstrapped<CommandSender> commandManager) {
        super(register, commandManager);
        commandManager.command(
                commandManager.commandBuilder(
                                "skull",
                                Description.of("Gives the player a head/skull"),
                        "head"
                        )
                        .permission(MemberType.ADMINISTRATOR.permissionOf("skull"))
                        .senderType(Player.class)
                        .argument(OfflinePlayerParser.offlinePlayerComponent().name("target"))
                        .handler(context -> {
                            Player sender = context.sender();
                            messenger.send(new MessageInfoBuilder(TranslationKey.of("head.given")).withReceiver(sender));

                            OfflinePlayer player = context.get("target");

                            ItemStack skull = ItemStack.of(Material.PLAYER_HEAD);

                            skull.editPersistentDataContainer(pdc -> {
                                pdc.set(DataFlags.UNSELLABLE_SKULL_PDC_KEY, true);
                            });

                            skull.setData(DataComponentTypes.ITEM_NAME, Component.text(player.getName()).color(NamedTextColor.YELLOW).append(Component.text("'s head")));
                            skull.setData(DataComponentTypes.LORE, ItemLore.lore()
                                    .addLine(Component.text("This item is not sellable", NamedTextColor.RED, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, TextDecoration.State.FALSE))
                            );

                            HeadUtils.updateHead(skull, player).thenAccept(updatedSkull->{
                                sender.getInventory().addItem(updatedSkull);
                            });

                        })
        );
    }
}
