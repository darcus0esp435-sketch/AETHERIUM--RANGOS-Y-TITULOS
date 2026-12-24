# AETHERIUM-RANGOS-Y-TITULOS

Plugin Paper para Minecraft 1.21.4 / Java 21.

## Dos sistemas independientes

### Heraldos (reconocimiento social)
- Heraldo — El Portador de Historias.
- Heraldo Real — El Mensajero de los Reinos.
- Heraldo Celestial — El Testigo de las Eras.

Los Heraldos reconocen la colaboracion y difusion de AETHERIUM. No son staff y no reciben autoridad administrativa.

### Jerarquia del equipo
Los rangos del equipo son independientes de los Heraldos y de los rangos de aventurero:

| Nivel | ID | Titulo | Epíteto |
|---:|---|---|---|
| 1 | `auralis` | Auralis | El Despertado |
| 2 | `vaelion` | Vaelion | El Elevado |
| 3 | `eryndor` | Eryndor | El Custodio de los Reinos |
| 4 | `aethyron` | Aethyron | El Soberano Astral |
| 5 | `zypharion` | Zypharion | El Regente del Firmamento |
| 6 | `omnaryth` | Omnaryth | El Primordial Regente |

Aevian, El Arquitecto, permanece fuera y por encima de esta jerarquía.

## Comandos de Heraldos
- `/rangos` — muestra tu titulo.
- `/rangos lista` — lista los titulos.
- `/rangoadmin dar <jugador> <id-rango>` — concede un titulo.
- `/rangoadmin quitar <jugador>` — retira un titulo.
- `/rangoadmin ver <jugador>` — consulta el titulo.
- `/rangoadmin lista` — lista los titulos.

## Comandos de la jerarquia del equipo
Todos requieren `aetherium.orden.admin` (OP por defecto).
- `/ordenadmin ascender <jugador> <rango>` — asciende y anuncia la elevacion.
- `/ordenadmin degradar <jugador> <rango-inferior> <motivo>` — degrada y anuncia el cambio.
- `/ordenadmin advertir <jugador> <motivo>` — registra una advertencia privada.
- `/ordenadmin suspender <jugador> <motivo>` — registra una suspension y avisa que los permisos operativos deben retirarse manualmente.
- `/ordenadmin expulsar <jugador> <motivo>` — revoca el rango y anuncia la expulsion sin divulgar el motivo privado.
- `/ordenadmin ver <jugador>` — consulta su rango de equipo.
- `/ordenadmin lista` — muestra la jerarquia.

## Persistencia y privacidad
- `plugins/AETHERIUM-RANGOS-Y-TITULOS/players.yml`: rangos de Heraldos.
- `team-ranks.yml`: miembros y rangos del equipo.
- `team-discipline.yml`: historial privado de acciones, responsables y motivos.
- Los motivos disciplinarios no se publican en el chat. El anuncio de expulsion protege la privacidad de denunciantes y afectados.

**Importante sobre permisos:** este módulo administra los títulos y el registro disciplinario, pero no concede automáticamente permisos Bukkit de moderación, OP, acceso a consola ni permisos de otros plugins. Configura esos permisos por separado con tu sistema de permisos. Al suspender o expulsar, retira también los permisos operativos externos. La suspensión queda registrada, pero no aplica por sí sola un bloqueo temporal de permisos.

Las sanciones deben basarse en una revisión responsable de los hechos. Evita publicar datos personales o detalles que identifiquen a una persona afectada.

## Compilar
Requiere Java 21 y Gradle:
```bash
gradle clean test build
```
El JAR se genera en `build/libs/`.
