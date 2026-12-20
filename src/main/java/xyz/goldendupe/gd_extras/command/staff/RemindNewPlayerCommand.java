package xyz.goldendupe.gd_extras.command.staff;

import bet.astral.cloudplusplus.annotations.Cloud;
import bet.astral.messenger.v2.translation.TranslationKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.bukkit.parser.PlayerParser;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;
import xyz.goldendupe.gd_extras.GoldenDupeCommandRegister;
import xyz.goldendupe.gd_extras.command.cloud.GDCloudCommand;
import xyz.goldendupe.gd_extras.utils.MemberType;

@Cloud
public class RemindNewPlayerCommand extends GDCloudCommand {
    public RemindNewPlayerCommand(GoldenDupeCommandRegister register, PaperCommandManager.Bootstrapped<CommandSender> commandManager) {
        super(register, commandManager);
        commandManager.command(
                commandManager.commandBuilder(
                                "remind-new-player",
                                Description.of("Send the new player information to the given player")
                        )
                        .permission(MemberType.STAFF.permissionOf("remind-new-player"))
                        .senderType(Player.class)
                        .argument(PlayerParser.playerComponent().name("target"))
                        .handler(context -> {
                            Player sender = context.sender();
                            OfflinePlayer player = context.get("target");

                            sender.sendMessage("Reminded.");
                            messenger.message(player, TranslationKey.of("new-player"));
                        })
        );
    }
}
