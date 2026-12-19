package model;

import utils.Validador;

/**
 * Representa la dirección de una persona. Se usa por composición
 * dentro de {@link Persona}.
 */
public class Direccion {
    private String calle;
    private int numero;
    private String comuna;
    private String region;

    /**
     * Crea una dirección validando cada dato.
     *
     * @param calle  nombre de la calle.
     * @param numero número de la calle (mayor que cero).
     * @param comuna comuna.
     * @param region región.
     * @throws IllegalArgumentException si algún texto está vacío o el número no es positivo.
     */
    public Direccion(String calle, int numero, String comuna, String region) {
        setCalle(calle);
        setNumero(numero);
        setComuna(comuna);
        setRegion(region);
    }

    public String getCalle() {
        return calle;
    }

    public void setCalle(String calle) {
        this.calle = Validador.textoNoVacio(calle, "calle");
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = Validador.enteroPositivo(numero, "número");
    }

    public String getComuna() {
        return comuna;
    }

    public void setComuna(String comuna) {
        this.comuna = Validador.textoNoVacio(comuna, "comuna");
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = Validador.textoNoVacio(region, "región");
    }

    /**
     * @return dirección en una línea, por ejemplo "Los Carrera 123, Puerto Varas, Los Lagos".
     */
    @Override
    public String toString() {
        return "%s %d, %s, %s".formatted(calle, numero, comuna, region);
    }
}


