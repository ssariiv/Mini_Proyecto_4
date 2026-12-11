<div align="center">

# ⚡🔥 Pokémon TCG Univalle 💧🔮

### Simulación del *Pokémon TCG Pocket* — expansión **Genetic Apex** — con patrón **Modelo-Vista-Controlador**, jugable por **consola** o por **interfaz gráfica (Java Swing)**

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Patrón](https://img.shields.io/badge/Patr%C3%B3n-MVC-purple)
![Vistas](https://img.shields.io/badge/Vistas-Consola%20%7C%20Java%20Swing-blue)
![Curso](https://img.shields.io/badge/Curso-Programaci%C3%B3n%20Orientada%20a%20Eventos-green)

*Mini Proyecto 3 — Programación Orientada a Eventos · Universidad del Valle (Tuluá)*

</div>

---

## 📖 Descripción

**Pokémon TCG Univalle** es un juego de cartas para dos jugadores (en el mismo computador, por turnos). Modela las mecánicas esenciales de la primera expansión de *Pokémon TCG Pocket*, **Genetic Apex**: elegir un mazo, robar cartas, adjuntar energía, jugar cartas de entrenador, mantener un banco de Pokémon, retirar, **evolucionar** y atacar.

En este **Mini Proyecto 3** se unieron la versión por consola (Mini Proyecto 1) y la versión gráfica (Mini Proyecto 2) reorganizando el código bajo el patrón **Modelo-Vista-Controlador (MVC)**. La misma partida se puede jugar por consola o por GUI cambiando únicamente la vista, sin tocar la lógica del juego. No se agregaron cartas ni reglas nuevas respecto a los mini proyectos anteriores.

El proyecto está construido con **Java 21 estándar** (sin librerías externas).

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
    end

    U -->|"pulsa un botón / elige una opción"| V
    V -->|"procesarAccion(Accion)"| C
    C -->|"valida y ejecuta la acción"| M
    M -->|"Resultado"| C
    C -->|"mostrarMensaje / mostrarEstado / mostrarError"| V
    V -->|"muestra el tablero"| U
```

<details>
<summary>Versión en texto del diagrama</summary>

```text
   Usuario
      │  pulsa un botón / elige una opción
      ▼
 ┌──────────────────────────┐   procesarAccion(Accion)   ┌───────────────┐   valida y ejecuta   ┌──────────────────────┐
 │  VISTA                   │ ─────────────────────────► │  CONTROLADOR  │ ───────────────────► │  MODELO              │
 │  VistaGUI / VistaConsola │                            │  Controlador  │ ◄─────────────────── │  Juego, Jugador,     │
 │  (implementan VistaJuego)│ ◄───────────────────────── │               │      Resultado       │  Cartas, Pokémon...  │
 └──────────────────────────┘ mostrarMensaje/Estado/Error└───────────────┘                      └──────────────────────┘
```

</details>

### Responsabilidades

| Capa | Paquete | Qué hace | Qué **no** hace |
|---|---|---|---|
| **Modelo** | `modelo` | Contiene las reglas y el estado de la partida (turnos, energía, banco, retirada, evolución, entrenadores, ataque, victoria). Devuelve un `Resultado` por cada acción. | No imprime, no lee teclado y no usa Swing. |
| **Vista** | `vista` | Muestra el estado y recoge lo que el usuario quiere hacer (`VistaGUI` y `VistaConsola`). | No llama a ningún método que modifique el modelo. |
| **Controlador** | `controlador` | Recibe las peticiones de la vista, las valida y las ejecuta en el modelo; después le pide a la vista que se redibuje. Es el único que modifica el modelo. | No conoce las clases concretas de la vista. |

La vista y el controlador solo se comunican a través de la interfaz **`VistaJuego`** (y el `enum` **`Accion`** con las 7 acciones posibles), por eso cambiar de vista implica únicamente instanciar otra clase en `Main`.

### Flujo de cada acción

1. El usuario pulsa un botón (GUI) o elige una opción del menú (consola).
2. La vista llama a `controlador.procesarAccion(...)`.
3. El controlador pide a la vista los datos que falten (carta, Pokémon, ataque) y ejecuta la acción en el modelo.
4. El modelo devuelve un `Resultado` (éxito o error + mensaje).
5. El controlador ordena a la vista mostrar el mensaje y redibujar el estado; si alguien ganó, anuncia al ganador.

---

## 🚀 Instrucciones de ejecución

### Requisitos

- **JDK 21** o superior (`java -version` y `javac -version` deben mostrar 21+).
- Para el modo **GUI**, un entorno con pantalla (abre ventanas Swing). El modo **consola** funciona en cualquier terminal.

### 1. Clonar el repositorio

```bash
git clone https://github.com/SamuelHngz/Mini-proyecto-3.git
cd Mini-proyecto-3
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

Si se escribe algo distinto de `1` o `2` (texto, vacío u otro número), la pregunta se repite.

> 💡 **Con VS Code:** abre la carpeta del proyecto con el *Extension Pack for Java* y ejecuta `Main.java` (el código fuente está en `src` y la salida compilada en `bin`).

---

## 🎮 Cómo se juega

1. Cada jugador ingresa su **nombre** y elige uno de los **3 mazos predefinidos** (Agua, Fuego o Rayo); si falta un nombre se muestra un mensaje y no se inicia la partida.
2. Se reparte una mano inicial de **5 cartas**. Si no hay ningún Pokémon básico, se hace **mulligan** (se devuelve la mano al mazo y se reparte de nuevo).
3. Cada jugador coloca un **Pokémon activo** y, opcionalmente, hasta **2 Pokémon en el banco**.
4. En su turno, el jugador activo puede realizar las siguientes acciones (son las 7 del `enum Accion`):

| Acción | Botón (GUI) | Descripción |
|---|:-:|---|
| `ADJUNTAR_ENERGIA` | **Adjuntar energía** | Adjunta la energía del turno a un Pokémon propio (activo o banco). |
| `PONER_BANCO` | **Poner en banco** | Selecciona un Pokémon básico de tu mano; va al activo si no hay uno, o al banco si hay espacio. |
| `RETIRAR` | **Retirar activo** | Cambia el activo por uno del banco pagando el costo de retirada en energías descartadas. |
| `EVOLUCIONAR` | **Evolucionar** | Selecciona la carta de evolución en tu mano y elige el Pokémon a evolucionar. |
| `ENTRENADOR` | **Jugar entrenador** | Selecciona la carta en tu mano; objetos ilimitados, soportes máximo 1 por turno. |
| `ATACAR` | **Atacar** | Una sola vez por turno. |
| `PASAR_TURNO` | **Pasar turno** | Cede el turno. |

### 🖥️ En modo consola

- Cada turno se muestra el estado y el menú **"Selecciona una acción"**, numerado del 1 al 7 en el orden de la tabla anterior.
- Cuando hay que elegir una carta, un Pokémon o un ataque, se muestra una lista numerada; con **`0`** se cancela la elección.
- Si se escribe algo que no es un número válido, la consola vuelve a preguntar (el programa no se cierra).
- Al pasar el turno aparece "Cambio de turno… Presiona ENTER" para que el siguiente jugador vea su mano.

### 🖱️ En modo GUI

- La mano del jugador actual se ve siempre en la parte inferior y el registro de eventos narra lo que pasa.
- Al pasar el turno aparece una pantalla de transición ("Continuar") para no mostrar la mano del otro jugador.

En ambos modos, las acciones que no se pueden realizar muestran un mensaje que explica el motivo (por ejemplo, *"No puedes evolucionar en tu primer turno"*).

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

## 🗂️ Mazos predefinidos

Cada mazo tiene **exactamente 20 cartas**, con **máximo 2 copias** de cada una y **al menos 6 Pokémon básicos** (las cartas de evolución no cuentan como básicos). El modelo valida estas reglas al crear a cada jugador (`Juego.validarMazo`); si un mazo no las cumple, la partida no inicia y se muestra el error.

| Mazo | Pokémon básicos (2 copias c/u) | Evoluciones (2 copias c/u) | Entrenadores (2 copias c/u) |
|:-:|---|---|---|
| **Agua** | Squirtle, Magikarp, Articuno ex | Wartortle, Blastoise, Gyarados | Misty, Poké Ball, Poción, Turbo Velocidad |
| **Fuego** | Charmander, Moltres ex, Jigglypuff, Snorlax | Charmeleon, Charizard, Wigglytuff | Poké Ball, Poción, Turbo Velocidad |
| **Rayo** | Pikachu, Zapdos ex, Mewtwo ex, Jigglypuff | Raichu, Wigglytuff | Poké Ball, Poción, Turbo Velocidad, Inv. del Profesor |

El mazo Agua tiene 6 Pokémon básicos y los mazos Fuego y Rayo tienen 8.

---

## 🌿 Flujo de trabajo en GitHub

- La entrega final se encuentra en la rama **`main`**.
- Cada integrante trabaja en su propia rama y los cambios se integran a `main` mediante **Pull Requests**, uno por cada paso o cambio.
- Se usan commits pequeños y descriptivos.
- La migración a MVC se hizo por pasos: renombrar el paquete a `modelo` y crear `Main`, sacar la entrada/salida del modelo, crear `Accion` y `VistaJuego`, crear el `Controlador`, migrar la GUI a `VistaGUI`, agregar `VistaConsola`, agregar el selector de modo y, por último, verificar la separación y documentar.

---

<div align="center">

Hecho con ☕ y Java por el equipo de **Pokémon TCG Univalle**

</div>
