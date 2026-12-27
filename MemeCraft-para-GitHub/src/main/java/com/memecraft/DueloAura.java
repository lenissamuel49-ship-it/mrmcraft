package com.memecraft;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

import java.util.*;

public final class DueloAura {
    private static final int DURACION = 60;     // ticks
    private static final int ESPERA = 1200;     // ticks sin volver a tirar el dado
    private static final double VISION = 24;

    private record Duelo(ServerLevel nivel, UUID a, UUID b, long fin) {}

    private static final List<Duelo> DUELOS = new ArrayList<>();
    private static final Map<UUID, Long> ULTIMO = new HashMap<>();

    static void registrar() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            long ahora = server.overworld().getGameTime();
            DUELOS.removeIf(d -> avanzar(d, ahora));
            if (server.getTickCount() % 20 != 0) return;
            ULTIMO.values().removeIf(t -> ahora - t > ESPERA);
            for (ServerPlayer p : server.getPlayerList().getPlayers()) buscar(p, ahora);
        });
    }

    private static void buscar(ServerPlayer p, long ahora) {
        ServerLevel nivel = p.serverLevel();
        List<Mob> mobs = nivel.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(VISION),
                m -> m.isAlive() && !ULTIMO.containsKey(m.getUUID()) && !m.getTags().contains(Fuerza.TAG));
        for (Mob a : mobs) {
            if (ULTIMO.containsKey(a.getUUID())) continue;
            for (Mob b : mobs) {
                if (a == b || a.getType() != b.getType() || ULTIMO.containsKey(b.getUUID())
                        || a.distanceToSqr(b) > 36) continue;
                ULTIMO.put(a.getUUID(), ahora);
                ULTIMO.put(b.getUUID(), ahora);
                if (nivel.getRandom().nextFloat() < Ajustes.A.auraDueloProb) {
                    MobEffectInstance quieto = new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, DURACION, 10);
                    a.addEffect(quieto);
                    b.addEffect(new MobEffectInstance(quieto));
                    DUELOS.add(new Duelo(nivel, a.getUUID(), b.getUUID(), ahora + DURACION));
                    avisar(nivel, a, "Duelo de aura: " + a.getName().getString() + " vs " + b.getName().getString());
                }
                break;
            }
        }
    }

    /** Devuelve true cuando el duelo termino. */
    private static boolean avanzar(Duelo d, long ahora) {
        Entity ea = d.nivel().getEntity(d.a());
        Entity eb = d.nivel().getEntity(d.b());
        if (!(ea instanceof Mob a) || !(eb instanceof Mob b) || !a.isAlive() || !b.isAlive()) return true;

        if (ahora < d.fin()) {
            a.getLookControl().setLookAt(b);
            b.getLookControl().setLookAt(a);
            aura(d.nivel(), a);
            aura(d.nivel(), b);
            return false;
        }

        boolean ganaA = d.nivel().getRandom().nextBoolean();
        Mob ganador = ganaA ? a : b;
        Mob perdedor = ganaA ? b : a;
        ganador.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
        perdedor.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 1));
        perdedor.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 1));
        d.nivel().sendParticles(ParticleTypes.HAPPY_VILLAGER, ganador.getX(), ganador.getY() + 1.5, ganador.getZ(), 25, 0.5, 0.5, 0.5, 0);
        d.nivel().sendParticles(ParticleTypes.ANGRY_VILLAGER, perdedor.getX(), perdedor.getY() + 1.5, perdedor.getZ(), 8, 0.4, 0.3, 0.4, 0);
        avisar(d.nivel(), ganador, ganador.getType().getDescription().getString() + " gano el duelo de aura. El otro perdio todo");
        return true;
    }

    private static void aura(ServerLevel nivel, Mob m) {
        nivel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, m.getX(), m.getY() + 0.5, m.getZ(), 3, 0.4, 0.5, 0.4, 0.01);
    }

    private static void avisar(ServerLevel nivel, Mob centro, String texto) {
        for (ServerPlayer p : nivel.players()) {
            if (p.distanceToSqr(centro) <= VISION * VISION) p.displayClientMessage(Component.literal(texto), true);
        }
    }
}
