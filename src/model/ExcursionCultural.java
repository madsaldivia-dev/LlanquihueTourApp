package model;


import utils.Validador;

/**
 * Paquete de contenido patrimonial o histórico. Si incluye museo,
 * la entrada se suma por persona.
 */
public class ExcursionCultural extends PaqueteTuristico {

    /** Costo por persona de la entrada al museo, en pesos chilenos. */
    public static final double COSTO_MUSEO = 3000;

    private String tematica;
    private boolean incluyeMuseo;

    /**
     * @param tematica     temática cultural de la excursión.
     * @param incluyeMuseo si el paquete incluye entrada a museo.
     * @see PaqueteTuristico#PaqueteTuristico(String, String, String, double, int, Guia)
     */
    public ExcursionCultural(String codigo, String nombre, String descripcion, double precioBase,
                             int cupos, Guia guia, String tematica, boolean incluyeMuseo) {
        super(codigo, nombre, descripcion, precioBase, cupos, guia);
        setTematica(tematica);
        this.incluyeMuseo = incluyeMuseo;
    }

    public String getTematica() {
        return tematica;
    }

    public void setTematica(String tematica) {
        this.tematica = Validador.textoNoVacio(tematica, "temática");
    }

    public boolean isIncluyeMuseo() {
        return incluyeMuseo;
    }

    public void setIncluyeMuseo(boolean incluyeMuseo) {
        this.incluyeMuseo = incluyeMuseo;
    }

    /** Precio base por persona, más la entrada al museo cuando está incluida. */
    @Override
    public double calcularPrecio(int personas) {
        double porPersona = getPrecioBase() + (incluyeMuseo ? COSTO_MUSEO : 0);
        return porPersona * Validador.enteroPositivo(personas, "personas");
    }

    @Override
    protected String getTipo() {
        return "Excursión cultural";
    }

    @Override
    protected String detalleEspecifico() {
        return "Temática    : %s | Museo incluido: %s"
                .formatted(tematica, incluyeMuseo ? "Sí" : "No");
    }
}
