package io.lumine.mythic.lib.data;

import io.lumine.mythic.lib.util.scheduler.ScheduledTaskWrapper;
import io.lumine.mythic.lib.util.scheduler.SchedulerAdapter;

import java.util.logging.Level;

public class AutoSaveRunnable {
    private final SynchronizedDataManager<?, ?> manager;
    private final boolean log;
    private ScheduledTaskWrapper task;

    /**
     * Minimum interval arbitrarily set to 60 seconds
     */
    private static final long MINIMUM_INTERVAL = 60;

    public AutoSaveRunnable(SynchronizedDataManager<?, ?> manager) {
        this.manager = manager;

        final var config = manager.getOwningPlugin().getConfig().getConfigurationSection("auto-save");
        log = config.getBoolean("log", false);
        final var timer = Math.max(MINIMUM_INTERVAL, config.getLong("interval", 60 * 30)) * 20;
        // This cannot run async because of events and player data loading.
        task = SchedulerAdapter.get().runTaskTimer(manager.getOwningPlugin(), this::run, timer, timer);
    }

    public void run() {
        if (log)
            manager.getOwningPlugin().getLogger().log(Level.INFO, "Autosaving " + manager.getLoaded().size() + " player datas, might take a while...");
        manager.autosave();
    }

    public void cancel() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }
}
