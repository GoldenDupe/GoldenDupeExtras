package xyz.goldendupe.gd_extras.command.staff;

import bet.astral.cloudplusplus.annotations.Cloud;
import bet.astral.guiman.clickable.Clickable;
import bet.astral.guiman.gui.InventoryGUI;
import bet.astral.guiman.gui.builders.InventoryGUIBuilder;
import bet.astral.guiman.utils.ChestRows;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;
import xyz.goldendupe.gd_extras.DataFlags;
import xyz.goldendupe.gd_extras.GoldenDupeCommandRegister;
import xyz.goldendupe.gd_extras.command.cloud.GDCloudCommand;
import xyz.goldendupe.gd_extras.customitems.CustomItemHandler;
import xyz.goldendupe.gd_extras.customitems.CustomItemManager;
import xyz.goldendupe.gd_extras.utils.MemberType;

@Cloud
public class CustomItems extends GDCloudCommand {
    public CustomItems(GoldenDupeCommandRegister register, PaperCommandManager.Bootstrapped<CommandSender> commandManager) {
        super(register, commandManager);
        commandManager.command(
                commandManager.commandBuilder(
                                "customitems",
                                Description.of("")
                        )
                        .senderType(Player.class)
                        .permission(MemberType.ADMINISTRATOR.permissionOf("customitems"))
                        .handler(context -> {
                            Player player = context.sender();

                            InventoryGUIBuilder builder = InventoryGUI.builder(ChestRows.SIX);

                            CustomItemManager manager = goldenDupe().customItemManager;

                            int slot = 0;
                            for (CustomItemHandler handler : manager.getAllHandlers()){
                                builder.addClickable(slot,
                                        Clickable.builder(
                                                handler.createItem()
                                        ).actionGeneral(clickContext -> {
                                                    ItemStack itemStack = handler.createItem();
                                                    itemStack.editPersistentDataContainer(pdc->pdc.set(DataFlags.UNDUPABLE_PDC_KEY, true));
                                                    clickContext.getWho().getInventory().addItem(itemStack);
                                                }));
                                slot++;
                            }

                            builder.build().open(player);
                        })
        );
    }
}
