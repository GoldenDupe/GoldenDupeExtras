package xyz.goldendupe.gd_extras.command;

import bet.astral.cloudplusplus.annotations.Cloud;
import bet.astral.messenger.v2.permission.Permission;
import bet.astral.messenger.v2.placeholder.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;
import org.incendo.cloud.parser.standard.StringParser;
import xyz.goldendupe.gd_extras.GoldenDupeCommandRegister;
import xyz.goldendupe.gd_extras.command.cloud.GDCloudCommand;
import xyz.goldendupe.gd_extras.messenger.Translations;
import xyz.goldendupe.gd_extras.model.GDPlayer;
import xyz.goldendupe.gd_extras.utils.MemberType;
import xyz.goldendupe.gd_extras.utils.StringUtils;

import java.util.LinkedList;
import java.util.List;

@Cloud
public class CustomChatCommand extends GDCloudCommand {

    public CustomChatCommand(GoldenDupeCommandRegister register, PaperCommandManager.Bootstrapped<CommandSender> commandManager) {
        super(register, commandManager);
        abstractChatCommand(MemberType.ADMINISTRATOR);
        abstractChatCommand(MemberType.STAFF);
        abstractChatCommand(MemberType.DONATOR);
    }

    void abstractChatCommand(MemberType type) {

        final String name = type.name().toLowerCase();
        String group = StringUtils.properCase(type.name());

        commandManager.command(
                commandManager.commandBuilder(
                                name + "chat",
                                Description.of("Lets " + group + " send messages only other " + group + " can see."),
                                name.charAt(0) + "chat",
                                name.charAt(0)+"c"
                        )
                        .required(StringParser.stringComponent(StringParser.StringMode.GREEDY).name("chat-text"))
                        .permission(type.permissionOf("chat"))
                        .handler(context -> {

                            CommandSender sender = context.sender();
                            String message = null;
                            /*
                            if (context.optional("chat-text").isPresent())
                                message = (String) context.optional("chat-text").get();
                             */
                            message = (String) context.get("chat-text");

                            boolean hasArgs = true;
                            /*
                            if (message == null) {
                                hasArgs = false;
                                message = "";
                            }
                             */

                            if (sender instanceof Player player) {
                                if (!hasArgs) {
                                    GDPlayer gdPlayer = goldenDupe().playerDatabase().fromPlayer(player);
                                    MemberType chat = gdPlayer.getToggledChat();
                                    if (chat == type) {
                                        messenger.message(sender, Translations.get(name + ".disabled"));
                                        gdPlayer.setToggledChat(null);
                                    } else {
                                        messenger.message(sender, Translations.get(name + ".enabled"));
                                        gdPlayer.setToggledChat(type);
                                    }
                                } else {
                                    List<Placeholder> placeholders = new LinkedList<>();
                                    placeholders.add(Placeholder.legacy("message", message));
                                    placeholders.add(Placeholder.of("player", sender.getName()));

                                    messenger.broadcast(Permission.of(type.permissionOf("chat")), Translations.get(name+".chat"), placeholders);
                                }
                            } else if (sender instanceof ConsoleCommandSender) {
                                messenger.broadcast(Permission.of(type.permissionOf("chat")), Translations.get(name+".chat-console"), Placeholder.legacy("message", message));
                            }
                        })
        );

    }

}
