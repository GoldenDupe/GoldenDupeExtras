package xyz.goldendupe.gd_extras.listeners;

import bet.astral.fluffy.FluffyCombat;
import bet.astral.fluffy.api.events.death.CombatDeathEvent;
import bet.astral.fluffy.api.statistic.Statistic;
import bet.astral.fluffy.api.statistic.StatisticAccount;
import bet.astral.fluffy.api.statistic.Statistics;
import bet.astral.messenger.v2.component.ComponentType;
import bet.astral.messenger.v2.info.MessageInfoBuilder;
import bet.astral.messenger.v2.placeholder.collection.PlaceholderList;
import bet.astral.messenger.v2.translation.TranslationKey;
import bet.astral.messenger.v3.minecraft.paper.PaperMessenger;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import me.antritus.materialism.Materialism;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Display;
import org.bukkit.entity.Item;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.Nullable;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;
import xyz.goldendupe.gd_extras.DataFlags;
import xyz.goldendupe.gd_extras.GoldenDupe;
import xyz.goldendupe.gd_extras.economy.Causes;
import xyz.goldendupe.gd_extras.messenger.GoldenPlaceholderManager;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static xyz.goldendupe.gd_extras.utils.HeadUtils.updateHeadNoFetch;

public class DeathHeadListener implements GDListener, Listener {
    private static FluffyCombat fluffyCombat;
    private static GoldenDupe goldenDupe;

    private static final double BASE_REWARD_MIN = 25.0;
    private static final double BASE_REWARD_MAX = 75.0;
    private static final float INSTANT_REWARD_SHARE = 0.1f;
    private static final float MIN_MULTIPLIER = 0.05f;
    private static final float MAX_MULTIPLIER = 15.0f;

    /**
     * Positive multipliers stack additively on top of the 1.0x base.
     * Negative multipliers act as percentage reductions (e.g. -0.25f = -25% of total)
     * so death streaks dampen even high-kill victims and prevent alt-farming.
     */
    public static List<Multipliers> MULTIPLIERS = new ArrayList<>(List.of(
            new Multipliers(
                    Statistics.KILLS_GLOBAL,
                    new RangeMultiplier(1, 10,      0.05f,  0.25f),
                    new RangeMultiplier(10, 50,     0.25f,  0.75f),
                    new RangeMultiplier(50, 150,    0.75f,  1.50f),
                    new RangeMultiplier(150, 500,   1.50f,  2.75f),
                    new RangeMultiplier(500, 1500,  2.75f,  4.00f),
                    new RangeMultiplier(1500, 5000, 4.00f,  5.50f)
            ),
            new Multipliers(
                    Statistics.DEATHS_GLOBAL,
                    new RangeMultiplier(10, 50,     -0.03f, -0.10f),
                    new RangeMultiplier(50, 200,    -0.10f, -0.20f),
                    new RangeMultiplier(200, 1000,  -0.20f, -0.30f),
                    new RangeMultiplier(1000, 5000, -0.30f, -0.40f)
            ),
            new Multipliers(
                    Statistics.STREAK_KILLS,
                    new RangeMultiplier(2, 5,       0.20f,  0.65f),
                    new RangeMultiplier(5, 15,      0.65f,  1.85f),
                    new RangeMultiplier(15, 35,     1.85f,  3.50f),
                    new RangeMultiplier(35, 75,     3.50f,  5.50f),
                    new RangeMultiplier(75, 200,    5.50f,  8.00f)
            ),
            new Multipliers(
                    Statistics.STREAK_DEATHS,
                    new RangeMultiplier(2, 4,       -0.15f, -0.35f),
                    new RangeMultiplier(4, 8,       -0.35f, -0.65f),
                    new RangeMultiplier(8, 15,      -0.65f, -0.85f),
                    new RangeMultiplier(15, 30,     -0.85f, -0.95f)
            ),
            new Multipliers(
                    Statistics.KILLS_NAKED_PLAYER_SINCE_DEATH,
                    new RangeMultiplier(1, 5,       0.15f,  0.60f),
                    new RangeMultiplier(5, 20,      0.60f,  1.75f),
                    new RangeMultiplier(20, 50,     1.75f,  3.00f),
                    new RangeMultiplier(50, 150,    3.00f,  4.50f)
            )
    ));

    public DeathHeadListener(GoldenDupe goldenDupe) {
        this.goldenDupe = goldenDupe;
        fluffyCombat = FluffyCombat.getPlugin(FluffyCombat.class);
    }

    @Override
    public GoldenDupe goldenDupe() {
        return goldenDupe;
    }


    @EventHandler(ignoreCancelled = true)
    public void onCombatDeath(CombatDeathEvent event) {
        Player victim = event.getVictim();
        OfflinePlayer damager = event.getDamager();
        if (isSameVictim(victim, damager)) {
            return;
        }
        if (isSameIp(victim, damager)) {
            return;
        }

        StatisticAccount account = fluffyCombat.getStatisticManager().get(victim.getUniqueId());
        if (account.getStatistic(Statistics.STREAK_DEATHS) >= 6) {
            return;
        }

        final double realReward = reward(victim, damager);
        double leftOverReward = instantReward(victim, damager, realReward, INSTANT_REWARD_SHARE);
        double bounty = 0;

        Head head = new Head(victim, damager, leftOverReward, bounty);

        Location loc = victim.getEyeLocation();
        drop(head, loc);
    }

