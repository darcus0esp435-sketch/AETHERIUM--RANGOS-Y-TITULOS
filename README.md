# AETHERIUM-RANGOS-Y-TITULOS

Plugin Paper para Minecraft 1.21.4 / Java 21.

El plugin mantiene separados tres sistemas: Heraldos, jerarquía del equipo y rangos PvP del Coliseo. Los rangos PvP no reemplazan rangos de aventurero, clases, facciones ni rangos de staff.

## Heraldos (reconocimiento social)
- Heraldo — El Portador de Historias.
- Heraldo Real — El Mensajero de los Reinos.
- Heraldo Celestial — El Testigo de las Eras.

Los Heraldos reconocen la colaboración y difusión de AETHERIUM. No son staff y no reciben autoridad administrativa.

## Jerarquía del equipo
Los rangos del equipo son independientes de los Heraldos y de los rangos de aventurero:

| Nivel | ID | Título | Epíteto |
|---:|---|---|---|
| 1 | `auralis` | Auralis | El Despertado |
| 2 | `vaelion` | Vaelion | El Elevado |
| 3 | `eryndor` | Eryndor | El Custodio de los Reinos |
| 4 | `aethyron` | Aethyron | El Soberano Astral |
| 5 | `zypharion` | Zypharion | El Regente del Firmamento |
| 6 | `omnaryth` | Omnaryth | El Primordial Regente |

Aevian, El Arquitecto, permanece fuera y por encima de esta jerarquía.

## Rangos PvP del Coliseo

**Seguridad del terreno:** configurar `pos1`, `pos2` o `cyl` únicamente guarda coordenadas y límites en `config.yml`. Activar/desactivar solo habilita o deshabilita la detección de jugadores dentro de la región. Estos comandos no colocan, rompen, reemplazan, regeneran ni eliminan bloques; tampoco usan herramientas de edición de mundos.

Los rangos se desbloquean automáticamente por eliminaciones válidas acumuladas de forma permanente:

| Rango | Eliminaciones válidas |
|---|---:|
| I. Aspirante | 0 |
| II. Duelista | 10 |
| III. Gladiador | 30 |
| IV. Campeón | 75 |
| V. Señor de Guerra | 150 |
| VI. Soberano de Guerra | 300 |

Al alcanzar el umbral, el plugin asigna el nuevo rango automáticamente y anuncia el ascenso. Las eliminaciones no se reinician al subir de rango.

### Qué eliminaciones cuentan
- El atacante y la víctima deben ser jugadores y estar dentro de la región cúbica oficial del Coliseo al producirse la muerte.
- La región debe estar activada y ambos jugadores deben estar en el mismo mundo configurado.
- No cuentan muertes en Survival, otros mundos, fuera de la región, por suicidio ni por criaturas/daño ambiental.
- El contador permanente de rangos y la puntuación de la competición diaria aumentan con la misma eliminación válida.

### Protección contra farmeo
- Cada dirección de una pareja de jugadores tiene su propio límite.
- Un jugador puede obtener como máximo 3 eliminaciones válidas contra el mismo rival durante una ventana móvil de 1 hora real.
- La cuarta y siguientes eliminaciones contra ese rival no dan rango ni puntos diarios hasta que caduquen las eliminaciones anteriores.
- Si B derrota a A, ese contador es independiente del de A contra B.
- Los registros se guardan en disco y sobreviven reinicios del servidor.

### Competición de tributos de 24 horas
- Cada jornada dura 24 horas reales y tiene su propia clasificación.
- Cada jugador puede entregar un solo tributo por jornada, aunque salga y vuelva a entrar.
- El tributo puede ser el stack que tenga en la mano (`/coliseo tributo objeto`) o dinero (`/coliseo tributo dinero <cantidad>`).
- El tributo se guarda en la bóveda de datos del plugin y no se pierde al reiniciar.
- Gana quien tenga más eliminaciones válidas en esa jornada.
- Si hay empate en el primer puesto, los objetos se reparten por turnos entre los empatados y el dinero se divide en partes iguales.
- Si nadie consigue puntos, el premio queda custodiado y pasa a la siguiente jornada.
- Si Vault no está disponible al cierre, el dinero queda guardado hasta que la economía vuelva a estar disponible.
- Los premios de objetos de ganadores desconectados quedan pendientes hasta su próximo ingreso o hasta usar `/coliseo cobrar`.

Para tributos monetarios se necesita Vault y un plugin de economía compatible. Sin Vault siguen funcionando los tributos de objetos y los rangos PvP.

