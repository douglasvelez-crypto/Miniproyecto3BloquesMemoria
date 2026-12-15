# Bloques de memoria

Miniproyecto 3 — Programación Orientada a Eventos (750014C), Universidad del Valle.
Juego de memoria para un jugador en **JavaFX** que guarda y recupera la partida con **serialización de Java 17** (`ObjectOutputStream` / `ObjectInputStream`).

**Integrantes:** Douglas Velez Monginaite y Nicolas Revelo Noreña.
## Cómo jugar

1. Elige un nivel (Fácil 2×4, Intermedio 4×4, Avanzado 4×6) y pulsa **Nueva partida**.
2. Voltea dos bloques por turno. Si coinciden, quedan visibles (✓). Si no, se ocultan tras un segundo.
3. La partida termina al encontrar todas las parejas y muestra el total de intentos.
4. **Guardar partida** se habilita solo entre intentos. **Continuar partida** recupera el tablero guardado, incluso después de cerrar la aplicación.

## Requisitos

- **JDK 17 o superior** (el proyecto compila con `release 17`).
- **IntelliJ IDEA** (Community o Ultimate). Trae Maven incluido; no hace falta instalar JavaFX por separado, Maven lo descarga.

## Ejecutar en IntelliJ IDEA

1. `File > Open…` y selecciona el archivo **`pom.xml`** (o la carpeta del proyecto) → **Open as Project**.
2. Verifica el JDK: `File > Project Structure > Project > SDK` debe ser 17 o superior.
3. Espera a que Maven termine de importar las dependencias (barra de progreso abajo a la derecha).
4. Abre `src/main/java/co/edu/univalle/memoria/Launcher.java`, clic derecho → **Run 'Launcher.main()'**.

> Ejecuta siempre **`Launcher`**, no `MemoriaApp`. `Launcher` no extiende `Application` y evita el error
> *"JavaFX runtime components are missing"* cuando JavaFX llega como dependencia de Maven.

Alternativa desde el panel de Maven: `Plugins > javafx > javafx:run`.

## Ejecutar desde la terminal

```bash
mvn javafx:run      # abre la aplicación
mvn test            # ejecuta las pruebas automáticas
```

## Estructura (MVC, con la lógica separada de la interfaz)

```
src/main/java/co/edu/univalle/memoria/
├── Launcher.java, MemoriaApp.java        # arranque de JavaFX
├── model/                                # lógica del juego, sin JavaFX
│   ├── Nivel.java                        # tamaños de tablero y parejas
│   ├── Juego.java                        # reglas: seleccionar, comparar, pausa, terminar
│   ├── EstadoPartida.java                # clase Serializable con lo que se guarda + validación
│   ├── EstadoBloque.java, ResultadoSeleccion.java
│   └── PartidaException.java, SinPartidaGuardadaException.java
├── persistence/PartidaRepositorio.java   # guardar/cargar con ObjectOutputStream/ObjectInputStream
├── controller/MemoriaController.java     # eventos de la interfaz + PauseTransition
└── view/BloqueButton.java                # botón que dibuja un bloque
src/main/resources/.../view/              # memoria-view.fxml y memoria.css
src/test/java/...                         # pruebas JUnit 5 (modelo y persistencia)
```

## Qué se serializa y cómo se recupera

La clase `EstadoPartida implements Serializable` guarda:

- el **nivel**,
- el **símbolo de cada bloque en su posición** (`String[]`),
- qué bloques ya están **emparejados** (`boolean[]`),
- el número de **intentos**.

Al continuar, `Juego.desdeEstado(...)` reconstruye la misma distribución: los emparejados se ven y los demás quedan ocultos. Las parejas encontradas se calculan a partir de los bloques emparejados.

- **Escritura:** `PartidaRepositorio.guardar` escribe primero un archivo temporal con `try` con recursos y, solo si termina bien, reemplaza el anterior (`partida_guardada.dat`). Así un fallo no daña la partida previa y el guardado se confirma únicamente si fue exitoso.
- **Lectura:** `PartidaRepositorio.cargar` abre el flujo con `try` con recursos, aplica un `ObjectInputFilter` que solo admite las clases del modelo, **comprueba el tipo** del objeto leído (`instanceof EstadoPartida`) y luego llama a `validar()`.
- **Validaciones:** tamaño acorde al nivel, cada símbolo exactamente dos veces, parejas marcadas completas, intentos coherentes y que la partida no esté ya terminada.
- **Errores:** sin archivo → «No hay una partida guardada». Archivo dañado, de otro tipo o con datos inválidos → mensaje de error y se puede iniciar una partida nueva desde la misma ventana.

El archivo `partida_guardada.dat` se crea en la carpeta desde la que se ejecuta la aplicación (en IntelliJ, la raíz del proyecto) y está en el `.gitignore`.

### Pruebas automáticas (`mvn test`)

27 pruebas JUnit 5, todas pasan: `JuegoTest` (reglas, niveles, pausa, guardado entre intentos) y `PartidaRepositorioTest` (ida y vuelta, reemplazo, archivo inexistente, vacío, aleatorio, de otro tipo, estado alterado, fallo al guardar).

### Pruebas mínimas del enunciado

| Caso | Qué se probó | Resultado |
|------|--------------|-----------|
| **P01** Parejas y niveles | Cada símbolo aparece dos veces en los tres niveles; cada nivel se completa; dos símbolos iguales, dos distintos, clic repetido sobre el mismo bloque, clic sobre un bloque emparejado y tercer clic durante la pausa | Pasa (`JuegoTest` + simulación de la interfaz) |
| **P02** Recuperación tras reiniciar | Encontrar una pareja, guardar entre intentos, cerrar, reabrir, continuar: se conservan nivel, posición de cada símbolo, parejas visibles e intentos; se completa la partida recuperada | Pasa (`PartidaRepositorioTest` + simulación de la interfaz con ventana nueva) |
| **P03** Archivos problemáticos | «Continuar partida» sin archivo y con un archivo inválido: mensaje correcto y se puede iniciar una partida nueva | Pasa (`PartidaRepositorioTest` + simulación de la interfaz) |