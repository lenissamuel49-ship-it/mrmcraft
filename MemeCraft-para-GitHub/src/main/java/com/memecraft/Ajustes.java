package com.memecraft;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Se guarda en config/memecraft.json (se crea solo). Reinicia tras editarlo. */
public class Ajustes {
    public float auraDueloProb = 0.30f;
    public float laserOneShotProb = 0.10f;
    public float laserDestructorProb = 0.02f;
    public int laserBloques = 10;
    public boolean laserSoloHostiles = true;
    public float celosProb = 0.10f;
    public int celosSegundos = 60;
    public float fuerza100Dano = 10000f;
    public int proyeccionSegundos = 6;
    public int proyeccionEnfriamientoSegundos = 30;
    public int auraCarbon = 5000;
    public int auraCobre = 3000;
    public int auraHierro = 8000;
    public int auraOro = 12000;
    public int auraRedstone = 9000;
    public int auraLapis = 10000;
    public int auraEsmeralda = 25000;
    public int auraDiamante = 50000;
    public int auraNetherite = 100000;
    public boolean avisoMineria = true;

    public static Ajustes A = new Ajustes();

    public static void cargar() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Path ruta = FabricLoader.getInstance().getConfigDir().resolve("memecraft.json");
        try {
            if (Files.exists(ruta)) {
                Ajustes leido = gson.fromJson(Files.readString(ruta), Ajustes.class);
                if (leido != null) A = leido;
            }
            Files.writeString(ruta, gson.toJson(A));
        } catch (IOException | RuntimeException e) {
            System.err.println("[MemeCraft] No pude leer memecraft.json: " + e.getMessage());
        }
    }
}
