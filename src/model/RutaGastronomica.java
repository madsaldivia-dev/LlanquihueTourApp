package model;

import utils.Validador;

/**
 * Paquete centrado en la gastronomía local. Si incluye almuerzo,
 * el costo del almuerzo se suma por persona.
 */
public class RutaGastronomica extends PaqueteTuristico {

    /** Costo por persona del almuerzo, en pesos chilenos. */
    public static final double COSTO_ALMUERZO = 8000;

    private String cocinaDestacada;
    private boolean incluyeAlmuerzo;

    /**
     * @param cocinaDestacada tipo de cocina que se degusta.
     * @param incluyeAlmuerzo si el paquete incluye almuerzo.
     * @see PaqueteTuristico#PaqueteTuristico(String, String, String, double, int, Guia)
     */
    public RutaGastronomica(String codigo, String nombre, String descripcion, double precioBase,
                            int cupos, Guia guia, String cocinaDestacada, boolean incluyeAlmuerzo) {
        super(codigo, nombre, descripcion, precioBase, cupos, guia);
        setCocinaDestacada(cocinaDestacada);
        this.incluyeAlmuerzo = incluyeAlmuerzo;
    }

    public String getCocinaDestacada() {
        return cocinaDestacada;
    }

    public void setCocinaDestacada(String cocinaDestacada) {
        this.cocinaDestacada = Validador.textoNoVacio(cocinaDestacada, "cocina destacada");
    }

    public boolean isIncluyeAlmuerzo() {
        return incluyeAlmuerzo;
    }

    public void setIncluyeAlmuerzo(boolean incluyeAlmuerzo) {
        this.incluyeAlmuerzo = incluyeAlmuerzo;
    }

    /** Precio base por persona, más el almuerzo cuando está incluido. */
    @Override
    public double calcularPrecio(int personas) {
        double porPersona = getPrecioBase() + (incluyeAlmuerzo ? COSTO_ALMUERZO : 0);
        return porPersona * Validador.enteroPositivo(personas, "personas");
    }

    @Override
    protected String getTipo() {
        return "Ruta gastronómica";
    }

    @Override
    protected String detalleEspecifico() {
        return "Cocina      : %s | Almuerzo incluido: %s"
                .formatted(cocinaDestacada, incluyeAlmuerzo ? "Sí" : "No");
    }
}
