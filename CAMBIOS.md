# MemeCraft: cambios

Sin compilar: aquí no se pudo descargar Minecraft. GitHub Actions será la primera compilación.
El código usa **Mojang mappings**: el refmap de tu .jar tiene nombres `hurt`, `die`, `addFreshEntity`, que no son de Yarn.

## Cómo aplicarlo
1. Copia `src/` sobre tu repo.
2. En `Memes.java`, en la línea del aviso al matar un mob, cambia `MemeCraft.BONK` por `null`:
   `meme(..., "matar", 3, frase(...), MemeCraft.BONK)` -> `..., null)`
   (No cambies los otros usos de BONK.)
3. Borra de `src/main/resources/assets/memecraft/sounds/`:
   nya, bow, crossbow, trident, shield, *_sword y *_axe (.ogg).
4. `fabric.mod.json`: si el tuyo usa `${version}` u otros campos propios, copia solo el bloque `entrypoints`.

## Modificados
- src/main/java/com/memecraft/mixin/LivingEntityMixin.java
- src/main/java/com/memecraft/mixin/ServerLevelMixin.java
- src/main/java/com/memecraft/Memes.java (una línea, paso 2)
- src/main/resources/assets/memecraft/sounds.json
- src/main/resources/fabric.mod.json

## Nuevos
- src/main/java/com/memecraft/: Ajustes, Extras, ExtrasCliente, RedExtras, Fuerza, Proyeccion, DueloAura, Celos, Laser, Mineria (.java)
- src/main/resources/assets/memecraft/lang/: es_es, es_co, es_mx, en_us (.json)

PlayerMixin, ServerPlayerMixin, memecraft.mixins.json y Red.java no cambian.

## Uso
- Proyectarse: tecla G (configurable en Controles). Dura 6 s, enfriamiento 30 s; G otra vez para volver antes.
- Fuerza 100: automática en Modo Celos, o `/fuerza100 <quien> <segundos>` (operadores).
- Ajustes: `config/memecraft.json`.

## Decisiones que tomé (revísalas)
- Láser: lo dispara el mob hostil que muere contra quien lo mató. 2 % destructor y, aparte, 10 % normal. El tótem y el modo creativo protegen.
- "Tomados de la mano": dos mobs del mismo tipo a menos de 1,3 bloques.
- Duelo de aura: el perdedor no muere; queda débil y lento.
- Fuerza 100: el escudo, el tótem y Resistencia V siguen protegiendo.
- Ovejas: sin cambios. No programé el montaje de vara del End, pistón y barco.
