package co.edu.univalle.memoria.persistence;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.edu.univalle.memoria.model.EstadoPartida;
import co.edu.univalle.memoria.model.Juego;
import co.edu.univalle.memoria.model.Nivel;
import co.edu.univalle.memoria.model.PartidaException;
import co.edu.univalle.memoria.model.SinPartidaGuardadaException;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PartidaRepositorioTest {

    @TempDir
    Path carpeta;

    private Path archivo;
    private PartidaRepositorio repositorio;

    @BeforeEach
    void preparar() {
        archivo = carpeta.resolve("partida.dat");
        repositorio = new PartidaRepositorio(archivo);
    }

    private static Juego partidaConUnaPareja(Nivel nivel, long semilla) {
        Juego juego = Juego.nueva(nivel, new Random(semilla));
        for (int j = 1; j < juego.getTotalBloques(); j++) {
            if (juego.getSimbolo(j).equals(juego.getSimbolo(0))) {
                juego.seleccionar(0);
                juego.seleccionar(j);
                break;
            }
        }
        return juego;
    }

    @Test
    void guardarYCargarConservaNivelSimbolosParejasEIntentos() throws PartidaException {
        Juego juego = partidaConUnaPareja(Nivel.AVANZADO, 11);
        EstadoPartida guardado = juego.aEstado();

        repositorio.guardar(guardado);
        EstadoPartida cargado = repositorio.cargar();

        assertEquals(guardado.getNivel(), cargado.getNivel());
        assertArrayEquals(guardado.getSimbolos(), cargado.getSimbolos());
        assertArrayEquals(guardado.getEmparejados(), cargado.getEmparejados());
        assertEquals(guardado.getIntentos(), cargado.getIntentos());
        assertTrue(repositorio.existe());
    }

    @Test
    void unGuardadoExitosoReemplazaElAnteriorYNoDejaTemporales() throws PartidaException, IOException {
        repositorio.guardar(partidaConUnaPareja(Nivel.FACIL, 1).aEstado());
        EstadoPartida segundo = partidaConUnaPareja(Nivel.INTERMEDIO, 2).aEstado();
        repositorio.guardar(segundo);

        assertEquals(Nivel.INTERMEDIO, repositorio.cargar().getNivel());
        try (var archivos = Files.list(carpeta)) {
            assertEquals(1, archivos.count(), "solo debe quedar el archivo de la partida");
        }
    }

    @Test
    void sinArchivoSeIndicaQueNoHayPartidaGuardada() {
        SinPartidaGuardadaException e = assertThrows(SinPartidaGuardadaException.class, repositorio::cargar);
        assertEquals("No hay una partida guardada", e.getMessage());
        assertFalse(repositorio.existe());
    }

    @Test
    void unArchivoConBytesAleatoriosEsInvalido() throws IOException {
        Files.write(archivo, "esto no es una partida".getBytes());
        PartidaException e = assertThrows(PartidaException.class, repositorio::cargar);
        assertFalse(e instanceof SinPartidaGuardadaException);
    }

    @Test
    void unArchivoVacioEsInvalido() throws IOException {
        Files.write(archivo, new byte[0]);
        assertThrows(PartidaException.class, repositorio::cargar);
    }

    @Test
    void unArchivoSerializadoDeOtroTipoSeRechaza() throws IOException {
        try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(archivo))) {
            salida.writeObject(new ArrayList<>(java.util.List.of("hola")));
        }
        assertThrows(PartidaException.class, repositorio::cargar);
    }

    @Test
    void unaCadenaSerializadaNoEsUnaPartida() throws IOException {
        try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(archivo))) {
            salida.writeObject("hola");
        }
        PartidaException e = assertThrows(PartidaException.class, repositorio::cargar);
        assertTrue(e.getMessage().contains("no contiene una partida"));
    }

    @Test
    void unEstadoInconsistenteSeRechazaAlCargar() throws IOException {
        // Tipo correcto, datos imposibles: solo hay 3 bloques para un nivel de 8.
        EstadoPartida alterado = new EstadoPartida(Nivel.FACIL, new String[] {"★", "★", "◆"},
                new boolean[3], 0);
        try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(archivo))) {
            salida.writeObject(alterado);
        }
        assertThrows(PartidaException.class, repositorio::cargar);
    }

    @Test
    void unaParejaMarcadaAMediasSeRechaza() throws IOException {
        String[] simbolos = {"★", "★", "◆", "◆", "●", "●", "▲", "▲"};
        boolean[] emparejados = new boolean[8];
        emparejados[0] = true; // su compañero (índice 1) no está emparejado
        EstadoPartida alterado = new EstadoPartida(Nivel.FACIL, simbolos, emparejados, 1);
        try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(archivo))) {
            salida.writeObject(alterado);
        }
        assertThrows(PartidaException.class, repositorio::cargar);
    }

    @Test
    void siFallaElGuardadoSeInformaYNoSeCreaArchivo() {
        PartidaRepositorio sinCarpeta = new PartidaRepositorio(carpeta.resolve("no-existe").resolve("p.dat"));
        PartidaException e = assertThrows(PartidaException.class,
                () -> sinCarpeta.guardar(partidaConUnaPareja(Nivel.FACIL, 5).aEstado()));
        assertTrue(e.getMessage().startsWith("No se pudo guardar"));
        assertFalse(sinCarpeta.existe());
    }

    @Test
    void noSeGuardaUnEstadoInvalido() {
        EstadoPartida invalido = new EstadoPartida(Nivel.FACIL, new String[] {"★"}, new boolean[1], 0);
        assertThrows(PartidaException.class, () -> repositorio.guardar(invalido));
        assertFalse(repositorio.existe());
    }
}
