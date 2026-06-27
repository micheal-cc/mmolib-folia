package io.lumine.mythic.lib.skill.handler.def.target;

import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.comp.interaction.InteractionType;
import io.lumine.mythic.lib.player.resource.Resources;
import io.lumine.mythic.lib.skill.SkillMetadata;
import io.lumine.mythic.lib.skill.handler.BuiltinSkillHandler;
import io.lumine.mythic.lib.skill.handler.SkillHandler;
import io.lumine.mythic.lib.skill.result.def.TargetSkillResult;
import io.lumine.mythic.lib.util.TemporaryHandler;
import io.lumine.mythic.lib.util.scheduler.SchedulerAdapter;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

@BuiltinSkillHandler(mods = {"heal", "duration"})
public class Regen_Ally extends SkillHandler<TargetSkillResult> {
    public Regen_Ally(ConfigurationSection config) {
        super(config);
    }

    @Override
    public @NotNull TargetSkillResult getResult(SkillMetadata meta) {
        return new TargetSkillResult(meta, InteractionType.SUPPORT_SKILL);
    }

    @Override
    public void whenCast(TargetSkillResult result, SkillMetadata skillMeta) {
        LivingEntity target = result.getTarget();

        new RegenTask(target, skillMeta).start();
    }

    private static class RegenTask extends TemporaryHandler {
        private final LivingEntity target;
        private final double duration;
        private final double hps;
        private double ti = 0;
        private double a = 0;
        private boolean cancelled;

        RegenTask(LivingEntity target, SkillMetadata skillMeta) {
            super(skillMeta.getCaster().getData());

            this.target = target;
            this.duration = Math.min(skillMeta.getParameter("duration"), 60) * 20;
            this.hps = skillMeta.getParameter("heal") / duration * 4;
        }

        @Override
        protected void onClose() {
            cancelled = true;
        }

        private void start() {
            SchedulerAdapter.get().runAtEntityLater(MythicLib.plugin, target, this::tick, 1);
        }

        private void tick() {
            if (cancelled) return;

            if (ti++ > duration || target.isDead()) {
                close();
                return;
            }

            a += Math.PI / 16;
            target.getWorld().spawnParticle(Particle.HEART, target.getLocation().add(1.3 * Math.cos(a), .3, 1.3 * Math.sin(a)), 0);

            if (ti % 4 == 0) Resources.heal(target, hps);

            SchedulerAdapter.get().runAtEntityLater(MythicLib.plugin, target, this::tick, 1);
        }
    }
}
