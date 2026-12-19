package utils;

/**
 * Excepción verificada para datos con formato o valor incorrecto
 * (campos vacíos, números fuera de rango, líneas mal formadas en un archivo).
 */
public class DatoInvalidoException extends Exception {

    /**
     * Crea la excepción con un mensaje descriptivo.
     *
     * @param mensaje detalle del dato inválido.
     */
    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }

    /**
     * Crea la excepción conservando la causa original.
     *
     * @param mensaje detalle del dato inválido.
     * @param causa   excepción que originó el problema.
     */
    public DatoInvalidoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
