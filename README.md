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


## Anuncios oficiales (v1.5.0)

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
- `sastre_novato`: reconocimiento al iniciar la especialización de Sastre.
- `curtidor_novato`: reconocimiento al iniciar la especialización de Curtidor.
- `agricultor_novato`: reconocimiento al iniciar la especialización de Agricultor.
- `encantador_novato`: reconocimiento al iniciar la especialización de Encantador.
- `ingeniero_novato`: reconocimiento al iniciar la especialización de Ingeniero.
- `carpintero_novato`: reconocimiento al iniciar la especialización de Carpintero.
- `artesano_ascenso`: reconocimiento al ascender en cualquier especialización artesanal.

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

Los anuncios de esta versión son plantillas publicables por administración. Los anuncios de inicio y ascenso de Artesanos también se activan automáticamente mediante el sistema de progresión artesanal. Los anuncios comerciales, de exploración, cacería y nobleza siguen siendo plantillas administrativas hasta que se implementen sus respectivos sistemas automáticos.


## Sistema de Artesanos (v1.5.0)

Cada oficio tiene una progresión independiente de ocho niveles. El progreso de una especialización no aumenta los rangos de las demás. La experiencia se obtiene mediante actividades verificables del oficio; los ascensos se conceden automáticamente y se guardan en artisan-data.yml.

### Rangos de las especializaciones


### Herrero
| Nivel | Rango | Epíteto |
|---:|---|---|
| 1 | Aprendiz de Herrero | El Aprendiz de la Forja |
| 2 | Herrero | El Trabajador del Metal |
| 3 | Herrero Experimentado | El Forjador de Herramientas |
| 4 | Herrero Veterano | El Maestro del Yunque |
| 5 | Especialista Metalúrgico | El Artífice de Armas y Armaduras |
| 6 | Gran Herrero | El Forjador de Reliquias |
| 7 | Maestro Herrero | El Señor de la Forja |
| 8 | Herrero Legendario | Aquel que Forja Leyendas |

### Alquimista
| Nivel | Rango | Epíteto |
|---:|---|---|
| 1 | Aprendiz de Alquimista | El Recolector de Esencias |
| 2 | Alquimista | El Preparador de Mezclas |
| 3 | Alquimista Experimentado | El Conocedor de Reacciones |
| 4 | Alquimista Veterano | El Maestro de las Pociones |
| 5 | Especialista Alquímico | El Creador de Elixires |
| 6 | Gran Alquimista | El Destilador de Esencias Raras |
| 7 | Maestro Alquimista | El Señor de la Transmutación |
| 8 | Alquimista Legendario | Aquel que Domina lo Imposible |

### Constructor
| Nivel | Rango | Epíteto |
|---:|---|---|
| 1 | Aprendiz de Constructor | El Primer Ladrillo |
| 2 | Constructor | El Levantador de Estructuras |
| 3 | Constructor Experimentado | El Diseñador de Edificaciones |
| 4 | Constructor Veterano | El Maestro de las Obras |
| 5 | Especialista en Construcción | El Arquitecto de Grandes Proyectos |
| 6 | Gran Constructor | El Creador de Monumentos |
| 7 | Maestro Constructor | El Señor de las Construcciones |
| 8 | Constructor Legendario | Aquel que Da Forma a los Reinos |

### Cocinero
| Nivel | Rango | Epíteto |
|---:|---|---|
| 1 | Aprendiz de Cocinero | El Primer Plato |
| 2 | Cocinero | El Preparador de Banquetes |
| 3 | Cocinero Experimentado | El Creador de Recetas |
| 4 | Cocinero Veterano | El Maestro de la Cocina |
| 5 | Especialista Culinario | El Artífice de Sabores |
| 6 | Gran Cocinero | El Proveedor de Grandes Mesas |
| 7 | Maestro Cocinero | El Señor de los Fogones |
| 8 | Cocinero Legendario | Aquel que Alimenta Leyendas |

### Joyero
| Nivel | Rango | Epíteto |
|---:|---|---|
| 1 | Aprendiz de Joyero | El Buscador de Gemas |
| 2 | Joyero | El Tallador de Piedras Preciosas |
| 3 | Joyero Experimentado | El Creador de Joyas |
| 4 | Joyero Veterano | El Maestro de los Metales Nobles |
| 5 | Especialista en Gemas | El Artífice de Tesoros |
| 6 | Gran Joyero | El Creador de Reliquias |
| 7 | Maestro Joyero | El Señor de las Joyas |
| 8 | Joyero Legendario | Aquel que Da Brillo a las Leyendas |

