package io.lumine.mythic.lib.skill.handler.def.target;

import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.damage.DamageType;
import io.lumine.mythic.lib.skill.SkillMetadata;
import io.lumine.mythic.lib.skill.handler.BuiltinSkillHandler;
import io.lumine.mythic.lib.skill.handler.SkillHandler;
import io.lumine.mythic.lib.skill.result.def.TargetSkillResult;
import io.lumine.mythic.lib.util.TemporaryHandler;
import io.lumine.mythic.lib.util.scheduler.SchedulerAdapter;
import io.lumine.mythic.lib.version.Sounds;
import io.lumine.mythic.lib.version.VParticle;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@BuiltinSkillHandler(mods = {"ignite", "damage"})
public class Magma_Fissure extends SkillHandler<TargetSkillResult> {
    private final List<DamageType> damageTypes;

    public Magma_Fissure(ConfigurationSection config) {
        super(config);

        damageTypes = DamageType.listFromConfig(List.of(DamageType.SKILL, DamageType.MAGIC), config.get("damage_types"));
    }

    @Override
    public @NotNull TargetSkillResult getResult(SkillMetadata meta) {
        return new TargetSkillResult(meta);
    }

    @Override
    public void whenCast(TargetSkillResult result, SkillMetadata skillMeta) {
        LivingEntity target = result.getTarget();
        Player caster = skillMeta.getCaster().getPlayer();

        new MagmaTask(target, caster, skillMeta, this).start();
    }

    private static class MagmaTask extends TemporaryHandler {
        private final LivingEntity target;
        private final SkillMetadata skillMeta;
        private final Magma_Fissure handler;
        private final Location loc;
        private int j = 0;
        private boolean cancelled;

        MagmaTask(LivingEntity target, Player caster, SkillMetadata skillMeta, Magma_Fissure handler) {
            super(skillMeta.getCaster().getData());

            this.target = target;
            this.skillMeta = skillMeta;
            this.handler = handler;
            this.loc = caster.getLocation().add(0, .2, 0);
        }

        @Override
        protected void onClose() {
            cancelled = true;
        }

        private void start() {
            SchedulerAdapter.get().runAtLocationLater(MythicLib.plugin, loc, this::tick, 1);
        }

        private void tick() {
            if (cancelled) return;

            if (target.isDead() || !target.getWorld().equals(loc.getWorld()) || ++j > 200) {
                close();
                return;
            }

            Vector vec = target.getLocation().add(0, .2, 0).subtract(loc).toVector().normalize().multiply(.6);
            loc.add(vec);

            loc.getWorld().spawnParticle(Particle.LAVA, loc, 2, .2, 0, .2, 0);
            loc.getWorld().spawnParticle(Particle.FLAME, loc, 2, .2, 0, .2, 0);
            loc.getWorld().spawnParticle(VParticle.SMOKE.get(), loc, 2, .2, 0, .2, 0);
            loc.getWorld().playSound(loc, Sounds.BLOCK_NOTE_BLOCK_HAT, 1, 1);

            if (target.getLocation().distanceSquared(loc) < 1) {
                loc.getWorld().playSound(loc, Sounds.ENTITY_BLAZE_HURT, 2, 1);
                target.setFireTicks((int) (target.getFireTicks() + skillMeta.getParameter("ignite") * 20));
                skillMeta.getCaster().attack(target, skillMeta.getParameter("damage"), handler.damageTypes);
                close();
                return;
            }

            SchedulerAdapter.get().runAtLocationLater(MythicLib.plugin, loc, this::tick, 1);
        }
    }
}