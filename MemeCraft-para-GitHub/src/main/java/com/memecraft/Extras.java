package com.memecraft;

import net.fabricmc.api.ModInitializer;

/** Segundo entrypoint "main": registra las mecanicas nuevas sin tocar MemeCraft.java. */
public class Extras implements ModInitializer {
    @Override
    public void onInitialize() {
        Ajustes.cargar();
        Fuerza.registrar();
        Proyeccion.registrar();
        DueloAura.registrar();
        Celos.registrar();
        Laser.registrar();
        Mineria.registrar();
    }
}
