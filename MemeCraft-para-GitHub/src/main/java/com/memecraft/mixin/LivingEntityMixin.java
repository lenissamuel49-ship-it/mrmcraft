package com.memecraft.mixin;

import com.memecraft.Ajustes;
import com.memecraft.Armas;
import com.memecraft.Fuerza;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    // Quitados: sonido al recibir golpe (nya), al pegar con espada/hacha y al bloquear con escudo.

    @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
    private float memecraft$fuerza100(float dano, DamageSource fuente) {
        if (fuente.getEntity() != null && fuente.getEntity() != (Object) this
                && fuente.getEntity().getTags().contains(Fuerza.TAG)) {
            return Math.max(dano, Ajustes.A.fuerza100Dano);
        }
        return dano;
    }

    @Inject(method = "checkTotemDeathProtection", at = @At("RETURN"))
    private void memecraft$totem(DamageSource fuente, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && (Object) this instanceof Player p) {
            Armas.sonar(p, "totem");
        }
    }
}
