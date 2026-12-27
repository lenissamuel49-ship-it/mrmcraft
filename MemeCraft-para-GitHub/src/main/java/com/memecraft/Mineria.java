package com.memecraft;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

/** Total guardado en el objetivo "aura_minera" (independiente de los duelos). */
public final class Mineria {
    private record Mineral(String nombre, int aura) {}

    static void registrar() {
        PlayerBlockBreakEvents.AFTER.register((mundo, jugador, pos, estado, be) -> {
            if (!(jugador instanceof ServerPlayer p) || p.isCreative()) return;
            Mineral m = mineral(estado);
            if (m == null) return;

            Scoreboard tabla = p.server.getScoreboard();
            Objective obj = tabla.getObjective("aura_minera");
            if (obj == null) {
                obj = tabla.addObjective("aura_minera", ObjectiveCriteria.DUMMY,
                        Component.literal("Aura minera"), ObjectiveCriteria.RenderType.INTEGER);
            }
            Score total = tabla.getOrCreatePlayerScore(p.getScoreboardName(), obj);
            total.add(m.aura());

            if (Ajustes.A.avisoMineria) {
                p.displayClientMessage(Component.literal("Has picado " + m.nombre() + " +" + m.aura()
                        + " de aura (total " + total.getScore() + ")"), true);
            }
        });
    }

    private static Mineral mineral(BlockState s) {
        Ajustes a = Ajustes.A;
        if (s.is(BlockTags.COAL_ORES)) return new Mineral("carbón", a.auraCarbon);
        if (s.is(BlockTags.COPPER_ORES)) return new Mineral("cobre", a.auraCobre);
        if (s.is(BlockTags.IRON_ORES)) return new Mineral("hierro", a.auraHierro);
        if (s.is(BlockTags.GOLD_ORES)) return new Mineral("oro", a.auraOro);
        if (s.is(BlockTags.REDSTONE_ORES)) return new Mineral("redstone", a.auraRedstone);
        if (s.is(BlockTags.LAPIS_ORES)) return new Mineral("lapislázuli", a.auraLapis);
        if (s.is(BlockTags.EMERALD_ORES)) return new Mineral("esmeralda", a.auraEsmeralda);
        if (s.is(BlockTags.DIAMOND_ORES)) return new Mineral("diamante", a.auraDiamante);
        if (s.is(Blocks.ANCIENT_DEBRIS)) return new Mineral("netherite", a.auraNetherite);
        return null;
    }
}
