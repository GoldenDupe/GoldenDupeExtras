package xyz.goldendupe.gd_extras.utils;

import org.bukkit.Bukkit;
import xyz.goldendupe.gd_extras.GoldenDupe;

import java.util.concurrent.CompletableFuture;

@FunctionalInterface
public interface RunSync {
    static <C> void runSync(RunSync runSync){
        Bukkit.getScheduler().runTask(GoldenDupe.instance(),()->runSync.run());
    }
    static <C> void runASync(RunSync runSync){
        CompletableFuture.runAsync(runSync::run);
    }

    void run();
}

