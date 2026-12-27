# MemeCraft: cambios

Sin compilar: aquí no se pudo descargar Minecraft. GitHub Actions será la primera compilación.
El código usa **Mojang mappings**: el refmap de tu .jar tiene nombres `hurt`, `die`, `addFreshEntity`, que no son de Yarn.

## Cómo subirlo a GitHub
1. Descomprime el zip.
2. En tu repo (rama nueva si quieres poder volver atrás): **Add file > Upload files**.
3. Arrastra la carpeta `src` y `CAMBIOS.md`, y pulsa **Commit changes**.
4. Revisa la pestaña **Actions**. Si falla, copia el error.

Se asume que tu repo usa `src/main/java` y `src/main/resources`.
Los .ogg de golpes que queden en el repo ya no se usan; puedes borrarlos o dejarlos.
`fabric.mod.json` se reemplaza (versión 1.0.0): si el tuyo tiene cambios propios, copia solo `entrypoints`.

## Modificados
- src/main/java/com/memecraft/mixin/LivingEntityMixin.java
- src/main/java/com/memecraft/mixin/ServerLevelMixin.java
- src/main/resources/memecraft.mixins.json (añade MemesMixin)
- src/main/resources/assets/memecraft/sounds.json
- src/main/resources/fabric.mod.json

## Nuevos
- src/main/java/com/memecraft/mixin/MemesMixin.java
- src/main/java/com/memecraft/: Ajustes, Extras, ExtrasCliente, RedExtras, Fuerza, Proyeccion, DueloAura, Celos, Laser, Mineria (.java)
- src/main/resources/assets/memecraft/lang/: es_es, es_co, es_mx, en_us (.json)

PlayerMixin, ServerPlayerMixin, Memes.java y Red.java no cambian.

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
