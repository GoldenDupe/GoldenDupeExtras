package xyz.goldendupe.gd_extras.command.economy;

import bet.astral.guiman.clickable.Clickable;
import bet.astral.guiman.gui.InventoryGUI;
import bet.astral.guiman.gui.builders.InventoryGUIBuilder;
import bet.astral.guiman.utils.ChestRows;
import bet.astral.messenger.v2.translation.TranslationKey;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.bukkit.parser.PlayerParser;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;
import org.incendo.cloud.parser.standard.DoubleParser;
import xyz.goldendupe.gd_extras.GoldenDupeCommandRegister;
import xyz.goldendupe.gd_extras.command.cloud.GDCloudCommand;

public class BountyCommand extends GDCloudCommand {
    public BountyCommand(GoldenDupeCommandRegister registerer, PaperCommandManager.Bootstrapped<CommandSender> commandManager) {
        super(registerer, commandManager);

        RegistrableCommand<? extends CommandSender> root = command("bounty", Description.of("Player bounties"), b->
                b.senderType(Player.class)
                        .handler(this::handleBase)
        );
        //        root.register();

        command(root, "set", Description.EMPTY, b->
                b.senderType(Player.class)
                        .argument(PlayerParser.playerComponent().name("who"))
                        .argument(DoubleParser.doubleComponent().parser(DoubleParser.doubleParser(0)).name("value"))
                        .handler(this::handleSet)
        );
    }

    public void handleBase(CommandContext<Player> context) {
        InventoryGUIBuilder builder = InventoryGUI.builder(ChestRows.SIX);

        builder
                .title(TranslationKey.of("bounties.menu.main"))
                .addClickable(
                        0, Clickable.builder(
                                Material.STONE
                        )
                )
        ;
    }

    public void handleSet(CommandContext<Player> context) {
    }
}
