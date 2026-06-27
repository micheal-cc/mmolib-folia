package io.lumine.mythic.lib.hologram;

import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.util.IndicatorConfig;
import io.lumine.mythic.lib.util.scheduler.ScheduledTaskWrapper;
import io.lumine.mythic.lib.util.scheduler.SchedulerAdapter;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public abstract class Hologram {

    public abstract void despawn();

    public abstract boolean isSpawned();

    public abstract void updateLocation(@NotNull Location loc);

    public void flyOut(@NotNull IndicatorConfig settings, @NotNull Vector dir) {
        final Location loc = getLocation().clone();
        final double[] v = {6 * settings.initialUpwardVelocity}; // Initial upward velocity
        final int[] ticks = {0}; // Counter
        final double acc = -10 * settings.gravity; // Downwards acceleration
        final double DT = 3d / 20d; // Delta_t used to integrate acceleration and velocity
        final ScheduledTaskWrapper[] task = new ScheduledTaskWrapper[1];

        task[0] = SchedulerAdapter.get().runTaskTimer(MythicLib.plugin, () -> {

            if (ticks[0] == 0) dir.multiply(2 * settings.radialVelocity);

            // Remove hologram when reaching end of life
            if (ticks[0]++ * settings.tickPeriod >= settings.lifespan) {
                if (SchedulerAdapter.isFolia()) SchedulerAdapter.get().runAtLocation(MythicLib.plugin, loc, this::despawn);
                else despawn();
                if (task[0] != null) task[0].cancel();
                return;
            }

            v[0] += acc * DT;
            loc.add(dir.getX() * DT, v[0] * DT, dir.getZ() * DT);
            if (SchedulerAdapter.isFolia()) SchedulerAdapter.get().runAtLocation(MythicLib.plugin, loc, () -> updateLocation(loc));
            else updateLocation(loc);
        }, 0, settings.tickPeriod);
    }

    public abstract void updateLines(List<String> lines);

    public abstract List<String> getLines();

    public abstract Location getLocation();

    public static Hologram create(Location loc, List<String> lines) {
        return MythicLib.plugin.getHologramFactory().newHologram(loc, lines);
    }
}
