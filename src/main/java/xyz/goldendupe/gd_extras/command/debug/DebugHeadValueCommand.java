package xyz.goldendupe.gd_extras.command.debug;

import bet.astral.cloudplusplus.annotations.Cloud;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.incendo.cloud.bukkit.parser.OfflinePlayerParser;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;
import xyz.goldendupe.gd_extras.GoldenDupeCommandRegister;
import xyz.goldendupe.gd_extras.command.cloud.GDCloudCommand;
import xyz.goldendupe.gd_extras.listeners.DeathHeadListener;
import xyz.goldendupe.gd_extras.utils.MemberType;

@Cloud
public class DebugHeadValueCommand extends GDCloudCommand {
    public DebugHeadValueCommand(GoldenDupeCommandRegister register, PaperCommandManager.Bootstrapped<CommandSender> commandManager) {
        super(register, commandManager);
        commandManager.command(
                commandManager.commandBuilder(
                                "debug-head-item",
                                Description.of("Debug Command")
                        )
                        .permission(MemberType.ADMINISTRATOR.permissionOf("debug"))
                        .senderType(Player.class)
                        .argument(OfflinePlayerParser.offlinePlayerComponent().name("damager"))
                        //.argument(DoubleParser.doubleComponent().name("bounty"))
                        .handler(context -> {
                            OfflinePlayer damager = context.get("damager");
                            Player sender = context.sender();
                            double bounty = 0;//context.get("bounty");
                            double payout = DeathHeadListener.reward(sender, damager);


                            sender.getScheduler().run(goldenDupe(), (t) -> {
                                ItemStack itemStack = DeathHeadListener.createItem(new DeathHeadListener.Head(
                                        sender,
                                        damager,
                                        payout,
                                        bounty
                                ));

                                sender.getInventory().addItem(itemStack);
                            }, null);
                        })
        );

        commandManager.command(
                commandManager.commandBuilder(
                                "debug-head-spawn",
                                Description.of("Debug Command")
                        )
                        .permission(MemberType.ADMINISTRATOR.permissionOf("debug"))
                        .senderType(Player.class)
                        .argument(OfflinePlayerParser.offlinePlayerComponent().name("damager"))
                        //.argument(DoubleParser.doubleComponent().name("bounty"))
                        .handler(context -> {
                            OfflinePlayer damager = context.get("damager");
                            Player sender = context.sender();
                            double bounty = 0;//context.get("bounty");
                            double payout = DeathHeadListener.reward(sender, damager);

                            DeathHeadListener.Head head = new DeathHeadListener.Head(
                                    sender,
                                    damager,
                                    payout,
                                    bounty
                            );

                            DeathHeadListener.drop(head, sender.getEyeLocation());
                        })
        );
    }
}