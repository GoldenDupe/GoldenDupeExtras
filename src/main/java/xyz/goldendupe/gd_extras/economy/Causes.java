package xyz.goldendupe.gd_extras.economy;

import me.antritus.materialism.api.Cause;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import xyz.goldendupe.gd_extras.GoldenDupe;
import xyz.goldendupe.gd_extras.economy.shop.Product;

public final class Causes {
    public static Cause buyEnchantment(Enchantment enchantment) {
        return new Cause.BasicCause(
                "buy_enchantment",
                GoldenDupe.instance(),
                "enchantments",
                false,
                enchantment.key().asString()
        );
    }

    public static Cause sellHead(double bounty, double realMoney) {
        return new Cause.BasicCause(
                "head_sell",
                GoldenDupe.instance(),
                "enchantments",
                false,
                "Bounty: " + bounty + ", Payout: "+ realMoney
        );
    }

    public static Cause kill(Player who) {
        return new Cause.BasicCause(
                "kill_instant_payout",
                GoldenDupe.instance(),
                "enchantments",
                false,
                "Killed: " + who.getName()+ " ("+who.getUniqueId() + ")"
        );
    }

    @Contract("_, _ -> new")
    public static @NonNull Cause buyCause(@NonNull Product product, int amount) {
        return new Cause.CauseImpl(
                "buy_item",
                true,
                false,
                "goldendupe-extras",
                true,
                false,
                "/shop",
                "Bought item: " + product.getName() + ", Amount: " + amount + ", Cost Per: " + product.getCost()
        );
    }

    public static Cause firstJoin() {
        return new Cause.CauseImpl(
                "first_join",
                false,
                true,
                "goldendupe-extras",
                false,
                false,
                null,
                null
        );
    }
}
