package model;

import utils.CupoInsuficienteException;
import utils.Validador;

import java.time.LocalDate;

/**
 * Reserva de un {@link Cliente} en un {@link PaqueteTuristico}.
 * Al crearse descuenta los cupos del paquete; si no alcanzan,
 * lanza {@link CupoInsuficienteException} y no se crea la reserva.
 */
public class Reserva implements Registrable {

    private final String codigo;
    private final Cliente cliente;
    private final PaqueteTuristico paquete;
    private final LocalDate fecha;
    private final int personas;
    private final double total;
    private EstadoReserva estado;

    /**
     * @param codigo   código único de la reserva (por ejemplo "RES001").
     * @param cliente  cliente que reserva.
     * @param paquete  paquete reservado.
     * @param fecha    fecha del tour.
     * @param personas cantidad de personas (mayor que cero).
     * @throws CupoInsuficienteException si el paquete no tiene cupos suficientes.
     * @throws IllegalArgumentException  si algún dato es inválido.
     */
    public Reserva(String codigo, Cliente cliente, PaqueteTuristico paquete,
                   LocalDate fecha, int personas) throws CupoInsuficienteException {
        if (cliente == null || paquete == null || fecha == null) {
            throw new IllegalArgumentException("Cliente, paquete y fecha son obligatorios.");
        }
        this.codigo = Validador.textoNoVacio(codigo, "código de reserva");
        this.cliente = cliente;
        this.paquete = paquete;
        this.fecha = fecha;
        this.personas = Validador.enteroPositivo(personas, "personas");
        paquete.reservarCupos(personas);
        this.total = paquete.calcularPrecio(personas);
        this.estado = EstadoReserva.PENDIENTE;
    }

    public String getCodigo() {
        return codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public PaqueteTuristico getPaquete() {
        return paquete;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public int getPersonas() {
        return personas;
    }

    public double getTotal() {
        return total;
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    /**
     * Confirma una reserva pendiente.
     *
     * @throws IllegalStateException si la reserva no está pendiente.
     */
    public void confirmar() {
        if (estado != EstadoReserva.PENDIENTE) {
            throw new IllegalStateException("Solo se puede confirmar una reserva pendiente (estado: " + estado + ").");
        }
        estado = EstadoReserva.CONFIRMADA;
    }

    /**
     * Cancela la reserva y devuelve los cupos al paquete.
     *
     * @throws IllegalStateException si la reserva ya estaba cancelada.
     */
    public void cancelar() {
        if (estado == EstadoReserva.CANCELADA) {
            throw new IllegalStateException("La reserva " + codigo + " ya está cancelada.");
        }
        paquete.liberarCupos(personas);
        estado = EstadoReserva.CANCELADA;
    }

    /**
     * Deshace una cancelación: vuelve a descontar los cupos y deja la reserva pendiente.
     *
     * @throws CupoInsuficienteException si el paquete ya no tiene cupos suficientes.
     * @throws IllegalStateException     si la reserva no estaba cancelada.
     */
    public void reactivar() throws CupoInsuficienteException {
        if (estado != EstadoReserva.CANCELADA) {
            throw new IllegalStateException("Solo se puede reactivar una reserva cancelada (estado: " + estado + ").");
        }
        paquete.reservarCupos(personas);
        estado = EstadoReserva.PENDIENTE;
    }

    @Override
    public String registrar() {
        return "Reserva registrada: " + codigo + " (" + cliente.getNombreCompleto() + ")";
    }

    @Override
    public String mostrarDatos() {
        return "[RESERVA] %s | %s | %s | %s | %d persona(s) | $%,.0f | %s"
                .formatted(codigo, cliente.getNombreCompleto(), paquete.getNombre(),
                        fecha, personas, total, estado);
    }

    @Override
    public String toString() {
        return mostrarDatos();
    }
}
