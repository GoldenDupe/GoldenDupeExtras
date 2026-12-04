package xyz.goldendupe.command.staff;

import bet.astral.cloudplusplus.annotations.Cloud;
import bet.astral.messenger.v2.placeholder.collection.PlaceholderList;
import bet.astral.messenger.v2.translation.Translation;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;
import org.incendo.cloud.parser.flag.CommandFlag;
import org.incendo.cloud.parser.standard.StringParser;
import org.incendo.cloud.permission.PredicatePermission;
import xyz.goldendupe.GoldenDupeCommandRegister;
import xyz.goldendupe.command.cloud.GDCloudCommand;
import xyz.goldendupe.messenger.Translations;
import xyz.goldendupe.utils.MemberType;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Cloud
public class VoteCommand extends GDCloudCommand {
    public String currentVoteIdea = null;
    public int secondsLeft = 0;
    public Set<UUID> voted = new HashSet<>();
    public int noVote;
    public int yesVote;

    public VoteCommand(GoldenDupeCommandRegister register, PaperCommandManager.Bootstrapped<CommandSender> commandManager) {
        super(register, commandManager);
        RegistrableCommand<? extends CommandSender> voteRoot = command("vote", Description.EMPTY, b -> b);

        command(voteRoot,
                "yes",
                Description.of("Voting command"),
                b -> b.senderType(Player.class)
                        .permission(MemberType.DEFAULT.cloudOf("vote")
                                .and(PredicatePermission.of(p -> !voted.contains(((Player) p).getUniqueId())))
                                .and(PredicatePermission.of(p -> currentVoteIdea != null))
                        )
                        .handler(context -> {
                            Player sender = context.sender();
                            yesVote++;
                            voted.add(sender.getUniqueId());
                            messenger.message(sender, Translations.VOTE_YES);
                        })
        ).register();
        command(voteRoot,
                "no",
                Description.of("Voting command"),
                b -> b
                        .senderType(Player.class)
                        .permission(MemberType.DEFAULT.cloudOf("vote")
                                .and(PredicatePermission.of(p -> !voted.contains(((Player) p).getUniqueId())))
                                .and(PredicatePermission.of(p -> currentVoteIdea != null))
                        )
                        .handler(context -> {
                            Player sender = context.sender();
                            noVote++;
                            voted.add(sender.getUniqueId());
                            messenger.message(sender, Translations.VOTE_NO);
                        })
        ).register();


        command(voteRoot,
                "create",
                Description.of("Voting command"),
                b -> b
                        .senderType(Player.class)
                        .permission(MemberType.ADMINISTRATOR.cloudOf("vote.create")
                                .and(PredicatePermission.of(p -> currentVoteIdea == null)))
                        .argument(StringParser.stringComponent(StringParser.StringMode.GREEDY).name("vote-idea"))
                        .handler(context -> {
                            reset();

                            currentVoteIdea = context.get("vote-idea");
                            secondsLeft = 60;

                            broadcast();

                            goldenDupe().getServer().getAsyncScheduler().runAtFixedRate(goldenDupe(),
                                    t -> {
                                        secondsLeft--;
                                        if (secondsLeft <= 0) {
                                            t.cancel();
                                            broadcastEnd();
                                            reset();
                                        }

                                        if (secondsLeft == 30 || secondsLeft == 10) {
                                            broadcast();
                                        }
                                    }, 0, 1, TimeUnit.SECONDS);
                        })
        ).register();

        command(voteRoot,
                "stop",
                Description.of("Voting command"),
                b -> b
                        .senderType(Player.class)
                        .permission(MemberType.ADMINISTRATOR.cloudOf("vote.stop"))
                        .flag(CommandFlag.builder("silent"))
                        .handler(context -> {
                            if (currentVoteIdea == null) {
                                reset();
                                return;
                            }
                            if (!context.flags().isPresent("silent")) {
                                messenger.message(context.sender(), Translations.VOTE_STOP);
                                broadcastEnd();
                            }
                            messenger.message(context.sender(), Translations.VOTE_STOP_SILENT);
                            messenger.message(context.sender(), Translations.VOTE_BROADCAST_RESULT, placeholders());
                            reset();
                        })
        ).register();
    }

    public void reset() {
        yesVote = 0;
        noVote = 0;
        currentVoteIdea = null;
        voted.clear();
    }

    public PlaceholderList placeholders() {
        PlaceholderList placeholders = new PlaceholderList();
        placeholders.add("seconds", secondsLeft);
        placeholders.add("yes", yesVote);
        placeholders.add("no", noVote);
        placeholders.add("idea", currentVoteIdea);
        return placeholders;
    }

    public void broadcast() {
        PlaceholderList placeholders = placeholders();

        messenger.broadcast(Translations.VOTE_BROADCAST_VOTING, placeholders);
    }

    public void broadcastEnd() {
        PlaceholderList placeholders = placeholders();

        messenger.broadcast(Translations.VOTE_BROADCAST_RESULT, placeholders);
    }
}