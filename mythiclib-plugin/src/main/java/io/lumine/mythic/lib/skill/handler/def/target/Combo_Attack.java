package io.lumine.mythic.lib.skill.handler.def.target;

import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.comp.interaction.InteractionType;
import io.lumine.mythic.lib.damage.AttackMetadata;
import io.lumine.mythic.lib.damage.DamageMetadata;
import io.lumine.mythic.lib.damage.DamageType;
import io.lumine.mythic.lib.skill.SkillMetadata;
import io.lumine.mythic.lib.skill.handler.BuiltinSkillHandler;
import io.lumine.mythic.lib.skill.handler.SkillHandler;
import io.lumine.mythic.lib.skill.result.def.TargetSkillResult;
import io.lumine.mythic.lib.util.TemporaryHandler;
import io.lumine.mythic.lib.version.Sounds;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import io.lumine.mythic.lib.util.scheduler.SchedulerAdapter;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@BuiltinSkillHandler(mods = {"damage", "count"})
public class Combo_Attack extends SkillHandler<TargetSkillResult> {
    private final List<DamageType> damageTypes;

    public Combo_Attack(ConfigurationSection config) {
        super(config);

        damageTypes = DamageType.listFromConfig(List.of(DamageType.SKILL, DamageType.PHYSICAL), config.get("damage_types"));
    }

    @Override
    public @NotNull TargetSkillResult getResult(SkillMetadata meta) {
        return new TargetSkillResult(meta, 10, InteractionType.OFFENSE_SKILL);
    }

    private static final long ATTACK_PERIOD = 5;

    @Override
    public void whenCast(TargetSkillResult result, SkillMetadata skillMeta) {
        final int count = (int) Math.max(1, skillMeta.getParameter("count"));
        final double damage = skillMeta.getParameter("damage") / count;
        final LivingEntity target = result.getTarget();

        playEffect(target);
        skillMeta.getCaster().attack(target, damage, damageTypes);

        new ComboTask(target, count, damage, skillMeta, this).start();
    }

    private void playEffect(Entity target) {
        target.getWorld().playSound(target.getLocation(), Sounds.ENTITY_PLAYER_ATTACK_KNOCKBACK, 1, 2);
        target.getWorld().spawnParticle(Particle.CRIT, target.getLocation().add(0, target.getHeight() / 2, 0), 24, 0, 0, 0, .7);
    }

    private static class ComboTask extends TemporaryHandler {
        private final LivingEntity target;
        private final int count;
        private final double damage;
        private final SkillMetadata skillMeta;
        private final Combo_Attack handler;
        private int counter = 1;
        private boolean cancelled;

        ComboTask(LivingEntity target, int count, double damage, SkillMetadata skillMeta, Combo_Attack handler) {
            super(skillMeta.getCaster().getData());

            this.target = target;
            this.count = count;
            this.damage = damage;
            this.skillMeta = skillMeta;
            this.handler = handler;
        }

        @Override
        protected void onClose() {
            cancelled = true;
        }

        private void start() {
            SchedulerAdapter.get().runAtEntityLater(MythicLib.plugin, target, this::tick, ATTACK_PERIOD);
        }

        private void tick() {
            if (cancelled) return;

            if (counter++ >= count || target.isDead()) {
                close();
                return;
            }

            handler.playEffect(target);
            MythicLib.plugin.getDamage().registerAttack(new AttackMetadata(new DamageMetadata(damage, handler.damageTypes), target, skillMeta.getCaster()), true, true);

            SchedulerAdapter.get().runAtEntityLater(MythicLib.plugin, target, this::tick, ATTACK_PERIOD);
        }
    }
}
