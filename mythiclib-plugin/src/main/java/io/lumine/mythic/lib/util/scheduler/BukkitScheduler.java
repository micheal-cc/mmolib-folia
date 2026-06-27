package io.lumine.mythic.lib.util.scheduler;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.TimeUnit;

public class BukkitScheduler implements SchedulerAdapter {

    @Override
    public void runTask(@NotNull Plugin plugin, @NotNull Runnable task) {
        Bukkit.getScheduler().runTask(plugin, task);
    }

    @Override
    public void runTaskLater(@NotNull Plugin plugin, @NotNull Runnable task, long delay) {
        Bukkit.getScheduler().runTaskLater(plugin, task, delay);
    }

    @Override
    public ScheduledTaskWrapper scheduleTaskLater(@NotNull Plugin plugin, @NotNull Runnable task, long delay) {
        BukkitTask bukkitTask = Bukkit.getScheduler().runTaskLater(plugin, task, delay);
        return new ScheduledTaskWrapper() {
            @Override
            public void cancel() {
                bukkitTask.cancel();
            }

            @Override
            public int getTaskId() {
                return bukkitTask.getTaskId();
            }

            @Override
            public boolean isCancelled() {
                return bukkitTask.isCancelled();
            }
        };
    }

    @Override
    public ScheduledTaskWrapper runTaskTimer(@NotNull Plugin plugin, @NotNull Runnable task, long delay, long period) {
        BukkitTask bukkitTask = Bukkit.getScheduler().runTaskTimer(plugin, task, delay, period);
        return new ScheduledTaskWrapper() {
            @Override
            public void cancel() {
                bukkitTask.cancel();
            }

            @Override
            public int getTaskId() {
                return bukkitTask.getTaskId();
            }

            @Override
            public boolean isCancelled() {
                return bukkitTask.isCancelled();
            }
        };
    }

    @Override
    public void runTaskAsynchronously(@NotNull Plugin plugin, @NotNull Runnable task) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, task);
    }

    @Override
    public void runTaskAsyncLater(@NotNull Plugin plugin, @NotNull Runnable task, long delay, TimeUnit unit) {
        long ticks = unit.toMillis(delay) / 50;
        Bukkit.getScheduler().runTaskLaterAsynchronously(plugin, task, ticks);
    }

    @Override
    public void runTaskAsyncTimer(@NotNull Plugin plugin, @NotNull Runnable task, long delay, long period, TimeUnit unit) {
        long delayTicks = unit.toMillis(delay) / 50;
        long periodTicks = unit.toMillis(period) / 50;
        Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, task, delayTicks, periodTicks);
    }

    @Override
    public void runAtLocation(@NotNull Plugin plugin, @NotNull Location location, @NotNull Runnable task) {
        Bukkit.getScheduler().runTask(plugin, task);
    }

    @Override
    public void runAtLocationLater(@NotNull Plugin plugin, @NotNull Location location, @NotNull Runnable task, long delay) {
        Bukkit.getScheduler().runTaskLater(plugin, task, delay);
    }

    @Override
    public void runAtEntity(@NotNull Plugin plugin, @NotNull Entity entity, @NotNull Runnable task) {
        Bukkit.getScheduler().runTask(plugin, task);
    }

    @Override
    public void runAtEntityLater(@NotNull Plugin plugin, @NotNull Entity entity, @NotNull Runnable task, long delay) {
        Bukkit.getScheduler().runTaskLater(plugin, task, delay);
    }

    @Override
    public ScheduledTaskWrapper scheduleAtEntityLater(@NotNull Plugin plugin, @NotNull Entity entity, @NotNull Runnable task, long delay) {
        BukkitTask bukkitTask = Bukkit.getScheduler().runTaskLater(plugin, task, delay);
        return new ScheduledTaskWrapper() {
            @Override
            public void cancel() {
                bukkitTask.cancel();
            }

            @Override
            public int getTaskId() {
                return bukkitTask.getTaskId();
            }

            @Override
            public boolean isCancelled() {
                return bukkitTask.isCancelled();
            }
        };
    }

    @Override
    public void cancelTasks(@NotNull Plugin plugin) {
        Bukkit.getScheduler().cancelTasks(plugin);
    }
}