### Carpintero
| Nivel | Rango | Epíteto |
|---:|---|---|
| 1 | Aprendiz de Carpintero | El Aprendiz de la Madera |
| 2 | Carpintero | El Tallador de Maderas |
| 3 | Carpintero Experimentado | El Creador de Muebles |
| 4 | Carpintero Veterano | El Maestro de la Ebanistería |
| 5 | Especialista en Madera | El Diseñador de Obras de Madera |
| 6 | Gran Carpintero | El Artífice de Grandes Estructuras |
| 7 | Maestro Carpintero | El Señor de la Madera |
| 8 | Carpintero Legendario | Aquel que Da Forma a la Eternidad |


### Cómo se obtiene experiencia
- Herrero: fabricar armas, herramientas y armaduras.
- Alquimista: fabricar ingredientes alquímicos y completar preparaciones en soportes de pociones.
- Constructor: colocar bloques en modo supervivencia o aventura.
- Cocinero: fabricar alimentos y recetas culinarias.
- Joyero: fabricar objetos que utilicen gemas y metales preciosos.
- Carpintero: fabricar y colocar piezas de madera.
- Sastre: fabricar lana, alfombras, camas, estandartes y tintes.
- Curtidor: fabricar objetos de cuero, armaduras de cuero y monturas.
- Agricultor: cosechar cultivos que hayan alcanzado su madurez.
- Encantador: aplicar encantamientos a objetos.
- Ingeniero: fabricar y colocar mecanismos de redstone, raíles y dispositivos.
- No se obtiene experiencia en creativo ni espectador.
- Cada especialización tiene un límite inicial de 200 EXP por día para reducir el farmeo repetitivo. El límite se reinicia diariamente.
- Los umbrales acumulados de nivel son configurables en config.yml: [0, 100, 300, 600, 1000, 1500, 2200, 3000].
- La experiencia y el nivel de cada oficio se guardan por UUID en artisan-data.yml.

### Comandos
- /artesano perfil — consulta tus especializaciones, niveles y experiencia.
- /artesano perfil <jugador> — consulta el perfil artesanal de otro jugador.
- /artesano oficios — muestra las especializaciones disponibles.

La primera actividad válida inicia el oficio y publica su mensaje de reconocimiento. Cada ascenso posterior publica artesano_ascenso. El progreso es independiente para cada oficio.

### Sastre
| Nivel | Rango | Epíteto |
|---:|---|---|
| 1 | Aprendiz de Sastre | El Aprendiz de los Tejidos |
| 2 | Sastre | El Tejedor de Vestimentas |
| 3 | Sastre Experimentado | El Creador de Finas Prendas |
| 4 | Sastre Veterano | El Maestro de las Costuras |
| 5 | Especialista Textil | El Diseñador de Obras Únicas |
| 6 | Gran Sastre | El Artífice de Vestiduras Nobles |
| 7 | Maestro Sastre | El Señor de los Tejidos |
| 8 | Sastre Legendario | Aquel que Viste a las Leyendas |

### Curtidor
| Nivel | Rango | Epíteto |
|---:|---|---|
| 1 | Aprendiz de Curtidor | El Aprendiz de las Pieles |
| 2 | Curtidor | El Trabajador del Cuero |
| 3 | Curtidor Experimentado | El Preparador de Materiales |
| 4 | Curtidor Veterano | El Maestro del Curtido |
| 5 | Especialista en Pieles | El Artesano de Materiales Nobles |
| 6 | Gran Curtidor | El Forjador del Cuero |
| 7 | Maestro Curtidor | El Señor de las Pieles |
| 8 | Curtidor Legendario | Aquel que Domina la Piel de las Bestias |

### Agricultor
| Nivel | Rango | Epíteto |
|---:|---|---|
| 1 | Aprendiz de Agricultor | El Sembrador de Esperanzas |
| 2 | Agricultor | El Cultivador de la Tierra |
| 3 | Agricultor Experimentado | El Guardián de las Cosechas |
| 4 | Agricultor Veterano | El Maestro de los Cultivos |
| 5 | Especialista Agrícola | El Protector de los Campos |
| 6 | Gran Agricultor | El Señor de las Grandes Cosechas |
| 7 | Maestro Agricultor | El Sustento de los Reinos |
| 8 | Agricultor Legendario | Aquel que Hace Florecer la Tierra |

### Encantador
| Nivel | Rango | Epíteto |
|---:|---|---|
| 1 | Aprendiz de Encantador | El Buscador de Runas |
| 2 | Encantador | El Lector de los Misterios |
| 3 | Encantador Experimentado | El Intérprete de Runas |
| 4 | Encantador Veterano | El Maestro de los Encantamientos |
| 5 | Especialista Arcano | El Tejedor de Poderes |
| 6 | Gran Encantador | El Artífice de Reliquias |
| 7 | Maestro Encantador | El Señor de las Runas |
| 8 | Encantador Legendario | Aquel que Desafía los Límites de la Magia |

