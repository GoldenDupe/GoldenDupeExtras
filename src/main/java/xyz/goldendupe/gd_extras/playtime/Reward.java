package xyz.goldendupe.gd_extras.playtime;

import lombok.Getter;

@Getter
public class Reward {
    private final int ticksRequired;
    private final Action action;

    public Reward(int ticksRequired, Action action) {
        this.ticksRequired = ticksRequired;
        this.action = action;
    }
}
