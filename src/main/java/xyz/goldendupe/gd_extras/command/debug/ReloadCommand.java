package xyz.goldendupe.gd_extras.command.debug;

import bet.astral.cloudplusplus.annotations.Cloud;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;
import xyz.goldendupe.gd_extras.GoldenDupeCommandRegister;
import xyz.goldendupe.gd_extras.command.cloud.GDCloudCommand;
import xyz.goldendupe.gd_extras.utils.MemberType;

@Cloud
public class ReloadCommand extends GDCloudCommand {
    public ReloadCommand(GoldenDupeCommandRegister register, PaperCommandManager.Bootstrapped<CommandSender> commandManager) {
        super(register, commandManager);
        commandManager.command(
                commandManager.commandBuilder(
                                "goldendupe-extras",
                                Description.of("Debug command")
                        )
                        .literal("reload")
                        .permission(MemberType.ADMINISTRATOR.permissionOf("reload"))
                        .handler(context -> {
                            context.sender().sendMessage("RELOADING !!");
                            goldenDupe().reloadConfig();
                            goldenDupe().reloadMessengers();
                            context.sender().sendMessage("RELOADED!");
                        })
        );
    }
}