### Ingeniero
| Nivel | Rango | Epíteto |
|---:|---|---|
| 1 | Aprendiz de Ingeniero | El Explorador de Mecanismos |
| 2 | Ingeniero | El Creador de Dispositivos |
| 3 | Ingeniero Experimentado | El Diseñador de Sistemas |
| 4 | Ingeniero Veterano | El Maestro de los Mecanismos |
| 5 | Especialista Mecánico | El Arquitecto de Máquinas |
| 6 | Gran Ingeniero | El Forjador de Grandes Ingenios |
| 7 | Maestro Ingeniero | El Señor de la Ingeniería |
| 8 | Ingeniero Legendario | Aquel que Transforma lo Imposible |

Los anuncios de inicio de cada especialización y el anuncio de ascenso se disparan automáticamente cuando corresponde. También pueden publicarse manualmente mediante `/anuncios enviar <id>`.

## Ramas militares especiales

Las ramas especiales son instituciones militares independientes de la jerarquía general del ejército. Sus rangos representan autoridad dentro de su propia institución y no conceden nobleza, títulos políticos ni ventajas de combate.

### Guardia Real
Su misión es proteger al Rey, la familia real, el palacio y la capital del reino.

| Nivel | Rango | Epíteto |
|---:|---|---|
| 1 | Aspirante de la Guardia Real | El Juramento ante la Corona |
| 2 | Guardia Real | El Escudo de la Corona |
| 3 | Guardia Real Veterano | El Guardián Experimentado |
| 4 | Sargento de la Guardia Real | La Disciplina del Palacio |
| 5 | Teniente de la Guardia Real | La Defensa de la Corona |
| 6 | Capitán de la Guardia Real | El Mando de la Guardia |
| 7 | Comandante de la Guardia Real | El Protector del Reino |
| 8 | Lord Comandante de la Guardia Real | La Espada de la Corona |

La Guardia Real responde ante la autoridad legítima de su reino. El Lord Comandante es su máxima autoridad militar, pero no reemplaza al Rey ni obtiene poder nobiliario por su rango.

### Fuerzas Imperiales
Su misión es defender al Imperio, sus territorios y sus legiones, bajo la autoridad del Emperador.

| Nivel | Rango | Epíteto |
|---:|---|---|
| 1 | Legionario Imperial | El Primer Paso del Imperio |
| 2 | Soldado Imperial | La Fuerza de las Legiones |
| 3 | Centurión Imperial | El Mando de una Centuria |
| 4 | Tribuno Imperial | La Voz de las Legiones |
| 5 | Prefecto Imperial | El Guardián de las Provincias |
| 6 | Legado Imperial | El Brazo del Emperador |
| 7 | Mariscal Imperial | El Estratega del Imperio |
| 8 | Alto Mariscal Imperial | La Máxima Autoridad Militar |

El Alto Mariscal es la máxima autoridad militar imperial y responde ante el Emperador. Su rango no concede autoridad sobre la nobleza ni permite reemplazar la voluntad de la Corona Imperial.

### Reconocimientos
Los mensajes de reconocimiento están disponibles en `announcements.yml` y pueden publicarse con `/anuncios enviar <id>`.

- Guardia Real: `aspirante_guardia_real_reconocido`, `guardia_real_reconocido`, `guardia_real_veterano_reconocido`, `sargento_guardia_real_reconocido`, `teniente_guardia_real_reconocido`, `capitan_guardia_real_reconocido`, `comandante_guardia_real_reconocido`, `lord_comandante_guardia_real_reconocido`.
- Fuerzas Imperiales: `legionario_imperial_reconocido`, `soldado_imperial_reconocido`, `centurion_imperial_reconocido`, `tribuno_imperial_reconocido`, `prefecto_imperial_reconocido`, `legado_imperial_reconocido`, `mariscal_imperial_reconocido`, `alto_mariscal_imperial_reconocido`.

**Estado:** jerarquías y mensajes documentados. La asignación de rangos, permisos, cadena de mando y ascensos dentro del plugin todavía requiere implementación.


### Implementación en el plugin (versión 1.6.0)
- Las asignaciones de Guardia Real y Fuerzas Imperiales se guardan por UUID en `military-data.yml`.
- Cada jugador puede pertenecer a una sola de estas dos ramas a la vez. Una nueva asignación reemplaza la anterior.
- Los rangos se conceden manualmente por la administración; no hay ascensos automáticos por experiencia ni ventajas de combate.
- Cada asignación publica el anuncio configurado para ese rango.
- `/militar perfil` muestra tu rama y rango; `/militar lista` enumera ambas jerarquías.
- `/militaradmin asignar <jugador> <guardia_real|fuerzas_imperiales> <id-rango>` asigna o cambia el rango de un jugador conectado.
- `/militaradmin quitar <jugador>` retira la asignación; `/militaradmin lista` muestra los identificadores válidos.
- Los comandos administrativos requieren `aetherium.military.admin` (OP por defecto).
- Estas ramas no modifican rangos de aventurero, nobleza, gremios ni rangos honoríficos.
