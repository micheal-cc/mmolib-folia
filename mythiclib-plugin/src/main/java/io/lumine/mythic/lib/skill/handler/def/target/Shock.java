package io.lumine.mythic.lib.skill.handler.def.target;

import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.skill.SkillMetadata;
import io.lumine.mythic.lib.skill.handler.BuiltinSkillHandler;
import io.lumine.mythic.lib.skill.handler.SkillHandler;
import io.lumine.mythic.lib.skill.result.def.TargetSkillResult;
import io.lumine.mythic.lib.version.Sounds;
import io.lumine.mythic.lib.version.VParticle;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import io.lumine.mythic.lib.util.scheduler.SchedulerAdapter;
import org.jetbrains.annotations.NotNull;

@BuiltinSkillHandler(mods = {"duration"})
public class Shock extends SkillHandler<TargetSkillResult> {
    public Shock(ConfigurationSection config) {
        super(config);
    }

    @Override
    public @NotNull TargetSkillResult getResult(SkillMetadata meta) {
        return new TargetSkillResult(meta);
    }

    @Override
    public void whenCast(TargetSkillResult result, SkillMetadata skillMeta) {
        LivingEntity target = result.getTarget();
        Player caster = skillMeta.getCaster().getPlayer();

        double duration = skillMeta.getParameter("duration");

        target.getWorld().playSound(target.getLocation(), Sounds.ENTITY_ZOMBIE_PIGMAN_ANGRY, 1, 2);
        playParticleEffect(target.getLocation(), Math.toRadians(caster.getEyeLocation().getYaw() - 90));

        final Runnable task = new Runnable() {
            int ti = 0;

            public void run() {
                if (ti++ > (duration * 10) || target.isDead())
                    return;
                target.playEffect(EntityEffect.HURT);
                SchedulerAdapter.get().runAtEntityLater(MythicLib.plugin, target, this, 2);
            }
        };
        SchedulerAdapter.get().runAtEntityLater(MythicLib.plugin, target, task, 2);
    }

    private void playParticleEffect(Location loc, double startingAngle) {
        final Runnable task = new Runnable() {
            double ti = startingAngle;

            public void run() {
                for (int j = 0; j < 3; j++) {
                    ti += Math.PI / 15;
                    loc.getWorld().spawnParticle(VParticle.LARGE_SMOKE.get(), loc.clone().add(Math.cos(ti), 1, Math.sin(ti)), 0);
                }

                if (ti < Math.PI * 2 + startingAngle)
                    SchedulerAdapter.get().runAtLocationLater(MythicLib.plugin, loc, this, 1);
            }
        };
        SchedulerAdapter.get().runAtLocationLater(MythicLib.plugin, loc, task, 1);
    }
}
