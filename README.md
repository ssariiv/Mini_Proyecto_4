<div align="center">

# ⚡🔥 Pokémon TCG Univalle 💧🔮

### Simulación del *Pokémon TCG Pocket* — expansión **Genetic Apex** — con patrón **Modelo-Vista-Controlador**, jugable por **consola** o por **interfaz gráfica (Java Swing)**, con **persistencia en archivos de texto**, **manejo de excepciones** y **estructuras de datos**

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Patrón](https://img.shields.io/badge/Patr%C3%B3n-MVC-purple)
![Vistas](https://img.shields.io/badge/Vistas-Consola%20%7C%20Java%20Swing-blue)
![Persistencia](https://img.shields.io/badge/Persistencia-Archivos%20.txt%20(NIO)-teal)
![Curso](https://img.shields.io/badge/Curso-Programaci%C3%B3n%20Orientada%20a%20Eventos-green)

*Mini Proyecto 4 — Programación Orientada a Eventos · Universidad del Valle (Tuluá)*

</div>

---

## 📖 Descripción

**Pokémon TCG Univalle** es un juego de cartas para dos jugadores (en el mismo computador, por turnos). Modela las mecánicas esenciales de la primera expansión de *Pokémon TCG Pocket*, **Genetic Apex**: elegir o cargar un mazo, robar cartas, adjuntar energía, jugar cartas de entrenador, mantener un banco de Pokémon, retirar, **evolucionar** y atacar.

Sobre la arquitectura **Modelo-Vista-Controlador (MVC)** construida en el Mini Proyecto 3, en este **Mini Proyecto 4** se incorporaron tres componentes clave sin romper la separación entre capas y funcionando de manera idéntica tanto en **consola** como en **interfaz gráfica (Swing)**:

1. **Persistencia en archivos de texto (`.txt`):** guardar y cargar mazos de los jugadores y partidas en curso en el mismo estado exacto (turno, banderas del turno, puntos de premio, energía, manos, orden de las pilas de mazos y Pokémon activos/en banco con su daño y energía acumulada).
2. **Manejo robusto de excepciones:** jerarquía de excepciones propias lanzadas en el modelo/persistencia y capturadas específicamente en el controlador para informar al usuario en ambas vistas sin que el programa se cierre ante errores esperables.
3. **Estructuras de datos adecuadas:** selección justificada de `Deque` (`ArrayDeque`), `HashMap`, `LinkedHashMap`, `TreeSet` y arreglos fijos según las necesidades reales del juego.

El proyecto está construido exclusivamente con **Java 21 SE estándar** (sin librerías externas).

<div align="center">

![Tablero de juego](docs/tablero.png)

</div>

---

## 👥 Integrantes

| Integrante | Código |
|---|---|
| Juan José Palma | 2569091 |
| Sara Sofía Arcila | 2569267 |
| Samuel Zamora | 2569223 |
| Johan Henao | 2569195 |

---

## 🏛️ Arquitectura MVC

### Diagrama

```mermaid
flowchart LR
    U([Usuario])

    subgraph Vista
        V["VistaGUI / VistaConsola<br/>(implementan VistaJuego)"]
    end

    subgraph Controlador
        C["Controlador"]
    end

    subgraph Modelo
        M["Juego, Jugador, Cartas,<br/>Pokémon, Entrenadores"]
        P["modelo.persistencia<br/>(RepositorioMazos, RepositorioPartidas)"]
        E["modelo.excepciones"]
    end

    U -->|"pulsa un botón / elige una opción"| V
    V -->|"procesarAccion / guardar / cargar"| C
    C -->|"valida y ejecuta la acción"| M
    C -->|"lee y escribe .txt"| P
    M -.->|"lanza"| E
    P -.->|"lanza"| E
    E -.->|"captura específica"| C
    M -->|"Resultado"| C
    C -->|"mostrarMensaje / mostrarEstado / mostrarError"| V
    V -->|"muestra el tablero o aviso"| U
```

<details>
<summary>Versión en texto del diagrama</summary>

```text
   Usuario
      │  pulsa un botón / elige una opción
      ▼
 ┌──────────────────────────┐  procesarAccion / guardar / cargar ┌───────────────┐   ejecuta / persiste   ┌────────────────────────────┐
 │  VISTA                   │ ─────────────────────────────────► │  CONTROLADOR  │ ─────────────────────► │  MODELO & PERSISTENCIA     │
 │  VistaGUI / VistaConsola │                                    │  Controlador  │ ◄───────────────────── │  Juego, Jugador, Cartas,   │
 │  (implementan VistaJuego)│ ◄───────────────────────────────── │               │ Resultado / Excepción  │  Repositorios, Excepciones │
 └──────────────────────────┘  mostrarMensaje/Estado/Error       └───────────────┘                        └────────────────────────────┘
```

</details>

### Responsabilidades

| Capa | Paquete | Qué hace | Qué **no** hace |
|---|---|---|---|
| **Modelo** | `modelo`, `modelo.pokemones`, `modelo.CartasEntrenador`, `modelo.persistencia`, `modelo.excepciones` | Contiene las reglas del juego, el estado de la partida, la validación de mazos/estados, la lectura/escritura de archivos `.txt` y las excepciones propias. | No imprime en consola, no lee teclado y no usa componentes de Swing. |
| **Vista** | `vista` | Muestra el tablero, menús, diálogos y mensajes de error (`VistaGUI`, `VentanaInicioPokemon` y `VistaConsola`). | No modifica el modelo ni accede directamente a archivos (`java.io` / `java.nio`). |
| **Controlador** | `controlador` | Coordina las peticiones de la vista con el modelo y los repositorios de persistencia; captura las excepciones específicas y ordena a la vista actualizarse o mostrar errores. | No conoce las clases concretas de la vista ni contiene reglas del juego. |

La vista y el controlador se comunican a través de la interfaz **`VistaJuego`** y el `enum` **`Accion`** (que incluye las acciones de juego y `GUARDAR_PARTIDA`).

---

## 💾 Persistencia en Archivos de Texto

La persistencia está implementada en el paquete `modelo.persistencia` (`ArchivosTexto`, `LectorSecciones`, `RepositorioMazos` y `RepositorioPartidas`) utilizando `java.nio.file` (`Files`, `Path`, `DirectoryStream`) con codificación **UTF-8**.

* **Ubicación de archivos:**
  * Mazos guardados: `datos/mazos/<nombre>.txt`
  * Partidas guardadas: `datos/partidas/<nombre>.txt`
* **Archivos de ejemplo incluidos en el repositorio:**
  * Mazo de ejemplo: `datos/mazos/Mazo_Dragon_Tormenta.txt`
  * Partida guardada de ejemplo: `datos/partidas/Partida_Ejemplo.txt`

### Formato de los archivos (`.txt`)

Todos los archivos usan una estructura legible por secciones entre corchetes (`[seccion]`) y pares `clave=valor` (las líneas vacías se ignoran y el carácter BOM UTF-8 `\uFEFF` se limpia automáticamente).

#### 1. Formato de archivo de mazo (`datos/mazos/<nombre>.txt`)

```ini
[mazo]
version=1
energia=AGUA
[cartas]
Magikarp=2
Gyarados=2
Squirtle=2
Wartortle=2
Blastoise=2
Articuno ex=2
Misty=2
Poké Ball=2
Poción=2
Turbo Velocidad=2
```

* **`[mazo]`**:
  * `version`: versión del formato (actualmente `1`).
  * `energia`: tipo de energía asociado al mazo (`AGUA`, `FUEGO`, `ELECTRICO`, `PSIQUICO`, `INCOLORO`).
* **`[cartas]`**:
  * Cada línea sigue el formato `<NombreCarta>=<cantidad>`.
  * Al cargar el archivo, `CatalogoCartas.crear(...)` instancia los objetos reales y `Juego.validarMazo(...)` verifica que el mazo cumpla las reglas (exactamente 20 cartas, máximo 2 copias por carta y al menos 6 Pokémon básicos).

#### 2. Formato de archivo de partida (`datos/partidas/<nombre>.txt`)

```ini
[partida]
version=1
turno=4
soporteUsado=false
yaAtaco=false
[jugadorActual]
nombre=Ash
puntos=1
energia=1
tipoEnergia=ELECTRICO
activo=Pikachu|10|2|false|false
banco1=Zapdos ex|0|1|false|false
banco2=-
mano=Raichu;Poción;Poké Ball;Mewtwo ex
mazo=Jigglypuff;Wigglytuff;Turbo Velocidad;Investigación del Profesor;Pikachu
[jugadorRival]
nombre=Misty
puntos=0
energia=0
tipoEnergia=AGUA
activo=Wartortle|20|1|false|false
banco1=Articuno ex|0|0|false|false
banco2=Magikarp|0|0|false|false
mano=Blastoise;Misty;Poción;Squirtle
mazo=Gyarados;Squirtle;Magikarp;Gyarados;Blastoise
```

* **`[partida]`**:
  * `version`: versión del formato (`1`).
  * `turno`: número del turno actual (entero $\ge 1$).
  * `soporteUsado`: `true` o `false` (indica si el jugador activo ya jugó una carta de Soporte en este turno).
  * `yaAtaco`: `true` o `false` (indica si el jugador activo ya atacó en este turno).
* **`[jugadorActual]` y `[jugadorRival]`**:
  * `nombre`: nombre del entrenador.
  * `puntos`: puntos de premio acumulados ($0$ a $2$ en partidas en curso).
  * `energia`: energía disponible para adjuntar en el turno actual.
  * `tipoEnergia`: elemento de energía del jugador.
  * `activo`, `banco1`, `banco2`: `-` si el espacio está vacío, o `<NombreCarta>|<dañoAcumulado>|<energiaAcumulada>|<turboVelocidadUsada>|<evolucionBloqueada>`. Al cargar, los PS actuales se reconstruyen restando `dañoAcumulado` a los PS base de la carta.
  * `mano` y `mazo`: lista de nombres de cartas separados por `;`. En `mazo`, las cartas se guardan desde el tope de la pila hasta el fondo para mantener el orden exacto de robo.

---

## ⚠️ Manejo de Excepciones

Todas las excepciones propias se encuentran en el paquete `modelo.excepciones` y son *checked exceptions* (heredan de `Exception`). El modelo y la capa de persistencia las lanzan cuando detectan una violación de reglas o un error de archivo, y el `Controlador` las atrapa de forma específica para mostrar mensajes claros en la vista sin bloques `catch` vacíos ni `catch (Exception e)` genéricos.

| Excepción | Hereda de | Dónde se lanza y por qué |
|---|---|---|
| `MazoInvalidoException` | `Exception` | En `Juego.validarMazo` y `CreadorMazosPDefecto` cuando un mazo no tiene 20 cartas, supera 2 copias de una misma carta, tiene menos de 6 Pokémon básicos o su nombre no corresponde a ningún mazo. |
| `AccionNoPermitidaException` | `Exception` | En `Juego` cuando se intenta realizar una jugada inválida según las reglas del turno (atacar o evolucionar en el primer turno, usar más de un Soporte por turno, adjuntar más de una energía, retirar sin energía suficiente o guardar una partida ya terminada). |
| `EntradaInvalidaException` | `Exception` | En `Juego.validarNombre` y `ArchivosTexto.ruta` cuando el nombre del jugador o del archivo está vacío, supera la longitud máxima o contiene caracteres reservados (`;`, `,`, `\|`, `=`, rutas inválidas). |
| `PersistenciaException` | `Exception` | Excepción base del paquete `modelo.persistencia` para errores de entrada/salida (`IOException`) al leer, escribir o listar archivos en disco. |
| `ArchivoNoEncontradoException` | `PersistenciaException` | En `ArchivosTexto.leer` cuando se intenta cargar un mazo o partida cuyo archivo `.txt` no existe (`NoSuchFileException`). |
| `ArchivoCorruptoException` | `PersistenciaException` | En `LectorSecciones`, `RepositorioMazos`, `RepositorioPartidas` y `Juego.restaurar` cuando un archivo `.txt` tiene formato inválido, secciones o campos faltantes/duplicados, codificación no UTF-8 o estados imposibles (PS $\le 0$, daño negativo, etc.). |
| `CartaDesconocidaException` | `Exception` | En `CatalogoCartas.crear` cuando se solicita instanciar una carta cuyo nombre no existe en el catálogo registrado. |

---

## 🗂️ Estructuras de Datos Utilizadas

| Estructura | Ubicación en el código | Justificación |
|---|---|---|
| `Deque<Carta>` (`ArrayDeque`) | `Jugador.mazo` | Modela la baraja como una pila LIFO: robar una carta (`pop()`) extrae siempre el tope en tiempo $O(1)$ sin desplazar el resto de elementos como ocurriría al eliminar el índice `0` de un `ArrayList`, y conserva el orden exacto al serializar/restaurar la partida. |
| `Map<String, Supplier<Carta>>` (`HashMap`) | `CatalogoCartas.CATALOGO` | Asocia cada nombre de carta con su constructor (`Supplier`) para instanciar cartas leídas desde archivos `.txt` en tiempo promedio $O(1)$, evitando cadenas extensas de condicionales `if/else` o `switch`. |
| `Map<String, Integer>` (`HashMap` / `LinkedHashMap`) | `Juego.validarMazo`, `RepositorioMazos.guardar` | Permite contabilizar en una sola pasada $O(n)$ cuántas copias existen de cada carta para validar el límite de 2 copias y agrupar cantidades al guardar un mazo, preservando el orden de inserción con `LinkedHashMap`. |
| `Map<String, Map<String, String>>` (`LinkedHashMap`) | `LectorSecciones.secciones` | Organiza cada sección `[nombre]` y sus pares `clave=valor` para consultar campos en $O(1)$ por nombre y detectar secciones o claves duplicadas inmediatamente a través del valor de retorno de `put()`. |
| `TreeSet<String>` (`CASE_INSENSITIVE_ORDER`) | `ArchivosTexto.listar`, `CatalogoCartas.nombresDisponibles` | Mantiene los nombres de archivos guardados y las cartas del catálogo ordenados alfabéticamente de forma automática y evita duplicados por diferencias entre mayúsculas y minúsculas en sistemas de archivos como Windows. |
| Arreglo fijo `Pokemon[2]` | `Jugador.Banco` | El reglamento limita el banco estrictamente a 2 espacios posicionales (`Banco 1` y `Banco 2`); un arreglo de longitud fija evita redimensionamientos innecesarios y permite acceso directo $O(1)$ por índice. |

---

## 🚀 Instrucciones de ejecución

### Requisitos

- **JDK 21** o superior (`java -version` y `javac -version` deben mostrar 21+).
- Para el modo **GUI**, un entorno con pantalla (abre ventanas Swing). El modo **consola** funciona en cualquier terminal.

### 1. Clonar el repositorio

```bash
git clone <URL_DEL_REPOSITORIO_EN_GITHUB>
cd <CARPETA_DEL_REPOSITORIO>
```

### 2. Compilar

**Linux / macOS**

```bash
javac -encoding UTF-8 -d bin $(find src -name "*.java")
```

**Windows (PowerShell)**

```powershell
javac -encoding UTF-8 -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
```

### 3. Ejecutar (consola o GUI)

Las imágenes de las cartas están en `src/Imagenes`, por eso `src` también va en el classpath. Hay un único punto de entrada, `Main`, que al arrancar pregunta qué vista usar:

**Linux / macOS**

```bash
java -cp bin:src Main
```

**Windows (PowerShell)**

```powershell
java -cp "bin;src" Main
```

Se muestra el selector de modo:

```text
Selecciona modo de vista: [1] Interfaz Gráfica  [2] Consola
```

| Modo | Qué escribir | Qué pasa |
|:-:|:-:|---|
| **GUI** | `1` | Se abre la ventana de inicio con la interfaz gráfica Swing. |
| **Consola** | `2` | La partida se juega por teclado en la misma terminal. |

Si se escribe algo distinto de `1` o `2` (texto, vacío u otro número), la pregunta se repite sin cerrar el programa.

> 💡 **Con VS Code:** abre la carpeta del proyecto con el *Extension Pack for Java* y ejecuta `Main.java` (el código fuente está en `src` y la salida compilada en `bin`).

---

## 🎮 Cómo se juega

1. En el menú inicial puedes **iniciar una partida nueva** (ingresando los nombres de ambos entrenadores y eligiendo entre los mazos predefinidos o cualquier mazo `.txt` guardado en `datos/mazos/`), **cargar una partida guardada** desde `datos/partidas/`, **guardar/exportar un mazo** o consultar las cartas de los mazos disponibles.
2. Al iniciar una partida nueva se reparte una mano inicial de **5 cartas**. Si no hay ningún Pokémon básico, se hace **mulligan** (se devuelve la mano al mazo y se reparte de nuevo).
3. Cada jugador coloca un **Pokémon activo** y, opcionalmente, hasta **2 Pokémon en el banco**.
4. En su turno, el jugador activo puede realizar las siguientes acciones (`enum Accion`):

| Acción | Botón (GUI) | Descripción |
|---|:-:|---|
| `ADJUNTAR_ENERGIA` | **Adjuntar energía** | Adjunta la energía del turno a un Pokémon propio (activo o banco). |
| `PONER_BANCO` | **Poner en banco** | Selecciona un Pokémon básico de tu mano; va al activo si no hay uno, o al banco si hay espacio. |
| `RETIRAR` | **Retirar activo** | Cambia el activo por uno del banco pagando el costo de retirada en energías descartadas. |
| `EVOLUCIONAR` | **Evolucionar** | Selecciona la carta de evolución en tu mano y elige el Pokémon a evolucionar. |
| `ENTRENADOR` | **Jugar entrenador** | Selecciona la carta en tu mano; objetos ilimitados, soportes máximo 1 por turno. |
| `ATACAR` | **Atacar** | Una sola vez por turno. |
| `PASAR_TURNO` | **Pasar turno** | Cede el turno al rival. |
| `GUARDAR_PARTIDA` | **Guardar partida** | Guarda el estado completo de la partida en `datos/partidas/<nombre>.txt` para retomarla después. |

### 📜 Reglas principales

- **Primer turno:** nadie roba carta en su primer turno, nadie puede evolucionar y **el primer jugador no puede atacar**.
- **Ataque:** una vez por turno. Se puede usar el primer ataque del Pokémon si tiene energía suficiente; el segundo ataque solo lo tienen disponible los Pokémon **ex**. El costo de cada ataque es una cantidad de energías acumuladas.
- **Retirada:** cada Pokémon tiene su propio costo de retirada (los Pokémon ex pagan 3).
- **Entrenadores:** los objetos son ilimitados; los soportes, máximo 1 por turno.
- **Poké Ball:** no se puede usar si la mano ya tiene 10 cartas.

### 🌱 Evolución

| Carta | Etapa | Evoluciona de | Tipo | PS | Retirada | Ataque (energías) — daño |
|---|:-:|---|:-:|:-:|:-:|---|
| Raichu | Fase 1 | Pikachu | ⚡ Eléctrico | 100 | 1 | Trueno (2) — 60 |
| Charmeleon | Fase 1 | Charmander | 🔥 Fuego | 90 | 2 | Garra Ígnea (2) — 50 |
| Charizard | Fase 2 | Charmeleon | 🔥 Fuego | 150 | 2 | Giro Fuego (4) — 120 |
| Wartortle | Fase 1 | Squirtle | 💧 Agua | 80 | 1 | Salpicadura (2) — 40 |
| Blastoise | Fase 2 | Wartortle | 💧 Agua | 150 | 3 | Hidrobomba (3) — 100 |
| Wigglytuff | Fase 1 | Jigglypuff | ☆ Incoloro | 110 | 2 | Bofetón (2) — 50 |
| Gyarados | Fase 1 | Magikarp | 💧 Agua | 150 | 4 | Hiperrayo (4) — 100 |

- Una Fase 1 se coloca sobre su básico y una Fase 2 solo sobre su Fase 1.
- Nadie puede evolucionar en su primer turno, ni evolucionar un Pokémon que entró en juego ese mismo turno, ni evolucionar dos veces al mismo Pokémon en un turno.
- Solo los Pokémon **básicos** se pueden bajar desde la mano; las evoluciones únicamente se juegan sobre un Pokémon que ya está en el campo.
- Al evolucionar se conservan las energías y el daño recibido: los PS actuales son los PS de la evolución menos el daño (Charmander con 20/60 pasa a Charmeleon con 50/90).

### 🏆 Condiciones de victoria

- Acumular **3 puntos de premio** (1 por Pokémon derrotado, **2** si es Pokémon-ex).
- Que el rival **no pueda robar** carta al inicio de su turno (mazo vacío).
- Que el rival **se quede sin Pokémon** en juego (ni activo ni banco).

Cuando un Pokémon llega a 0 PS sale del campo y el rival elige un reemplazo de su banco.

### ⚔️ Debilidades

Cada ataque define a qué tipo de Pokémon le hace **+20 de daño** (columna "+20 contra" de la tabla de Pokémon). Los ataques sin valor en esa columna no tienen bono.

---

## 🃏 Cartas implementadas

### Pokémon

| Pokémon | Tipo | PS | Retirada | Ataque 1 (energías) — daño | +20 contra | Ataque 2 (energías) — daño | +20 contra |
|---|:-:|:-:|:-:|---|:-:|---|:-:|
| Pikachu | ⚡ Eléctrico | 60 | 1 | Mordisco (1) — 20 | 💧 Agua | — | — |
| Charmander | 🔥 Fuego | 60 | 1 | Ascuas (2) — 30 | 💧 Agua | — | — |
| Squirtle | 💧 Agua | 60 | 1 | Placaje (1) — 20 | 🔥 Fuego | — | — |
| Jigglypuff | ☆ Incoloro | 70 | 1 | Golpe (1) — 20 | — | — | — |
| Magikarp | 💧 Agua | 30 | 1 | Golpe (2) — 10 | 🔥 Fuego | — | — |
| Snorlax | ☆ Incoloro | 150 | 1 | Golpe Cuerpo (3) — 100 | — | — | — |
| **Mewtwo ex** | 🔮 Psíquico | 150 | 3 | Ataque Psíquico (2) — 50 | ☆ Incoloro | Psicorrayo (3) — 150 | ☆ Incoloro |
| **Zapdos ex** | ⚡ Eléctrico | 130 | 3 | Picotazo (2) — 30 | — | Tormenta Eléctrica (3) — 90 | 💧 Agua |
| **Moltres ex** | 🔥 Fuego | 130 | 3 | Aleteo (1) — 30 | 💧 Agua | Danza Infernal (3) — 70 | 💧 Agua |
| **Articuno ex** | 💧 Agua | 130 | 3 | Viento Helado (1) — 30 | 🔥 Fuego | Ventisca (3) — 100 | 🔥 Fuego |

Las 7 evoluciones están en la tabla de la sección [Evolución](#-evolución).

### Entrenadores

| Carta | Tipo | Efecto |
|---|:-:|---|
| Investigación del Profesor | Soporte | Descarta tu mano y roba 2 cartas del mazo. |
| Poción | Objeto | Cura hasta 20 PS a uno de tus Pokémon en juego, sin superar sus PS máximos. Si el Pokémon no tiene daño, la carta no se puede usar. |
| Poké Ball | Objeto | Busca en tu mazo 1 Pokémon básico que no sea ex y ponlo en tu mano. |
| Turbo Velocidad | Objeto | Reduce en 1 el costo de retirada del Pokémon activo este turno. |
| Misty | Soporte | Suma 3 energías a uno de tus Pokémon de tipo Agua. |

---

## 🃏 Mazos predefinidos

Cada mazo tiene **exactamente 20 cartas**, con **máximo 2 copias** de cada una y **al menos 6 Pokémon básicos** (las cartas de evolución no cuentan como básicos). El modelo valida estas reglas tanto al iniciar partida como al guardar o cargar un mazo desde archivo (`Juego.validarMazo`).

| Mazo | Pokémon básicos (2 copias c/u) | Evoluciones (2 copias c/u) | Entrenadores (2 copias c/u) |
|:-:|---|---|---|
| **Agua** | Squirtle, Magikarp, Articuno ex | Wartortle, Blastoise, Gyarados | Misty, Poké Ball, Poción, Turbo Velocidad |
| **Fuego** | Charmander, Moltres ex, Jigglypuff, Snorlax | Charmeleon, Charizard, Wigglytuff | Poké Ball, Poción, Turbo Velocidad |
| **Rayo** | Pikachu, Zapdos ex, Mewtwo ex, Jigglypuff | Raichu, Wigglytuff | Poké Ball, Poción, Turbo Velocidad, Inv. del Profesor |

El mazo Agua tiene 6 Pokémon básicos y los mazos Fuego y Rayo tienen 8.

---

## 🌿 Flujo de trabajo en GitHub

- La entrega final se encuentra en la rama **`main`**.
- Cada integrante trabaja en su propia rama de funcionalidad y los cambios se integran a `main` mediante **Pull Requests** revisados y commits descriptivos.

---

<div align="center">

Hecho con ☕ y Java por el equipo de **Pokémon TCG Univalle**

</div>
