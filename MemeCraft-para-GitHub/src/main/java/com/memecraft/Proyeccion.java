package com.memecraft;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.*;

/** Deja un clon brillante, te vuelve invisible y rapido, y regresas al acabar. */
public final class Proyeccion {
    private static final String TAG_CLON = "memecraft_clon";

    private record Estado(ServerLevel nivel, ArmorStand clon, double x, double y, double z,
                          float yaw, float pitch, long fin) {}

    private static final Map<UUID, Estado> ACTIVOS = new HashMap<>();
    private static final Map<UUID, Long> LISTO = new HashMap<>();
    private static final Set<UUID> CLONES = new HashSet<>();
    private static final List<Entity> HUERFANOS = new ArrayList<>();

    static void registrar() {
        ServerPlayNetworking.registerGlobalReceiver(RedExtras.PROYECTAR,
                (server, jugador, handler, buf, respuesta) -> server.execute(() -> alternar(jugador)));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            HUERFANOS.forEach(Entity::discard);
            HUERFANOS.clear();
            long ahora = server.overworld().getGameTime();
            for (UUID id : new ArrayList<>(ACTIVOS.keySet())) {
                ServerPlayer p = server.getPlayerList().getPlayer(id);
                if (p == null || !p.isAlive()) terminar(server, id, false);
                else if (ahora >= ACTIVOS.get(id).fin()) terminar(server, id, true);
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                terminar(server, handler.getPlayer().getUUID(), true));
        ServerLifecycleEvents.SERVER_STOPPING.register(server ->
                new ArrayList<>(ACTIVOS.keySet()).forEach(id -> terminar(server, id, true)));

        // Clones que quedaron en el mundo por un cierre brusco
        ServerEntityEvents.ENTITY_LOAD.register((e, nivel) -> {
            if (e.getTags().contains(TAG_CLON) && !CLONES.contains(e.getUUID())) HUERFANOS.add(e);
        });

        // Nadie puede quitarle la cabeza al clon
        UseEntityCallback.EVENT.register((jugador, mundo, mano, e, golpe) ->
                e.getTags().contains(TAG_CLON) ? InteractionResult.FAIL : InteractionResult.PASS);
    }

    private static void alternar(ServerPlayer p) {
        MinecraftServer server = p.server;
        if (ACTIVOS.containsKey(p.getUUID())) { terminar(server, p.getUUID(), true); return; }
        if (!p.isAlive() || p.isSpectator() || p.isPassenger()) return;

        long ahora = server.overworld().getGameTime();
        long listo = LISTO.getOrDefault(p.getUUID(), 0L);
        if (ahora < listo) {
            p.displayClientMessage(Component.literal("Proyeccion en " + ((listo - ahora) / 20 + 1) + " s"), true);
            return;
        }

        ServerLevel nivel = p.serverLevel();
        ArmorStand clon = new ArmorStand(nivel, p.getX(), p.getY(), p.getZ());
        clon.moveTo(p.getX(), p.getY(), p.getZ(), p.getYRot(), p.getXRot());
        ItemStack cabeza = new ItemStack(Items.PLAYER_HEAD);
        cabeza.getOrCreateTag().put("SkullOwner", NbtUtils.writeGameProfile(new CompoundTag(), p.getGameProfile()));
        clon.setItemSlot(EquipmentSlot.HEAD, cabeza);
        clon.setCustomName(p.getName());
        clon.setCustomNameVisible(true);
        clon.setInvulnerable(true);
        clon.setNoGravity(true);
        clon.setGlowingTag(true);
        clon.addTag(TAG_CLON);
        CLONES.add(clon.getUUID());
        nivel.addFreshEntity(clon);

        int ticks = Ajustes.A.proyeccionSegundos * 20;
        ACTIVOS.put(p.getUUID(), new Estado(nivel, clon, p.getX(), p.getY(), p.getZ(),
                p.getYRot(), p.getXRot(), ahora + ticks));
        p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, ticks, 0, false, false, true));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, ticks, 2, false, false, true));
        nivel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 1, p.getZ(), 30, 0.3, 0.6, 0.3, 0.02);
        p.displayClientMessage(Component.literal("Te estas proyectando..."), true);
    }

    private static void terminar(MinecraftServer server, UUID id, boolean regresar) {
        Estado s = ACTIVOS.remove(id);
        if (s == null) return;
        s.clon().discard();
        CLONES.remove(s.clon().getUUID());
        LISTO.put(id, server.overworld().getGameTime() + Ajustes.A.proyeccionEnfriamientoSegundos * 20L);

        ServerPlayer p = server.getPlayerList().getPlayer(id);
        if (p == null) return;
        p.removeEffect(MobEffects.INVISIBILITY);
        p.removeEffect(MobEffects.MOVEMENT_SPEED);
        if (regresar && p.isAlive()) {
            p.stopRiding();
            p.teleportTo(s.nivel(), s.x(), s.y(), s.z(), s.yaw(), s.pitch());
            p.fallDistance = 0;
        }
    }
}
