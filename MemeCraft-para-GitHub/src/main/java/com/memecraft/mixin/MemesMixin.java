package com.memecraft.mixin;

import com.memecraft.Memes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Quita el bonk al matar sin editar Memes.java (el texto del aviso se mantiene). */
@Mixin(value = Memes.class, remap = false)
public class MemesMixin {
    @ModifyVariable(method = "meme", at = @At("HEAD"), argsOnly = true, remap = false)
    private static SoundEvent memecraft$sinGolpe(SoundEvent sonido, ServerPlayer p, String clave) {
        return "matar".equals(clave) ? null : sonido;
    }
}
