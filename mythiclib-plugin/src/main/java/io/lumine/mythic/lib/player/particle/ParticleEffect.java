package io.lumine.mythic.lib.player.particle;

import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.UtilityMethods;
import io.lumine.mythic.lib.api.player.EquipmentSlot;
import io.lumine.mythic.lib.api.player.MMOPlayerData;
import io.lumine.mythic.lib.player.modifier.ModifierMap;
import io.lumine.mythic.lib.player.modifier.ModifierSource;
import io.lumine.mythic.lib.player.modifier.PlayerModifier;
import io.lumine.mythic.lib.util.Closeable;
import io.lumine.mythic.lib.util.configobject.ConfigObject;
import io.lumine.mythic.lib.util.lang3.Validate;
import io.lumine.mythic.lib.util.scheduler.SchedulerAdapter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public abstract class ParticleEffect extends PlayerModifier implements Closeable {
    protected final ParticleInformation particle;

    @Nullable(value = "not null when registered")
    protected MMOPlayerData playerData;
    protected Player player;

    public ParticleEffect(String key, ParticleInformation particle) {
        super(key, EquipmentSlot.OTHER, ModifierSource.OTHER);

        this.particle = particle;
    }

    public ParticleEffect(ConfigObject obj) {
        super(obj.getString("key"), EquipmentSlot.OTHER, ModifierSource.OTHER);

        particle = ParticleInformation.fromConfig(obj.getObject("particle"));
    }

    @NotNull
    public ParticleInformation getParticle() {
        return particle;
    }

    protected double resolveModifier(Map<String, Double> modifiers, String path) {
        return modifiers.getOrDefault(path, getType().getDefaultModifierValue(path));
    }

    /**
     * What the particle effect actually does
     */
    public abstract void tick();

    public abstract ParticleEffectType getType();

    //region Bukkit Task

    private boolean started;

    public boolean isStarted() {
        return started;
    }

    @NotNull
    public ParticleEffect start() {
        if (started) return this;

        Validate.notNull(playerData, "No player data bound");
        this.player = playerData.getPlayer(); // Does not work if offline
        started = true;
        scheduleTick();
        return this;
    }

    private void scheduleTick() {
        SchedulerAdapter.get().runAtEntityLater(MythicLib.plugin, player, () -> {
            if (!started) return;
            tick();
            scheduleTick();
        }, getType().getPeriod());
    }

    public void stop() {
        if (!started) return;

        started = false;
        this.player = null; // Avoid memory leak
    }

    //endregion

    //region Modifier

    public void bindPlayerData(@NotNull MMOPlayerData playerData) {
        this.playerData = playerData;
    }

    @Override
    public void register(@NotNull MMOPlayerData playerData) {
        playerData.getParticleEffectMap().addModifier(this);
    }

    @Override
    public void unregister(@NotNull MMOPlayerData playerData) {
        playerData.getParticleEffectMap().removeModifier(getUniqueId());
    }

    @Override
    public ModifierMap<?> getMap(@NotNull MMOPlayerData playerData) {
        return playerData.getParticleEffectMap();
    }

    @Override
    public void close() {
        stop();
    }

    //endregion

    //region Static methods

    @NotNull
    public static ParticleEffect fromConfig(@NotNull ConfigObject obj) {
        ParticleEffectType type = ParticleEffectType.get(UtilityMethods.enumName(obj.getString("particle-effect")));
        return type.getParser().apply(obj);
    }

    //endregion
}
