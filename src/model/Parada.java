package model;

import utils.Validador;

/**
 * Punto del itinerario de un paquete turístico (lugar, hora y actividad).
 * Se usa por composición dentro de {@link PaqueteTuristico}.
 */
public class Parada {

    private String codigo;
    private String lugar;
    private String hora;
    private String descripcion;

    /**
     * @param codigo      código único de la parada (por ejemplo "PAR001").
     * @param lugar       nombre del lugar.
     * @param hora        hora estimada en formato HH:mm.
     * @param descripcion actividad que se realiza.
     * @throws IllegalArgumentException si algún dato es inválido.
     */
    public Parada(String codigo, String lugar, String hora, String descripcion) {
        setCodigo(codigo);
        setLugar(lugar);
        setHora(hora);
        setDescripcion(descripcion);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = Validador.textoNoVacio(codigo, "código de parada");
    }

    public String getLugar() {
        return lugar;
    }

    public void setLugar(String lugar) {
        this.lugar = Validador.textoNoVacio(lugar, "lugar");
    }

    public String getHora() {
        return hora;
    }

    /**
     * @param hora hora en formato HH:mm (00:00 a 23:59).
     * @throws IllegalArgumentException si el formato no es válido.
     */
    public void setHora(String hora) {
        String limpia = Validador.textoNoVacio(hora, "hora");
        if (!limpia.matches("([01][0-9]|2[0-3]):[0-5][0-9]")) {
            throw new IllegalArgumentException("La hora '" + hora + "' debe tener formato HH:mm.");
        }
        this.hora = limpia;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = Validador.textoNoVacio(descripcion, "descripción");
    }

    @Override
    public String toString() {
        return "%s - %s (%s)".formatted(hora, lugar, descripcion);
    }
}
