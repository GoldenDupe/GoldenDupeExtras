package xyz.goldendupe.gd_extras.bounties;

import java.util.UUID;

public class Bounty {
    private final UUID bountyId;
    private final UUID playerId;
    private double amount;

    public Bounty(UUID bountyId, UUID playerId, double amount) {
        this.bountyId = bountyId;
        this.playerId = playerId;
        this.amount = amount;
    }
    public Bounty(UUID playerId, double amount) {
        this.bountyId = UUID.randomUUID();
        this.playerId = playerId;
        this.amount = amount;
    }
}
