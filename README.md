# TukiGames

Mod de **Fabric para Minecraft 26.3** con 9 minijuegos pensados para grabar videos con amigos, un menú para manejarlo todo sin comandos, y mobs y objetos propios (de misterio, brainrot, cursed, ASMR y chilenos) con texturas, modelos y sonidos originales.

- Las arenas se generan solas en el cielo, sobre quien inicia la partida. Al terminar, todo vuelve a quedar como estaba.
- Cada jugador recupera su inventario, su posición y su modo de juego al final.
- Trae HUD de partida (bossbar con el tiempo y tabla lateral con los puntos) y un **torneo** que suma puntos entre minijuegos (1.º +3, 2.º +2, 3.º +1).

## Instalación

1. Instala **Fabric Loader 0.20.1** (o más nuevo) para Minecraft **26.3**.
2. Copia en la carpeta `mods`:
   - `tukigames-1.1.1.jar` (está en [Releases](https://github.com/ItsTuki/TukiGames/releases) y en la carpeta [`builds/`](builds/))
   - [Fabric API](https://modrinth.com/mod/fabric-api) `0.167.0+26.3` (o más nuevo)
3. **Todos** los jugadores necesitan el mod, porque tiene ítems, bloques, mobs y un menú propios. Sirve en un servidor dedicado, en un mundo LAN o en un singleplayer.

## Menú (sin comandos)

Aprieta **G** (se puede cambiar en Opciones → Controles → TukiGames) o usa el ítem **Control TukiGames**. Se abre un menú con:

- un botón por minijuego (pasa el mouse encima para ver de qué se trata), con un casillero para el parámetro opcional;
- **Aleatorio**, **Detener partida**, **Ver torneo** y **Reiniciar torneo**;
- **Modo cámara**: activa o desactiva tu participación en las partidas.

Por dentro, el menú usa los mismos comandos `/tg`, así que iniciar y detener partidas sigue requiriendo ser OP.

## Comandos

| Comando | Qué hace |
|---|---|
| `/tg juegos` | Lista de minijuegos |
| `/tg iniciar <juego> [parámetro]` | Empieza una partida con todos los jugadores del mundo |
| `/tg aleatorio` | Minijuego al azar |
| `/tg detener` | Corta la partida y restaura todo |
| `/tg puntos` · `/tg puntos reiniciar` · `/tg puntos ocultar` | Tabla del torneo |
| `/tg excluir <jugador>` | **Modo cámara**: ese jugador no participa (ideal para quien graba) |
| `/tg incluir <jugador>` | Vuelve a participar |

`/minijuegos` funciona igual que `/tg`. Iniciar, detener y excluir requieren ser operador (OP).

## Minijuegos

| ID | Juego | Mín. | Parámetro opcional | Cómo se juega |
|---|---|---|---|---|
| `tntrun` | TNT Run | 1 | capas (1–5, por defecto 3) | El suelo se cae bajo tus pies. El último que no cae gana. |
| `sumo` | Sumo | 2 | radio de la plataforma | Todos con el Palo Empujador. Desde el minuto 1 la plataforma se achica. |
| `parkour` | Carrera Parkour | 1 | cantidad de saltos (por defecto 24) | Recorrido al azar con checkpoints celestes y meta dorada. Gana el primero en llegar. |
| `escondite` | Escondite (Prop Hunt) | 2 | radio de la zona (por defecto 40) | **Se juega donde estás parado.** Los escondidos se disfrazan de bloques. Si te quedas quieto, te fijas a la grilla. Los que son encontrados pasan a ser cazadores. |
| `adivinapalabra` | Adivina la Palabra | 2 | segundos por ronda (por defecto 90) | Por turnos, uno construye una palabra secreta y el resto la adivina en el chat. Con el tiempo se revelan letras. |
| `buildbattle` | Build Battle | 1 | minutos para construir (por defecto 5) | Todos construyen el mismo tema y después votan cada parcela, de 💩 a 👑. |
| `murder` | Murder Mystery | 2 | radio de la zona (por defecto 45) | **Se juega donde estás parado.** Hay un asesino con cuchillo y un detective con revólver. Los inocentes juntan 10 Monedas Tuki para conseguir un revólver. |
| `adivinabloque` | Adivina el Bloque | 1 | rondas (por defecto 10) | Un bloque gigante aparece muy de cerca y se va alejando y girando. Hay que escribir qué bloque es. |
| `adivinamob` | Adivina el Mob | 1 | rondas (por defecto 10) | Aparece un mob gigante: primero sólo se ve su silueta brillante, después se escucha su sonido y al final se revela mientras gira y se achica. Hay que escribir su nombre. Incluye más de 70 mobs, también El Vigía, El Duplicado y el Pollo Gritón. |

Ejemplos: `/tg iniciar tntrun 5`, `/tg iniciar escondite 60`, `/tg iniciar buildbattle 3`.

## Objetos

| Objeto | Efecto |
|---|---|
| Palo Empujador | Cada golpe manda a volar al objetivo |
| Martillo Bonk | ¡BONK! Lanza al objetivo hacia el cielo (recarga de 3 s) |
| Varita de Intercambio | Cambias de lugar con el mob o jugador que estés mirando (hasta 40 bloques) |
| Tótem Trucho | Hace toda la animación de salvarte de la muerte... y no hace nada |
| Cuchillo del Asesino | Murder Mystery: golpe mortal. Con clic derecho se lanza |
| Revólver del Detective | Disparo instantáneo con recarga de 2 s |
| Varita de Disfraz | Escondite: te convierte en el bloque que tocas |
| Moneda Tuki | Moneda del Murder Mystery (el Pollo Gritón también suelta algunas) |
| Votos (Caca, Meh, Bueno, Épico, Legendario) | Sirven para votar en el Build Battle |
| Bloques: Frágil, Checkpoint, Meta, Arena de Juego | Sirven para armar tus propios mapas |

### Meme / ASMR

| Objeto | Efecto |
|---|---|
| Fidget Spinner | Con clic sostenido gira cada vez más rápido. A los 10 segundos da velocidad |
| Teclado ASMR | Con clic sostenido: clack clack clack |
| Slime Antiestrés · Pop It · Plástico de Burbujas | Hacen squish, pop y pop. El plástico trae 40 burbujas |

### Cursed

| Objeto | Efecto |
|---|---|
| Galleta Cursed | Al comerla te pasa algo random: mareo, levitación, brillar, oscuridad... |
| Espejo Cursed | Tu reflejo (El Duplicado) se sale del espejo y te sigue 20 segundos |

### Chile 🇨🇱

| Objeto | Efecto |
|---|---|
| Completo Italiano | Da absorción. Además, con un completo te haces amigo de un Quiltro |
| Empanada de Pino | Regenera vida... salvo que te toque la aceituna con cuesco |
| Sopaipilla | Da velocidad |
| Mote con Huesillo | Bebida: da resistencia al fuego |
| Volantín | Con clic sostenido planeas hacia donde miras |
| Trompo | Con clic sostenido baila |
| Chupalla + traje de huaso | Chupalla, manta, pantalón y botas con espuelas (armadura que se ve puesta) |
| Traje de huasa | Vestido floreado con delantal, falda y zapatos |
| Pañuelo de Cueca | Rasgueo de guitarra al zapatear. Con 3 piezas del traje puestas da velocidad y salto |

Todo está en la pestaña creativa **TukiGames**.

## Mobs (se invocan con su huevo)

**Misterio:**

- **El Vigía**: una figura alta y oscura de ojos celestes que brillan. Te mira desde lejos, susurra cosas en tu pantalla y a veces deja antorchas de almas cerca tuyo. Si lo miras fijo, desaparece. No ataca.
- **El Duplicado**: una copia "corrupta" del jugador más cercano. Repite cada movimiento tuyo con 2 segundos de retraso, lleva en la mano lo mismo que tú y tiene tu nombre... casi igual. Si le pegas, se desvanece.
- **Pollo Dorado Gritón**: grita cuando te acercas y, si lo dejas tocarte, **te roba lo que tengas en la mano**. Para recuperarlo hay que atraparlo. De vez en cuando suelta Monedas Tuki.

**Brainrot (originales):**

- **Pingüinini Tostadorini**: un pingüino con cuerpo de tostadora. Grita su nombre y te dispara pan tostado.
- **Sapito Sandiatti**: un sapo de sandía con sombrero de copa. Baila cuando te acercas y, si le haces clic, te regala sandía.

**Cursed:**

- **Pollo Estirado**: pálido, de cuello larguísimo y ojos rojos. Te sigue en silencio y se congela cuando lo miras.
- **Cubo Sonriente**: rebota hacia ti con una sonrisa de dientes humanos, se ríe y te oscurece la vista un rato. No hace daño.

**Chilenos:**

- **Quiltro**: perrito callejero. Dale un completo y se hace tu amigo: recibe un nombre (Cachupín, Firulais, Canela...), te sigue a todas partes y le ladra a los monstruos.
- **Pudú**: el ciervo más chico del mundo. Es tímido y arranca si te acercas.

Ninguno aparece solo en el mundo: sólo salen de sus huevos.

## Consejos para grabar

- Pon a quien graba en modo cámara con `/tg excluir <nombre>`.
- Sumar puntos de torneo entre varios minijuegos da un buen cierre de video: termina con `/tg puntos`.
- Escondite y Murder Mystery se juegan en el lugar donde estás, así que conviene un pueblo o una base con escondites.

## Compilar desde el código

Necesitas JDK 25.

```
./gradlew build                 # jar en build/libs/
./gradlew runClient             # cliente de prueba
./gradlew runSmokeServer        # prueba de servidor: juega los 9 minijuegos con jugadores simulados
./gradlew runClientGameTest     # prueba de cliente: abre el juego, dibuja mobs, trajes y menú, y saca capturas
python3 tools/make_textures.py  # regenera las texturas (Pillow)
python3 tools/make_assets.py    # regenera modelos, idiomas y sonidos (numpy + ffmpeg)
```

Las pruebas automáticas viven en `src/smoketest` y `src/clienttest`, y **no** se incluyen en el jar. Las capturas de la prueba de cliente quedan en `run-clienttest/screenshots`. Para correrla, `run-smoke/eula.txt` tiene que tener `eula=true`, lo que significa aceptar el [EULA de Minecraft](https://www.minecraft.net/eula).

Autor: **ItsTuki**
