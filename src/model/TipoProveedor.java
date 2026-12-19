package model;

/**
 * Categorías de servicio que puede ofrecer un proveedor de la agencia.
 */
public enum TipoProveedor {
    TRANSPORTE("Transporte"),
    ALOJAMIENTO("Alojamiento"),
    ALIMENTACION("Alimentación"),
    OTRO("Otro");

    private final String descripcion;

    TipoProveedor(String descripcion) {
        this.descripcion = descripcion;
    }

    /** @return nombre legible del tipo de proveedor. */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Convierte un texto (por ejemplo, leído de un archivo) en un tipo de proveedor,
     * sin distinguir mayúsculas ni tildes de "Alimentación".
     *
     * @param texto nombre del tipo.
     * @return el tipo correspondiente.
     * @throws IllegalArgumentException si el texto no corresponde a ningún tipo.
     */
    public static TipoProveedor desdeTexto(String texto) {
        String limpio = (texto == null) ? "" : texto.trim().toUpperCase()
                .replace("Ó", "O");
        for (TipoProveedor tipo : values()) {
            if (tipo.name().equals(limpio)) {
                return tipo;
            }
        }
        throw new IllegalArgumentException("Tipo de proveedor desconocido: '" + texto + "'.");
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
