package com.memecraft;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class ExtrasCliente implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping tecla = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.memecraft.proyectar", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.memecraft"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (tecla.consumeClick()) {
                if (mc.player != null && ClientPlayNetworking.canSend(RedExtras.PROYECTAR)) {
                    ClientPlayNetworking.send(RedExtras.PROYECTAR, PacketByteBufs.empty());
                }
            }
        });
    }
}
