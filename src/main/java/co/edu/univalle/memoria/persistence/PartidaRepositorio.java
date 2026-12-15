package co.edu.univalle.memoria.persistence;

import co.edu.univalle.memoria.model.EstadoPartida;
import co.edu.univalle.memoria.model.PartidaException;
import co.edu.univalle.memoria.model.SinPartidaGuardadaException;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

/**
 * Guarda y recupera la partida en un archivo binario usando serialización de Java.
 * La aplicación conserva una sola partida: cada guardado exitoso reemplaza la anterior.
 */
public class PartidaRepositorio {
    /** Archivo por defecto, en la carpeta desde la que se ejecuta la aplicación. */
    public static final String NOMBRE_ARCHIVO = "partida_guardada.dat";

    /** Solo se aceptan las clases que forman parte de una partida guardada. */
    private static final String FILTRO =
            "co.edu.univalle.memoria.model.*;java.lang.Enum;java.lang.String;!*";

    private final Path archivo;

    public PartidaRepositorio() {
        this(Path.of(NOMBRE_ARCHIVO));
    }

    public PartidaRepositorio(Path archivo) {
        this.archivo = Objects.requireNonNull(archivo, "archivo");
    }

    public Path getArchivo() {
        return archivo;
    }

    /**
     * Escribe el estado con {@link ObjectOutputStream}. Primero escribe en un archivo temporal y
     * solo al terminar con éxito reemplaza el archivo anterior, así un fallo no daña la partida
     * guardada previamente.
     */
    public void guardar(EstadoPartida estado) throws PartidaException {
        Objects.requireNonNull(estado, "estado");
        estado.validar();

        Path temporal = archivo.resolveSibling(archivo.getFileName() + ".tmp");
        try (ObjectOutputStream salida =
                     new ObjectOutputStream(new BufferedOutputStream(Files.newOutputStream(temporal)))) {
            salida.writeObject(estado);
        } catch (IOException e) {
            borrarSilenciosamente(temporal);
            throw new PartidaException("No se pudo guardar la partida: " + e.getMessage(), e);
        }

        try {
            reemplazar(temporal);
        } catch (IOException e) {
            borrarSilenciosamente(temporal);
            throw new PartidaException("No se pudo guardar la partida: " + e.getMessage(), e);
        }
    }

    /**
     * Lee el estado con {@link ObjectInputStream}, comprueba el tipo del objeto recuperado y
     * valida sus datos antes de devolverlo.
     *
     * @throws SinPartidaGuardadaException si el archivo todavía no existe
     * @throws PartidaException            si el archivo no se puede leer o su contenido no es válido
     */
    public EstadoPartida cargar() throws PartidaException {
        if (!Files.isRegularFile(archivo)) {
            throw new SinPartidaGuardadaException();
        }
        try (ObjectInputStream entrada =
                     new ObjectInputStream(new BufferedInputStream(Files.newInputStream(archivo)))) {
            entrada.setObjectInputFilter(ObjectInputFilter.Config.createFilter(FILTRO));
            Object objeto = entrada.readObject();
            if (!(objeto instanceof EstadoPartida estado)) {
                throw new PartidaException("El archivo no contiene una partida de Bloques de memoria.");
            }
            estado.validar();
            return estado;
        } catch (PartidaException e) {
            throw e;
        } catch (IOException | ClassNotFoundException | RuntimeException e) {
            throw new PartidaException(
                    "No se pudo leer la partida guardada: el archivo está dañado o no es válido.", e);
        }
    }

    public boolean existe() {
        return Files.isRegularFile(archivo);
    }

    private void reemplazar(Path temporal) throws IOException {
        try {
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void borrarSilenciosamente(Path ruta) {
        try {
            Files.deleteIfExists(ruta);
        } catch (IOException ignorada) {
            // No hay nada más que hacer: el mensaje de error original es el importante.
        }
    }
}
