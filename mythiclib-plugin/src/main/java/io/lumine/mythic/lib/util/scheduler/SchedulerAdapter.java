package io.lumine.mythic.lib.util.scheduler;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public interface SchedulerAdapter {

    static SchedulerAdapter get() {
        return isFolia() ? new FoliaScheduler() : new BukkitScheduler();
    }

    static boolean isFolia() {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    void runTask(@NotNull Plugin plugin, @NotNull Runnable task);

    void runTaskLater(@NotNull Plugin plugin, @NotNull Runnable task, long delay);

    ScheduledTaskWrapper scheduleTaskLater(@NotNull Plugin plugin, @NotNull Runnable task, long delay);

    ScheduledTaskWrapper runTaskTimer(@NotNull Plugin plugin, @NotNull Runnable task, long delay, long period);

    void runTaskAsynchronously(@NotNull Plugin plugin, @NotNull Runnable task);

    void runTaskAsyncLater(@NotNull Plugin plugin, @NotNull Runnable task, long delay, TimeUnit unit);

    void runTaskAsyncTimer(@NotNull Plugin plugin, @NotNull Runnable task, long delay, long period, TimeUnit unit);

    void runAtLocation(@NotNull Plugin plugin, @NotNull Location location, @NotNull Runnable task);

    void runAtLocationLater(@NotNull Plugin plugin, @NotNull Location location, @NotNull Runnable task, long delay);

    void runAtEntity(@NotNull Plugin plugin, @NotNull Entity entity, @NotNull Runnable task);

    void runAtEntityLater(@NotNull Plugin plugin, @NotNull Entity entity, @NotNull Runnable task, long delay);

    ScheduledTaskWrapper scheduleAtEntityLater(@NotNull Plugin plugin, @NotNull Entity entity, @NotNull Runnable task, long delay);

    void cancelTasks(@NotNull Plugin plugin);
}
