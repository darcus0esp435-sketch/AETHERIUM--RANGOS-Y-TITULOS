# AETHERIUM-RANGOS-Y-TITULOS

Plugin Paper para Minecraft 1.21.4 / Java 21.

## Proposito

Gestiona reconocimientos honorificos y titulos sociales de AETHERIUM. Este sistema es **independiente** de los rangos de aventurero: no concede niveles, estadisticas, clases, habilidades, permisos de combate ni ventajas de progresion.

## Rangos iniciales

| ID | Titulo | Epíteto |
|---|---|---|
| `heraldo` | Heraldo | El Portador de Historias |
| `heraldo_real` | Heraldo Real | El Mensajero de los Reinos |
| `heraldo_celestial` | Heraldo Celestial | El Testigo de las Eras |

Los titulos representan reconocimiento por colaboracion y difusion de las historias del servidor. No conceden autoridad administrativa.

## Comandos

- `/rangos` — muestra tu titulo.
- `/rangos lista` — lista los titulos disponibles.
- `/rangoadmin dar <jugador> <id-rango>` — concede un titulo.
- `/rangoadmin quitar <jugador>` — retira el titulo.
- `/rangoadmin ver <jugador>` — consulta el titulo de un jugador.
- `/rangoadmin lista` — lista todos los titulos.

Permiso administrativo: `aetherium.rangos.admin` (OP por defecto).

## Datos y personalizacion

- `config.yml`: nombres, epitetos, lore, prefijos y opciones de visualizacion.
- `players.yml`: asignaciones persistentes por UUID.
- Los iconos se integraran posteriormente desde `AETHERIUM-VISUALS`. El plugin no requiere imagenes ni archivos visuales para funcionar.

## Compilar

Requiere Java 21 y Gradle:

```bash
gradle clean test build
```

El JAR se genera en `build/libs/`.