    public static ItemStack createItem(Head headInfo) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);

        PlaceholderList placeholders = new PlaceholderList();
        placeholders.add(GoldenPlaceholderManager.doublePlaceholder("bounty", headInfo.bounty));
        placeholders.add(GoldenPlaceholderManager.doublePlaceholder("payout", headInfo.payout));
        placeholders.add("victim", headInfo.victim.getName());
        placeholders.add("damager", headInfo.damager.getName());
        placeholders.add(GoldenPlaceholderManager.date("date"));

        StatisticAccount account = fluffyCombat.getStatisticManager().get(headInfo.victim);
        placeholders.add("deaths", account.getStatistic(Statistics.DEATHS_GLOBAL));

        PaperMessenger messenger = GoldenDupe.instance().messenger();
        Component name = messenger.parseComponent(messenger.createMessage(TranslationKey.of("head.name")).withPlaceholders(placeholders).build(), ComponentType.CHAT);
        if (name != null) {
            head.setData(DataComponentTypes.ITEM_NAME, name);
        }

        ItemLore itemLore = messenger.itemLore(new MessageInfoBuilder(TranslationKey.of("head.description")).withPlaceholders(placeholders).build());

        head.setData(DataComponentTypes.LORE, itemLore);

        updateHeadNoFetch(head, headInfo.victim);

        head.editPersistentDataContainer(pdc -> {
                    pdc.set(DataFlags.SKULL_VALUE_PDC_KEY, headInfo.payout);
                    pdc.set(DataFlags.SKULL_BOUNTY_VALUE_PDC_KEY, headInfo.bounty);
                    pdc.set(DataFlags.SKULL_OWNER_PDC_KEY, headInfo.victim.getName());
                }
        );

        return head;
    }

    public static void drop(Head headInfo, Location loc) {
        double bounty = headInfo.bounty;
        double payout = headInfo.payout;

        PlaceholderList placeholders = new PlaceholderList();
        placeholders.add("owner", headInfo.victim.getName());
        placeholders.add(GoldenPlaceholderManager.doublePlaceholder("bounty", bounty));
        placeholders.add(GoldenPlaceholderManager.doublePlaceholder("total", bounty+payout));
        placeholders.add(GoldenPlaceholderManager.doublePlaceholder("payout", payout));

        Component bountyName = goldenDupe.messenger().parseComponent(new MessageInfoBuilder(TranslationKey.of("head.name.drop")).withPlaceholders(placeholders).build(), ComponentType.CHAT);

        headInfo.victim.getScheduler().run(goldenDupe, (t) -> {
            ItemStack itemStack = DeathHeadListener.createItem(new DeathHeadListener.Head(
                    headInfo.victim,
                    headInfo.victim,
                    payout,
                    bounty
            ));

            float startScale = 3.5f;
            float endScale = 0.5f;
            float startY = 1.5f;
            float endY = 0.25f;
            int shrinkTicks = 20; // 1 second
            int totalSpins = 2;   // Number of full 360° rotations

            // 1. Spawn the giant display head
            ItemDisplay display = loc.getWorld().spawn(loc, ItemDisplay.class, entity -> {
                entity.setItemStack(itemStack);
                entity.setGlowing(true);
                entity.customName(bountyName);
                entity.setCustomNameVisible(true);
                entity.setBillboard(Display.Billboard.FIXED); // Must be FIXED so it can visibly spin

                entity.setTransformation(new Transformation(
                        new Vector3f(0f, startY, 0f),
                        new AxisAngle4f(0f, 0f, 1f, 0f),
                        new Vector3f(startScale, startScale, startScale),
                        new AxisAngle4f()
                ));
            });

            // 2. Spin and shrink every tick, then swap for the real item
            int[] tick = {0};
            display.getScheduler().runAtFixedRate(goldenDupe, (task) -> {
                tick[0]++;
                float progress = Math.min(1.0f, (float) tick[0] / shrinkTicks);

                float currentScale = startScale + (endScale - startScale) * progress;
                float currentY = startY + (endY - startY) * progress;
                float angle = (float) (progress * Math.PI * 2 * totalSpins);

                display.setInterpolationDelay(0);
                display.setInterpolationDuration(1);
                display.setTransformation(new Transformation(
                        new Vector3f(0f, currentY, 0f),
                        new AxisAngle4f(angle, 0f, 1f, 0f), // Spin around Y-axis
                        new Vector3f(currentScale, currentScale, currentScale),
                        new AxisAngle4f()
                ));

                if (tick[0] >= shrinkTicks) {
                    task.cancel();
                    Location dropLoc = display.getLocation();
                    display.remove();

                    Item item = dropLoc.getWorld().dropItem(dropLoc, itemStack);
                    item.setGlowing(true);
                    item.customName(bountyName);
                    item.setCustomNameVisible(true);
                }
            }, null, 2L, 1L);

        }, null);
    }

    private double instantReward(final Player victim, final OfflinePlayer player, final double reward, final float takeMultiplier) {
        double modifiedReward = roundCurrency(reward * takeMultiplier);

        Materialism.instance().getEconomy().deposit(player, modifiedReward, Causes.kill(victim));

        return roundCurrency(Math.max(0.0, reward - modifiedReward));
    }

    public static float calculateMultiplier(@Nullable StatisticAccount account) {
        if (account == null) {
            return 1.0f;
        }

        float additiveBonus = 0.0f;
        float penaltyFactor = 1.0f;

        for (Multipliers multipliers : MULTIPLIERS) {
            int value = account.getStatistic(multipliers.statistic);
            float statMultiplier = multipliers.getMultiplier(value);
            if (statMultiplier >= 0.0f) {
                additiveBonus += statMultiplier;
            } else {
                penaltyFactor *= Math.clamp(1.0f + statMultiplier, 0.0f, 1.0f);
            }
        }

        float totalMultiplier = (1.0f + additiveBonus) * penaltyFactor;
        return Math.clamp(totalMultiplier, MIN_MULTIPLIER, MAX_MULTIPLIER);
    }

    public static double reward(Player victim, OfflinePlayer damager) {
        StatisticAccount account = fluffyCombat.getStatisticManager().get(victim);
        float multiplier = calculateMultiplier(account);

        final double rewardUnmodified = GoldenDupe.RANDOM.nextDouble(BASE_REWARD_MIN, BASE_REWARD_MAX);
        return roundCurrency(Math.max(0.0, rewardUnmodified * multiplier));
    }

    private static double roundCurrency(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }

    /**
     * Checks if the player is the same as the other player
     *
     * @param a first player
     * @param b second player
     * @return
     */
    private boolean isSameVictim(Player a, OfflinePlayer b) {
        if (FluffyCombat.debug) { // Check using fluffy debug
            return false;
        }
        return a == b;
    }

    /**
     * Compares the players net addresses to see if one is an alt account
     *
     * @param a First player
     * @param b Second player
     * @return
     */
    private boolean isSameIp(Player a, OfflinePlayer b) {
        if (FluffyCombat.debug) { // Check using fluffy debug
            return false;
        }

        // Check the player a and b address and compare them
        InetSocketAddress addrA = a.getAddress();
        if (b instanceof Player oB) {
            InetSocketAddress addrB = oB.getAddress();
            if (addrA == null || addrB == null) return false;
            return addrA.getAddress().getHostAddress().equals(addrB.getAddress().getHostAddress());
        }
        return false;
    }

    public static class Head {
        private final Player victim;
        private final OfflinePlayer damager;
        private final double payout;
        private final double bounty;

        public Head(Player victim, OfflinePlayer damager, double payout, double bounty) {
            this.victim = victim;
            this.damager = damager;
            this.payout = payout;
            this.bounty = bounty;
        }
    }

    public static class Multipliers {
        private final Statistic statistic;
        private final List<RangeMultiplier> multipliers;
        @Nullable
        private final RangeMultiplier highestRange;

        public Multipliers(Statistic statistic, RangeMultiplier... multipliers) {
            this.statistic = statistic;
            this.multipliers = List.of(multipliers);
            this.highestRange = this.multipliers.stream()
                    .max(Comparator.comparingInt(range -> range.to))
                    .orElse(null);
        }

        public boolean hasAnythingInRange(int value) {
            return getInRange(value) != null;
        }

        @Nullable
        public RangeMultiplier getInRange(int value) {
            return multipliers.stream().filter(multiplier -> multiplier.isWithinRange(value)).findFirst().orElse(null);
        }

        public float getMultiplier(int value) {
            RangeMultiplier inRange = getInRange(value);
            if (inRange != null) {
                return inRange.getMultiplier(value);
            }
            if (highestRange != null && value > highestRange.to) {
                return highestRange.maxMultiplier;
            }
            return 0.0f;
        }
    }

    public static class RangeMultiplier {
        private final int from;
        private final int to;
        private final float minMultiplier;
        private final float maxMultiplier;

        public RangeMultiplier(int from, int i, float minMultiplier, float maxMultiplier) {
            this.from = from;
            to = i;
            this.minMultiplier = minMultiplier;
            this.maxMultiplier = maxMultiplier;
        }

        /**
         * Returns if the value is within the from and to range
         *
         * @param value value
         * @return is within range
         */
        public boolean isWithinRange(int value) {
            return value >= from && value <= to;
        }
        /**
         * Returns the multiplier for the value in the range. If the value is not within range then return suitable multiplier (0.0 or 1.0)
         *
         * @param value value
         * @return multiplier
         */
        public float getMultiplier(int value) {
            if (to <= from) return maxMultiplier;

            float percentage = (float) (value - from) / (float) (to - from);
            percentage = Math.clamp(percentage, 0.0f, 1.0f);
            return minMultiplier + (percentage * (maxMultiplier - minMultiplier));
        }
    }
}
