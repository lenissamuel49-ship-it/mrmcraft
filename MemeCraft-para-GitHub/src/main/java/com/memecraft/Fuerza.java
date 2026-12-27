package com.memecraft;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class Fuerza {
    public static final String TAG = "memecraft_fuerza100";
    private static final Map<UUID, Long> FIN = new HashMap<>();

    public static void dar(LivingEntity e, int segundos) {
        FIN.put(e.getUUID(), e.level().getServer().overworld().getGameTime() + segundos * 20L);
        e.addTag(TAG);
        // Amplificador 99 = Fuerza 100 (nivel visible)
        e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, segundos * 20, 99, false, true, true));
    }

    static void registrar() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 20 != 0) return;
            long ahora = server.overworld().getGameTime();
            FIN.entrySet().removeIf(en -> {
                if (en.getValue() > ahora) return false;
                for (ServerLevel nivel : server.getAllLevels()) {
                    Entity e = nivel.getEntity(en.getKey());
                    if (e != null) e.removeTag(TAG);
                }
                return true;
            });
        });

        // Limpia etiquetas que quedaron guardadas tras reiniciar o expirar fuera de carga
        ServerEntityEvents.ENTITY_LOAD.register((e, nivel) -> {
            if (e.getTags().contains(TAG) && !FIN.containsKey(e.getUUID())) e.removeTag(TAG);
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, acceso, entorno) ->
            dispatcher.register(Commands.literal("fuerza100")
                .requires(src -> src.hasPermission(2))
                .then(Commands.argument("quien", EntityArgument.entities())
                    .then(Commands.argument("segundos", IntegerArgumentType.integer(1, 3600))
                        .executes(ctx -> {
                            int s = IntegerArgumentType.getInteger(ctx, "segundos");
                            int n = 0;
                            for (Entity e : EntityArgument.getEntities(ctx, "quien")) {
                                if (e instanceof LivingEntity vivo) { dar(vivo, s); n++; }
                            }
                            int total = n;
                            ctx.getSource().sendSuccess(() -> Component.literal("Fuerza 100 para " + total), true);
                            return total;
                        })))));
    }
}
