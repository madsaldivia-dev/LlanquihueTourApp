package model;

import utils.Validador;

import java.util.ArrayList;
import java.util.List;

/**
 * Persona que contrata los servicios de la agencia y conserva sus reservas.
 */
public class Cliente extends Persona {

    private final List<Reserva> reservas = new ArrayList<>();
    private String idCliente;
    private String nacionalidad;

    /**
     * @param idCliente    código único del cliente (por ejemplo "CLI001").
     * @param nacionalidad país de origen.
     * @throws IllegalArgumentException si algún dato es inválido.
     * @see Persona#Persona(String, String, Rut, Direccion, String, String)
     */
    public Cliente(String nombre, String apellido, Rut rut, Direccion direccion,
                   String email, String telefono, String idCliente, String nacionalidad) {
        super(nombre, apellido, rut, direccion, email, telefono);
        setIdCliente(idCliente);
        setNacionalidad(nacionalidad);
    }

    public String getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(String idCliente) {
        this.idCliente = Validador.textoNoVacio(idCliente, "idCliente");
    }

    /** @return copia de las reservas del cliente. */
    public List<Reserva> getReservas() {
        return new ArrayList<>(reservas);
    }

    /**
     * Asocia una reserva al cliente (composición).
     *
     * @param reserva reserva hecha por este mismo cliente.
     * @throws IllegalArgumentException si es nula o pertenece a otro cliente.
     */
    public void agregarReserva(Reserva reserva) {
        if (reserva == null || reserva.getCliente() != this) {
            throw new IllegalArgumentException("La reserva debe pertenecer a este cliente.");
        }
        reservas.add(reserva);
    }

    public String getNacionalidad() {
        return nacionalidad;
    }

    public void setNacionalidad(String nacionalidad) {
        this.nacionalidad = Validador.textoNoVacio(nacionalidad, "nacionalidad");
    }

    @Override
    public String registrar() {
        return "Cliente registrado: " + getNombreCompleto() + " [" + idCliente + "]";
    }

    @Override
    public String mostrarDatos() {
        return "[CLIENTE] " + idCliente + "\n" + super.mostrarDatos()
                + "\nNacionalidad : " + nacionalidad;
    }
}
