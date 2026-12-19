package utils;

/**
 * Excepción verificada que indica que un RUT no cumple el formato
 * o el dígito verificador esperado por el sistema.
 */
public class RutInvalidoException extends Exception {

    /**
     * Crea la excepción con un mensaje descriptivo.
     *
     * @param mensaje motivo por el cual el RUT es inválido.
     */
    public RutInvalidoException(String mensaje) {
        super(mensaje);
    }
}
