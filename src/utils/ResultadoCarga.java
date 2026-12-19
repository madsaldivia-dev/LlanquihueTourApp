package utils;

import java.util.ArrayList;
import java.util.List;

/**
 * Resultado de leer un archivo .txt: los objetos creados correctamente
 * y los mensajes de las líneas que no se pudieron convertir.
 * Permite que la capa que lo use (consola o GUI) decida cómo mostrar los errores.
 *
 * @param <T> tipo de objeto que se carga.
 */
public class ResultadoCarga<T> {

    private final String archivo;
    private final List<T> datos = new ArrayList<>();
    private final List<String> errores = new ArrayList<>();

    /**
     * @param archivo nombre del archivo leído, usado en los mensajes.
     */
    public ResultadoCarga(String archivo) {
        this.archivo = archivo;
    }

    /** @param dato objeto creado correctamente. */
    public void agregarDato(T dato) {
        datos.add(dato);
    }

    /**
     * Registra un error indicando el número de línea del archivo.
     *
     * @param numeroLinea línea con problema (1 = primera línea del archivo).
     * @param mensaje     motivo del error.
     */
    public void agregarError(int numeroLinea, String mensaje) {
        errores.add("%s, línea %d: %s".formatted(archivo, numeroLinea, mensaje));
    }

    /**
     * Registra un error general del archivo (por ejemplo, que no se pudo abrir).
     *
     * @param mensaje motivo del error.
     */
    public void agregarError(String mensaje) {
        errores.add(archivo + ": " + mensaje);
    }

    public String getArchivo() {
        return archivo;
    }

    /** @return copia de los objetos cargados. */
    public List<T> getDatos() {
        return new ArrayList<>(datos);
    }

    /** @return copia de los mensajes de error. */
    public List<String> getErrores() {
        return new ArrayList<>(errores);
    }

    /** @return {@code true} si hubo al menos un error. */
    public boolean hayErrores() {
        return !errores.isEmpty();
    }

    /** @return resumen de una línea, por ejemplo "clientes.txt: 3 cargado(s), 2 con error". */
    @Override
    public String toString() {
        return "%s: %d cargado(s), %d con error".formatted(archivo, datos.size(), errores.size());
    }
}