### Configurar la región oficial
Con permiso OP o `aetherium.coliseum.admin), el administrador puede elegir una de estas dos formas:

**Opción A — Rectangular/cuadrada (dos esquinas):**

Los alias nuevos son `/pvp pos1`, `/pvp pos2` y `/pvp activar` (se mantienen los comandos antiguos por compatibilidad).
1. Situarse en una esquina inferior del área y ejecutar `/coliseoadmin pos1`.
2. Ir a la esquina opuesta, incluyendo la altura que delimita el techo, y ejecutar `/coliseoadmin pos2`.
3. Ejecutar `/coliseoadmin activar`.

**Opción B — Circular (cilindro):**

Usar `/pvp cyl <radio> <altura> [arriba|abajo|centrado]` (también se conserva `/cyl` por compatibilidad).
1. Situarse en el centro horizontal del círculo, a la altura donde debe comenzar la zona.
2. Ejecutar `/cyl <radio> <alto> [arriba|abajo|centrado]`.
   - `radio`: distancia desde el centro hasta el borde, en bloques (1 a 500).
   - `alto`: altura vertical, en bloques (1 a 384).
   - `arriba`: desde tus pies hacia arriba (opción predeterminada).
   - `abajo`: desde tus pies hacia abajo.
   - `centrado`: reparte la altura por encima y por debajo de tu posición.
3. Ejecutar `/coliseoadmin activar`.

También está disponible `/coliseoadmin cyl <radio> <alto> [arriba|abajo|centrado]`.

Ejemplos:
- `/cyl 30 20` — círculo de radio 30 y altura 20 bloques hacia arriba desde tu posición.
- `/cyl 25 12 abajo` — radio 25 y 12 bloques hacia abajo.
- `/cyl 40 30 centrado` — radio 40 y 30 bloques de alto, centrados verticalmente.

El cilindro es circular en el plano horizontal y recto en sus paredes; no es una esfera. Al definir una forma, la región se desactiva hasta que se ejecute `/coliseoadmin activar`. Para apagar el registro temporalmente: `/coliseoadmin desactivar`.

Hasta activar una región válida, ninguna eliminación suma progreso. La forma, el mundo y sus dimensiones se guardan en `plugins/AETHERIUM-RANGOS-Y-TITULOS/config.yml`.

### Comandos de jugadores
- `/coliseo perfil` — rango permanente, eliminaciones y progreso.
- `/coliseo top` — clasificación de la jornada, tiempo restante y tributos.
- `/coliseo tributo objeto` — entrega todo el stack que tengas en la mano.
- `/coliseo tributo dinero <cantidad>` — entrega dinero mediante Vault.
- `/coliseo cobrar` — reclama objetos de premios pendientes.
- Alias: `/pvp`, `/arena`.

### Comandos administrativos
Todos requieren `aetherium.coliseum.admin` (OP por defecto):
- `/coliseoadmin pos1`
- `/coliseoadmin pos2`
- `/coliseoadmin activar`
- `/coliseoadmin desactivar`

## Comandos de Heraldos
- `/rangos` — muestra tu título.
- `/rangos lista` — lista los títulos.
- `/rangoadmin dar <jugador> <id-rango>` — concede un título.
- `/rangoadmin quitar <jugador>` — retira un título.
- `/rangoadmin ver <jugador>` — consulta el título.
- `/rangoadmin lista` — lista los títulos.

## Comandos de la jerarquía del equipo
Todos requieren `aetherium.orden.admin` (OP por defecto).
- `/ordenadmin ascender <jugador> <rango>` — asciende y anuncia la elevación.
- `/ordenadmin degradar <jugador> <rango-inferior> <motivo>` — degrada y anuncia el cambio.
- `/ordenadmin advertir <jugador> <motivo>` — registra una advertencia privada.
- `/ordenadmin suspender <jugador> <motivo>` — registra una suspensión y avisa que los permisos operativos deben retirarse manualmente.
- `/ordenadmin expulsar <jugador> <motivo>` — revoca el rango y anuncia la expulsión sin divulgar el motivo privado.
- `/ordenadmin ver <jugador>` — consulta su rango de equipo.
- `/ordenadmin lista` — muestra la jerarquía.

## Archivos persistentes
- `players.yml`: rangos de Heraldos.
- `team-ranks.yml`: miembros y rangos del equipo.
- `team-discipline.yml`: historial privado de acciones y motivos disciplinarios.
- `coliseum-data.yml`: eliminaciones, límites anti-farmeo, clasificación y tributos del Coliseo.
- `coliseum-pending.yml`: objetos de premios pendientes para ganadores desconectados.

Los motivos disciplinarios no se publican en el chat. Los anuncios de expulsión protegen la privacidad de denunciantes y afectados.

**Importante sobre permisos:** el módulo de jerarquía administra títulos y registros, pero no concede automáticamente permisos Bukkit de moderación, OP, acceso a consola ni permisos de otros plugins. Configura esos permisos por separado.

**Alcance de esta versión:** esta actualización implementa el registro de la región, rangos PvP, contador anti-farmeo, clasificación diaria, tributos y entrega de premios. La interfaz visual de selección de arsenal, las armaduras cosméticas y los modelos/emblemas requieren su integración visual posterior; no se presentan como funciones ya terminadas en este JAR.

## Compilar
Requiere Java 21 y Gradle:
```bash
gradle clean test build
```
El JAR se genera en `build/libs/`.


## Sistema de Gremios (v1.3.0)

Los gremios son organizaciones de jugadores independientes de los rangos de aventurero, PvP, Heraldos y equipo. Cada jugador puede pertenecer a un solo gremio. Los gremios admiten hasta 30 integrantes en esta primera versión.

### Jerarquía de seis rangos

| Nivel | Rango | Epíteto |
|---:|---|---|
| 1 | Aspirante | El que Busca su Lugar |
| 2 | Miembro | El Vinculado al Gremio |
| 3 | Veterano | El Forjado en Aventuras |
| 4 | Oficial | El Guardián del Pacto |
| 5 | Submaestro | La Mano del Maestro |
| 6 | Maestro de Gremio | El Fundador de un Legado |

El fundador comienza como Maestro de Gremio. Quien acepta una invitación ingresa como Aspirante. El Maestro puede transferir voluntariamente el liderazgo a otro integrante; el anterior queda como Submaestro. Solo el Maestro puede disolver el gremio.

### Permisos internos

- Maestro: control completo del gremio y transferencia/disolución.
- Submaestro: invita, asciende, degrada y expulsa integrantes de rango inferior.
- Oficial, Veterano, Miembro y Aspirante: sin autoridad administrativa en esta primera versión.
- Un administrador de gremio no puede modificar ni expulsar a alguien de rango igual o superior al suyo.
- Las invitaciones vencen a los 2 minutos.
- El límite inicial es de 30 integrantes por gremio.
- Los datos se guardan en `plugins/AETHERIUM-RANGOS-Y-TITULOS/guilds.yml` y sobreviven reinicios.

### Comandos de gremio

- `/gremio crear <nombre>` — funda un gremio (nombre de 3 a 16 caracteres, sin espacios).
- `/gremio invitar <jugador>` — envía invitación a un jugador conectado.
- `/gremio aceptar` / `/gremio rechazar` — responde a una invitación.
- `/gremio info [nombre]` — muestra información del gremio.
- `/gremio miembros` — lista integrantes y rangos.
- `/gremio ascender <jugador>` / `/gremio degradar <jugador>` — cambia un nivel.
- `/gremio expulsar <jugador>` — retira a un integrante de rango inferior.
- `/gremio transferir <jugador>` — transfiere el liderazgo (solo Maestro).
- `/gremio salir` — abandona el gremio (el Maestro debe transferir o disolver).
- `/gremio disolver` — disuelve el gremio (solo Maestro).
- `/gremio ayuda` — muestra los comandos.

Esta versión implementa gestión básica de gremios y rangos internos. No incluye todavía territorios, bancos, cofres compartidos, guerras, misiones, interfaz visual ni integración con economía.


## Anuncios oficiales (v1.4.4)

Los anuncios se guardan en `plugins/AETHERIUM-RANGOS-Y-TITULOS/announcements.yml`. El administrador puede publicar cualquiera de los mensajes guardados, crear un anuncio rápido de una línea o editar el archivo para añadir mensajes propios.

Mensajes incluidos:
- `decreto_nobleza`: decreto oficial de fundación del Sistema de Nobleza.
- `noble_obtenido`: reconocimiento público al jugador que recibe un título nobiliario.
- `comerciante_novato`: bienvenida pública al jugador que inicia su camino comercial.
- `explorador_reconocido`: reconocimiento público al jugador que obtiene un rango de explorador.
- `cazador_reconocido`: reconocimiento público al jugador que obtiene un rango de cazador.
- `herrero_novato`: reconocimiento al iniciar la especialización de Herrero.
- `alquimista_novato`: reconocimiento al iniciar la especialización de Alquimista.
- `constructor_novato`: reconocimiento al iniciar la especialización de Constructor.
- `cocinero_novato`: reconocimiento al iniciar la especialización de Cocinero.
- `joyero_novato`: reconocimiento al iniciar la especialización de Joyero.

Variables disponibles: `%player%` y `%rank%`.

Comandos (OP o permiso `aetherium.announcements.admin`):
- `/anuncios lista` — muestra los identificadores disponibles.
- `/anuncios enviar <id> [jugador] [rango]` — publica un mensaje guardado y sustituye las variables.
- `/anuncios texto <mensaje>` — publica un mensaje personalizado de una línea.
- `/anuncios recargar` — vuelve a cargar `announcements.yml` sin reiniciar el servidor.

Ejemplos:
- `/anuncios enviar decreto_nobleza`
- `/anuncios enviar noble_obtenido Aevian Barón`
- `/anuncios enviar noble_obtenido Aevian Gran Marqués`

Para crear más anuncios, copia la estructura de un mensaje en `announcements.yml`, asigna un identificador nuevo y añade sus líneas bajo `lines`. Luego ejecuta `/anuncios recargar`.

Los anuncios de esta versión son plantillas publicables por administración. `comerciante_novato`, `explorador_reconocido`, `cazador_reconocido` y los cinco anuncios de especialización artesanal son plantillas publicables por administración. Quedan preparados para conectarse a los futuros sistemas de rangos comerciales, de exploración y de cacería; todavía no existe asignación automática para esos rangos en este plugin. La asignación automática de títulos nobiliarios se integrará junto con el futuro sistema de nobleza.
