package io.lumine.mythic.lib.skill.handler.def.simple;

import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.skill.SkillMetadata;
import io.lumine.mythic.lib.skill.handler.BuiltinSkillHandler;
import io.lumine.mythic.lib.skill.handler.SkillHandler;
import io.lumine.mythic.lib.skill.result.def.SimpleSkillResult;
import io.lumine.mythic.lib.util.scheduler.SchedulerAdapter;
import io.lumine.mythic.lib.version.Sounds;
import io.lumine.mythic.lib.version.VMaterial;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

@BuiltinSkillHandler
public class Hoearthquake extends SkillHandler<SimpleSkillResult> {
    public Hoearthquake(ConfigurationSection config) {
        super(config);
    }

    @Override
    public @NotNull SimpleSkillResult getResult(SkillMetadata meta) {
        return new SimpleSkillResult(meta.getCaster().getPlayer().isOnGround());
    }

    @Override
    public void whenCast(SimpleSkillResult result, SkillMetadata skillMeta) {
        Player caster = skillMeta.getCaster().getPlayer();

        new Object() {
            final Vector vec = caster.getEyeLocation().getDirection().setY(0);
            final Location loc = caster.getLocation();
            int ti = 0;

            void run() {
                if (ti++ > 20)
                    return;

                loc.add(vec);
                loc.getWorld().playSound(loc, Sounds.BLOCK_GRAVEL_BREAK, 2, 1);
                loc.getWorld().spawnParticle(Particle.CLOUD, loc, 1, .5, 0, .5, 0);

                for (int x = -1; x < 2; x++)
                    for (int z = -1; z < 2; z++) {
                        Block b = loc.clone().add(x, -1, z).getBlock();
                        if (b.getType() == VMaterial.GRASS_BLOCK.get() || b.getType() == Material.DIRT) {
                            BlockBreakEvent event = new BlockBreakEvent(b, caster);
                            event.setDropItems(false);
                            Bukkit.getPluginManager().callEvent(event);
                            if (!event.isCancelled()) b.setType(Material.FARMLAND);
                        }
                    }

                SchedulerAdapter.get().runAtLocationLater(MythicLib.plugin, loc, this::run, 1);
            }
        }.run();
    }
}
