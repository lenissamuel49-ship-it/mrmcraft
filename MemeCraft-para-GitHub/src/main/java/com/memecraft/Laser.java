package com.memecraft;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** El mob que muere dispara un rayo al jugador que lo mato. */
public final class Laser {
    static void registrar() {
        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((nivel, quien, victima) -> {
            if (!(quien instanceof ServerPlayer p) || !(victima instanceof Mob)) return;
            if (Ajustes.A.laserSoloHostiles && !(victima instanceof Enemy)) return;

            float r = nivel.getRandom().nextFloat();
            boolean destructor = r < Ajustes.A.laserDestructorProb;
            if (!destructor && r >= Ajustes.A.laserDestructorProb + Ajustes.A.laserOneShotProb) return;
            disparar(nivel, victima, p, destructor);
        });
    }

    private static void disparar(ServerLevel nivel, LivingEntity origen, ServerPlayer p, boolean destructor) {
        Vec3 desde = origen.getEyePosition();
        Vec3 dir = p.getEyePosition().subtract(desde).normalize();
        double largo = Math.max(desde.distanceTo(p.getEyePosition()), destructor ? Ajustes.A.laserBloques : 0);

        for (double d = 0; d <= largo; d += 0.25) {
            Vec3 v = desde.add(dir.scale(d));
            nivel.sendParticles(ParticleTypes.ELECTRIC_SPARK, v.x, v.y, v.z, 2, 0.02, 0.02, 0.02, 0);
        }
        if (destructor) {
            for (double d = 0.5; d <= Ajustes.A.laserBloques; d += 0.5) {
                BlockPos pos = BlockPos.containing(desde.add(dir.scale(d)));
                BlockState estado = nivel.getBlockState(pos);
                // Bedrock y demas irrompibles se respetan; los cofres sueltan su contenido
                if (!estado.isAir() && estado.getDestroySpeed(nivel, pos) >= 0) nivel.destroyBlock(pos, true, origen);
            }
        }
        p.displayClientMessage(Component.literal(destructor ? "RAYO DESTRUCTOR" : "RAYO LASER"), true);
        p.hurt(nivel.damageSources().indirectMagic(origen, origen), Ajustes.A.fuerza100Dano);
    }
}
