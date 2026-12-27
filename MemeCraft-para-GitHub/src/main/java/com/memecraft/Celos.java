package com.memecraft;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;

import java.util.*;

/**
 * "Tomados de la mano" = dos mobs del mismo tipo a menos de 1.3 bloques.
 * "Solitario" = sin otro hostil a menos de 4 bloques.
 */
public final class Celos {
    private record Loco(ServerLevel nivel, List<UUID> pareja, long fin) {}

    private static final Map<UUID, Loco> LOCOS = new HashMap<>();
    private static final Map<UUID, Long> REVISADO = new HashMap<>();

    static void registrar() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 10 != 0) return;
            long ahora = server.overworld().getGameTime();
            LOCOS.entrySet().removeIf(en -> !perseguir(en.getKey(), en.getValue(), ahora));
            REVISADO.values().removeIf(t -> ahora - t > 1200);
            for (ServerPlayer p : server.getPlayerList().getPlayers()) buscar(p, ahora);
        });
    }

    private static void buscar(ServerPlayer p, long ahora) {
        ServerLevel nivel = p.serverLevel();
        List<Mob> hostiles = nivel.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(32),
                m -> m instanceof Enemy && m.isAlive());
        for (Mob solo : hostiles) {
            if (LOCOS.containsKey(solo.getUUID()) || REVISADO.containsKey(solo.getUUID())) continue;
            if (hostiles.stream().anyMatch(o -> o != solo && solo.distanceToSqr(o) < 16)) continue;

            Mob[] pareja = buscarPareja(nivel, solo);
            if (pareja == null) continue;
            REVISADO.put(solo.getUUID(), ahora);
            if (nivel.getRandom().nextFloat() >= Ajustes.A.celosProb) continue;

            int s = Ajustes.A.celosSegundos;
            Fuerza.dar(solo, s);
            LOCOS.put(solo.getUUID(), new Loco(nivel, List.of(pareja[0].getUUID(), pareja[1].getUUID()), ahora + s * 20L));
            nivel.sendParticles(ParticleTypes.HEART, pareja[0].getX(), pareja[0].getY() + 1.5, pareja[0].getZ(), 6, 0.6, 0.3, 0.6, 0);
            nivel.sendParticles(ParticleTypes.ANGRY_VILLAGER, solo.getX(), solo.getY() + 2, solo.getZ(), 12, 0.4, 0.3, 0.4, 0);
            if (!solo.hasCustomName()) solo.setCustomName(Component.literal("MODO CELOS"));
            p.displayClientMessage(Component.literal("Un " + solo.getType().getDescription().getString() + " entro en MODO CELOS"), true);
        }
    }

    private static Mob[] buscarPareja(ServerLevel nivel, Mob solo) {
        List<Mob> cerca = nivel.getEntitiesOfClass(Mob.class, solo.getBoundingBox().inflate(12),
                m -> m != solo && m.isAlive() && solo.hasLineOfSight(m));
        for (Mob a : cerca) {
            for (Mob b : cerca) {
                if (a != b && a.getType() == b.getType() && a.distanceToSqr(b) <= 1.69) return new Mob[]{a, b};
            }
        }
        return null;
    }

    /** Primero la pareja, despues el jugador. Devuelve false al terminar. */
    private static boolean perseguir(UUID id, Loco loco, long ahora) {
        if (!(loco.nivel().getEntity(id) instanceof Mob m) || !m.isAlive()) return false;
        if (ahora >= loco.fin()) {
            m.setTarget(null);
            if (m.hasCustomName() && m.getCustomName().getString().equals("MODO CELOS")) m.setCustomName(null);
            return false;
        }
        LivingEntity objetivo = null;
        for (UUID u : loco.pareja()) {
            Entity e = loco.nivel().getEntity(u);
            if (e instanceof LivingEntity vivo && vivo.isAlive()) { objetivo = vivo; break; }
        }
        if (objetivo == null) {
            objetivo = loco.nivel().players().stream()
                    .filter(j -> j.isAlive() && !j.isCreative() && !j.isSpectator() && m.distanceToSqr(j) < 48 * 48)
                    .min(Comparator.comparingDouble(m::distanceToSqr))
                    .orElse(null);
        }
        if (objetivo != null) m.setTarget(objetivo);
        return true;
    }
}
