package ui;

import data.Agencia;
import model.Cliente;
import model.PaqueteTuristico;
import model.Reserva;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.function.Consumer;

/**
 * Formulario para crear una reserva: se elige el cliente y el paquete en listas,
 * y se escriben la fecha y la cantidad de personas.
 */
public class PanelReserva extends PanelFormulario<Reserva> {

    private final Agencia agencia;
    private final JComboBox<Cliente> clientes = agregarComponente("Cliente", new JComboBox<>());
    private final JComboBox<PaqueteTuristico> paquetes = agregarComponente("Paquete", new JComboBox<>());
    private final JTextField fecha = agregarCampo("Fecha (yyyy-MM-dd)");
    private final JTextField personas = agregarCampo("Cantidad de personas");

    /**
     * @param agencia   sistema del que se obtienen clientes y paquetes.
     * @param alGuardar acción que se ejecuta tras guardar (por ejemplo, refrescar listados).
     */
    public PanelReserva(Agencia agencia, Consumer<Reserva> alGuardar) {
        super(alGuardar);
        this.agencia = agencia;
        actualizarOpciones();
    }

    /** Vuelve a cargar los combos; se llama cuando cambian los clientes o los cupos. */
    public void actualizarOpciones() {
        UtilidadesUI.llenarCombo(clientes, agencia.getPersonas().listarPorTipo(Cliente.class),
                c -> c.getNombreCompleto() + " (" + c.getRut() + ")");
        UtilidadesUI.llenarCombo(paquetes, agencia.getPaquetes().listarTodos(),
                p -> "%s - %s (cupos: %d)".formatted(p.getCodigo(), p.getNombre(), p.getCupos()));
    }

    /**
     * Crea la reserva; si el paquete no tiene cupos suficientes,
     * {@code CupoInsuficienteException} llega hasta el cuadro de error.
     */
    @Override
    protected Reserva crearEntidad() throws Exception {
        Cliente cliente = (Cliente) clientes.getSelectedItem();
        PaqueteTuristico paquete = (PaqueteTuristico) paquetes.getSelectedItem();
        if (cliente == null || paquete == null) {
            throw new IllegalArgumentException("Debe elegir un cliente y un paquete.");
        }
        return agencia.getReservas().crearReserva(cliente, paquete, leerFecha(), leerEntero(personas, "personas"));
    }

    private LocalDate leerFecha() {
        try {
            LocalDate valor = LocalDate.parse(fecha.getText().trim());
            if (valor.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("La fecha no puede ser anterior a hoy.");
            }
            return valor;
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("'" + fecha.getText() + "' no es una fecha válida (use yyyy-MM-dd).");
        }
    }

    /** Vacía los campos y actualiza los cupos que muestra el combo de paquetes. */
    @Override
    protected void limpiar() {
        super.limpiar();
        actualizarOpciones();
    }
}

