package xyz.goldendupe.gd_extras.command.economy;

import bet.astral.cloudplusplus.annotations.Cloud;
import bet.astral.cloudplusplus.minecraft.paper.bootstrap.InitAfterBootstrap;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;
import xyz.goldendupe.gd_extras.GoldenDupeCommandRegister;
import xyz.goldendupe.gd_extras.command.cloud.GDCloudCommand;
import xyz.goldendupe.gd_extras.economy.shop.ShopMainMenu;
import xyz.goldendupe.gd_extras.utils.MemberType;

@Cloud
public class ShopCommand extends GDCloudCommand implements InitAfterBootstrap {
    private ShopMainMenu shopMainMenu;

    public ShopCommand(GoldenDupeCommandRegister registerer, PaperCommandManager.Bootstrapped<CommandSender> commandManager) {
        super(registerer, commandManager);
        RegistrableCommand<? extends CommandSender> root =
                command("shop",
                        Description.of("Opens the shop"), b ->
                b.senderType(Player.class)
                        .permission(MemberType.DEFAULT.cloudOf("shop"))
                        .handler(context->{
                            shopMainMenu.open(context.sender());
                        })
        );
        root.register();
    }

    @Override
    public void init() {
        shopMainMenu = new ShopMainMenu(goldenDupe());
    }
}
