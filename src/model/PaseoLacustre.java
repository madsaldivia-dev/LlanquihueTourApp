package model;

import utils.Validador;

/**
 * Paseo en embarcación por un lago. Tiene un recargo del 10 % sobre
 * el precio base por el combustible y el uso de la embarcación.
 */
public class PaseoLacustre extends PaqueteTuristico {

    /** Recargo aplicado al precio base por persona. */
    public static final double RECARGO_EMBARCACION = 0.10;

    private String embarcacion;
    private double duracionHoras;

    /**
     * @param embarcacion   tipo de embarcación (lancha, catamarán, velero...).
     * @param duracionHoras duración de la navegación en horas (mayor que cero).
     * @see PaqueteTuristico#PaqueteTuristico(String, String, String, double, int, Guia)
     */
    public PaseoLacustre(String codigo, String nombre, String descripcion, double precioBase,
                         int cupos, Guia guia, String embarcacion, double duracionHoras) {
        super(codigo, nombre, descripcion, precioBase, cupos, guia);
        setEmbarcacion(embarcacion);
        setDuracionHoras(duracionHoras);
    }

    public String getEmbarcacion() {
        return embarcacion;
    }

    public void setEmbarcacion(String embarcacion) {
        this.embarcacion = Validador.textoNoVacio(embarcacion, "embarcación");
    }

    public double getDuracionHoras() {
        return duracionHoras;
    }

    public void setDuracionHoras(double duracionHoras) {
        if (duracionHoras <= 0) {
            throw new IllegalArgumentException("La duración debe ser mayor que cero.");
        }
        this.duracionHoras = duracionHoras;
    }

    /** Precio base por persona más el recargo de la embarcación. */
    @Override
    public double calcularPrecio(int personas) {
        return getPrecioBase() * (1 + RECARGO_EMBARCACION) * Validador.enteroPositivo(personas, "personas");
    }

    @Override
    protected String getTipo() {
        return "Paseo lacustre";
    }

    @Override
    protected String detalleEspecifico() {
        return "Embarcación : %s | Navegación: %.1f horas".formatted(embarcacion, duracionHoras);
    }
}
