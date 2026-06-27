package io.lumine.mythic.lib.util.scheduler;

public interface ScheduledTaskWrapper {
    void cancel();

    int getTaskId();

    boolean isCancelled();
}
