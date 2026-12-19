package utils;

/**
 * Excepción verificada que se lanza cuando se intenta reservar más
 * cupos de los disponibles en un paquete turístico (evita la sobreventa).
 */
public class CupoInsuficienteException extends Exception {

    private final int cuposSolicitados;
    private final int cuposDisponibles;

    /**
     * Crea la excepción indicando los cupos pedidos y los disponibles.
     *
     * @param cuposSolicitados cantidad de cupos que se intentó reservar.
     * @param cuposDisponibles cantidad de cupos que quedaban.
     */
    public CupoInsuficienteException(int cuposSolicitados, int cuposDisponibles) {
        super("Cupos insuficientes: se solicitaron %d y solo quedan %d."
                .formatted(cuposSolicitados, cuposDisponibles));
        this.cuposSolicitados = cuposSolicitados;
        this.cuposDisponibles = cuposDisponibles;
    }

    /** @return cupos que se intentó reservar. */
    public int getCuposSolicitados() {
        return cuposSolicitados;
    }

    /** @return cupos que quedaban disponibles. */
    public int getCuposDisponibles() {
        return cuposDisponibles;
    }
}
