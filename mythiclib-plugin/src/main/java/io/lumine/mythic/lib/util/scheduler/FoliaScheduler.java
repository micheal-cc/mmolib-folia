package io.lumine.mythic.lib.util.scheduler;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.TimeUnit;

public class FoliaScheduler implements SchedulerAdapter {

    @Override
    public void runTask(@NotNull Plugin plugin, @NotNull Runnable task) {
        Bukkit.getGlobalRegionScheduler().run(plugin, scheduledTask -> task.run());
    }

    @Override
    public void runTaskLater(@NotNull Plugin plugin, @NotNull Runnable task, long delay) {
        long foliaDelay = Math.max(1, delay);
        Bukkit.getGlobalRegionScheduler().runDelayed(plugin, scheduledTask -> task.run(), foliaDelay);
    }

    @Override
    public ScheduledTaskWrapper scheduleTaskLater(@NotNull Plugin plugin, @NotNull Runnable task, long delay) {
        long foliaDelay = Math.max(1, delay);
        ScheduledTask foliaTask = Bukkit.getGlobalRegionScheduler().runDelayed(plugin, scheduledTask -> task.run(), foliaDelay);
        return new ScheduledTaskWrapper() {
            @Override
            public void cancel() {
                foliaTask.cancel();
            }

            @Override
            public int getTaskId() {
                return -1;
            }

            @Override
            public boolean isCancelled() {
                return foliaTask.isCancelled();
            }
        };
    }

    @Override
    public ScheduledTaskWrapper runTaskTimer(@NotNull Plugin plugin, @NotNull Runnable task, long delay, long period) {
        long foliaDelay = Math.max(1, delay);
        ScheduledTask foliaTask = Bukkit.getGlobalRegionScheduler().runAtFixedRate(plugin, scheduledTask -> task.run(), foliaDelay, period);
        return new ScheduledTaskWrapper() {
            @Override
            public void cancel() {
                foliaTask.cancel();
            }

            @Override
            public int getTaskId() {
                return -1;
            }

            @Override
            public boolean isCancelled() {
                return foliaTask.isCancelled();
            }
        };
    }

    @Override
    public void runTaskAsynchronously(@NotNull Plugin plugin, @NotNull Runnable task) {
        Bukkit.getAsyncScheduler().runNow(plugin, scheduledTask -> task.run());
    }

    @Override
    public void runTaskAsyncLater(@NotNull Plugin plugin, @NotNull Runnable task, long delay, TimeUnit unit) {
        Bukkit.getAsyncScheduler().runDelayed(plugin, scheduledTask -> task.run(), delay, unit);
    }

    @Override
    public void runTaskAsyncTimer(@NotNull Plugin plugin, @NotNull Runnable task, long delay, long period, TimeUnit unit) {
        Bukkit.getAsyncScheduler().runAtFixedRate(plugin, scheduledTask -> task.run(), delay, period, unit);
    }

    @Override
    public void runAtLocation(@NotNull Plugin plugin, @NotNull Location location, @NotNull Runnable task) {
        Bukkit.getRegionScheduler().run(plugin, location, scheduledTask -> task.run());
    }

    @Override
    public void runAtLocationLater(@NotNull Plugin plugin, @NotNull Location location, @NotNull Runnable task, long delay) {
        long foliaDelay = Math.max(1, delay);
        Bukkit.getRegionScheduler().runDelayed(plugin, location, scheduledTask -> task.run(), foliaDelay);
    }

    @Override
    public void runAtEntity(@NotNull Plugin plugin, @NotNull Entity entity, @NotNull Runnable task) {
        entity.getScheduler().run(plugin, scheduledTask -> task.run(), null);
    }

    @Override
    public void runAtEntityLater(@NotNull Plugin plugin, @NotNull Entity entity, @NotNull Runnable task, long delay) {
        long foliaDelay = Math.max(1, delay);
        entity.getScheduler().runDelayed(plugin, scheduledTask -> task.run(), null, foliaDelay);
    }

    @Override
    public ScheduledTaskWrapper scheduleAtEntityLater(@NotNull Plugin plugin, @NotNull Entity entity, @NotNull Runnable task, long delay) {
        long foliaDelay = Math.max(1, delay);
        ScheduledTask foliaTask = entity.getScheduler().runDelayed(plugin, scheduledTask -> task.run(), null, foliaDelay);
        return new ScheduledTaskWrapper() {
            @Override
            public void cancel() {
                foliaTask.cancel();
            }

            @Override
            public int getTaskId() {
                return -1;
            }

            @Override
            public boolean isCancelled() {
                return foliaTask.isCancelled();
            }
        };
    }

    @Override
    public void cancelTasks(@NotNull Plugin plugin) {
        Bukkit.getGlobalRegionScheduler().cancelTasks(plugin);
        Bukkit.getAsyncScheduler().cancelTasks(plugin);
    }
}
