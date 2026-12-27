package com.memecraft.mixin;

import com.memecraft.Armas;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public class ServerLevelMixin {
    // Quitados: sonidos de arco, ballesta y tridente. Se queda la perla (no es un ataque).
    @Inject(method = "addFreshEntity", at = @At("HEAD"))
    private void memecraft$proyectil(Entity e, CallbackInfoReturnable<Boolean> cir) {
        if (e instanceof ThrownEnderpearl perla && perla.getOwner() instanceof Player p) {
            Armas.sonar(p, "ender_pearl");
        }
    }
}
