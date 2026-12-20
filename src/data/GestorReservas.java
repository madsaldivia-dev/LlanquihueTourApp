package data;

import model.*;
import utils.CupoInsuficienteException;
import utils.DatoInvalidoException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Stack;

/**
 * Administra las reservas en un {@code ArrayList} y guarda en un {@code Stack}
 * las reservas canceladas, para poder deshacer la última cancelación.
 */
public class GestorReservas {

    private final List<Reserva> reservas = new ArrayList<>();
    private final Stack<Reserva> historialCancelaciones = new Stack<>();

    /**
     * Registra una reserva ya creada (por ejemplo, leída desde un archivo)
     * y la asocia a su cliente.
     *
     * @param reserva reserva a registrar.
     * @throws DatoInvalidoException si es nula o el código ya existe.
     */
    public void agregar(Reserva reserva) throws DatoInvalidoException {
        if (reserva == null) {
            throw new DatoInvalidoException("No se puede registrar una reserva nula.");
        }
        if (buscarPorCodigo(reserva.getCodigo()).isPresent()) {
            throw new DatoInvalidoException("Ya existe una reserva con código " + reserva.getCodigo() + ".");
        }
        reserva.getCliente().agregarReserva(reserva);
        reservas.add(reserva);
        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            historialCancelaciones.push(reserva);
        }
    }

    /**
     * Agrega varias reservas; las repetidas no detienen el proceso.
     *
     * @param nuevas reservas a agregar.
     * @return mensajes de las reservas que no se pudieron agregar.
     */
    public List<String> agregarTodas(List<Reserva> nuevas) {
        List<String> errores = new ArrayList<>();
        for (Reserva r : nuevas) {
            try {
                agregar(r);
            } catch (DatoInvalidoException e) {
                errores.add(e.getMessage());
            }
        }
        return errores;
    }

    /**
     * Crea una reserva nueva con código automático (RES001, RES002...),
     * descuenta los cupos y la registra.
     *
     * @param cliente  cliente que reserva.
     * @param paquete  paquete reservado.
     * @param fecha    fecha del tour.
     * @param personas cantidad de personas.
     * @return la reserva creada, en estado pendiente.
     * @throws CupoInsuficienteException si el paquete no tiene cupos suficientes.
     * @throws IllegalArgumentException  si algún dato es inválido.
     */
    public Reserva crearReserva(Cliente cliente, PaqueteTuristico paquete, LocalDate fecha, int personas)
            throws CupoInsuficienteException {
        Reserva reserva = new Reserva(generarCodigo(), cliente, paquete, fecha, personas);
        cliente.agregarReserva(reserva);
        reservas.add(reserva);
        return reserva;
    }

    /** Genera el primer código RESnnn que no esté en uso. */
    private String generarCodigo() {
        int numero = reservas.size() + 1;
        String codigo = "RES%03d".formatted(numero);
        while (buscarPorCodigo(codigo).isPresent()) {
            codigo = "RES%03d".formatted(++numero);
        }
        return codigo;
    }

    /**
     * @param codigo código de la reserva.
     * @return la reserva, o vacío si no existe.
     */
    public Optional<Reserva> buscarPorCodigo(String codigo) {
        return reservas.stream().filter(r -> r.getCodigo().equals(codigo)).findFirst();
    }

    /**
     * Confirma una reserva pendiente.
     *
     * @param codigo código de la reserva.
     * @throws DatoInvalidoException  si la reserva no existe.
     * @throws IllegalStateException  si la reserva no está pendiente.
     */
    public void confirmar(String codigo) throws DatoInvalidoException {
        obtener(codigo).confirmar();
    }

    /**
     * Cancela una reserva, devuelve los cupos y la guarda en el historial.
     *
     * @param codigo código de la reserva.
     * @throws DatoInvalidoException si la reserva no existe.
     * @throws IllegalStateException si ya estaba cancelada.
     */
    public void cancelar(String codigo) throws DatoInvalidoException {
        Reserva reserva = obtener(codigo);
        reserva.cancelar();
        historialCancelaciones.push(reserva);
    }

    private Reserva obtener(String codigo) throws DatoInvalidoException {
        return buscarPorCodigo(codigo)
                .orElseThrow(() -> new DatoInvalidoException("No existe la reserva '" + codigo + "'."));
    }

    /**
     * @param cliente cliente buscado.
     * @return reservas de ese cliente.
     */
    public List<Reserva> listarPorCliente(Cliente cliente) {
        return reservas.stream().filter(r -> r.getCliente() == cliente).toList();
    }

    /**
     * @param estado estado buscado.
     * @return reservas en ese estado.
     */
    public List<Reserva> filtrarPorEstado(EstadoReserva estado) {
        return reservas.stream().filter(r -> r.getEstado() == estado).toList();
    }

    /** @return suma de los totales de las reservas confirmadas. */
    public double totalConfirmado() {
        return reservas.stream()
                .filter(r -> r.getEstado() == EstadoReserva.CONFIRMADA)
                .mapToDouble(Reserva::getTotal).sum();
    }

    /** @return cantidad de cancelaciones que se pueden deshacer. */
    public int cancelacionesPendientesDeDeshacer() {
        return historialCancelaciones.size();
    }

    /** @return todas las reservas en orden de creación. */
    public List<Reserva> listarTodas() {
        return new ArrayList<>(reservas);
    }

    /** @return todas las reservas como lista polimórfica de {@link Registrable}. */
    public List<Registrable> listarRegistrables() {
        return new ArrayList<>(reservas);
    }
}
