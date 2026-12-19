package utils;

/**
 * Utilidades estáticas de validación reutilizadas por las clases del modelo
 * para no repetir las mismas comprobaciones en cada setter.
 */
public final class Validador {

    private Validador() {
        // Clase utilitaria: no se instancia.
    }

    /**
     * Verifica que un texto no sea nulo ni esté en blanco.
     *
     * @param valor  texto a validar.
     * @param campo  nombre del campo, usado en el mensaje de error.
     * @return el texto sin espacios al inicio y al final.
     * @throws IllegalArgumentException si el texto es nulo o está en blanco.
     */
    public static String textoNoVacio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El campo '" + campo + "' no puede estar vacío.");
        }
        return valor.trim();
    }

    /**
     * Verifica que un número sea estrictamente positivo.
     *
     * @param valor valor a validar.
     * @param campo nombre del campo, usado en el mensaje de error.
     * @return el mismo valor, si es válido.
     * @throws IllegalArgumentException si el valor es cero o negativo.
     */
    public static int enteroPositivo(int valor, String campo) {
        if (valor <= 0) {
            throw new IllegalArgumentException("El campo '" + campo + "' debe ser mayor que cero.");
        }
        return valor;
    }

    /**
     * Verifica que un correo tenga un formato básico (algo@dominio.ext).
     *
     * @param email correo a validar.
     * @return el correo sin espacios sobrantes.
     * @throws IllegalArgumentException si el formato no es válido.
     */
    public static String email(String email) {
        String limpio = textoNoVacio(email, "email");
        if (!limpio.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new IllegalArgumentException("El email '" + email + "' no tiene un formato válido.");
        }
        return limpio;
    }

    /**
     * Verifica que un teléfono contenga entre 8 y 12 dígitos
     * (se admite un prefijo '+').
     *
     * @param telefono teléfono a validar.
     * @return el teléfono sin espacios sobrantes.
     * @throws IllegalArgumentException si el formato no es válido.
     */
    public static String telefono(String telefono) {
        String limpio = textoNoVacio(telefono, "teléfono");
        if (!limpio.matches("\\+?[0-9]{8,12}")) {
            throw new IllegalArgumentException("El teléfono '" + telefono + "' debe tener entre 8 y 12 dígitos.");
        }
        return limpio;
    }
}
