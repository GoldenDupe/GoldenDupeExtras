package xyz.goldendupe.gd_extras.command.debug;

import bet.astral.cloudplusplus.annotations.Cloud;
import bet.astral.messenger.v2.info.MessageInfoBuilder;
import bet.astral.messenger.v2.translation.TranslationKey;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;
import org.incendo.cloud.parser.standard.StringParser;
import xyz.goldendupe.gd_extras.GoldenDupeCommandRegister;
import xyz.goldendupe.gd_extras.command.cloud.GDCloudCommand;
import xyz.goldendupe.gd_extras.utils.MemberType;

@Cloud
public class DebugCommand extends GDCloudCommand {
    public DebugCommand(GoldenDupeCommandRegister register, PaperCommandManager.Bootstrapped<CommandSender> commandManager) {
        super(register, commandManager);
        commandManager.command(
                commandManager.commandBuilder(
                                "debug-messenger",
                                Description.of("Debug Command")
                        )
                        .permission(MemberType.ADMINISTRATOR.permissionOf("debug"))
                        .senderType(Player.class)
                        .argument(StringParser.stringComponent(StringParser.StringMode.SINGLE).name("key"))
                        .handler(context -> {
                            Player sender = context.sender();
                            messenger.send(new MessageInfoBuilder(TranslationKey.of((String) context.get("key"))).withReceiver(sender));
                        })
        );
    }
}
