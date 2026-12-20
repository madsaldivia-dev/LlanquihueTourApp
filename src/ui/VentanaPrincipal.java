package ui;

import data.Agencia;
import model.Persona;
import model.PaqueteTuristico;
import model.Registrable;
import model.Reserva;
import utils.DatoInvalidoException;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Ventana principal con una pestaña por función: listados de personas, paquetes
 * y reservas, formularios para registrar clientes y reservas, y el informe de carga.
 * Todos los componentes comparten la misma {@link Agencia}.
 */
public class VentanaPrincipal extends JFrame {

    /** Acción de un botón; puede lanzar cualquier excepción, que se muestra en un cuadro de error. */
    @FunctionalInterface
    private interface Accion {
        void ejecutar() throws Exception;
    }

    private final Agencia agencia;
    private final List<Runnable> actualizadores = new ArrayList<>();
    private final PanelListado<Reserva> listadoReservas;

    /**
     * @param agencia      sistema ya cargado con los datos.
     * @param informeCarga líneas del informe de carga de los archivos .txt.
     */
    public VentanaPrincipal(Agencia agencia, List<String> informeCarga) {
        super("Llanquihue Tour");
        this.agencia = agencia;
        this.listadoReservas = crearListado(agencia.getReservas()::listarTodas);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Personas", crearListado(() -> agencia.getPersonas().listarPorTipo(Persona.class)));
        pestanas.addTab("Paquetes", crearListado(agencia.getPaquetes()::listarTodos));
        pestanas.addTab("Reservas", crearPanelReservas());
        pestanas.addTab("Nuevo cliente", new PanelCliente(agencia.getPersonas(), c -> refrescarTodo()));

        PanelReserva nuevaReserva = new PanelReserva(agencia, r -> refrescarTodo());
        actualizadores.add(nuevaReserva::actualizarOpciones);
        pestanas.addTab("Nueva reserva", nuevaReserva);
        pestanas.addTab("Carga de datos", crearPanelInforme(informeCarga));

        add(pestanas);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
    }

    /**
     * Crea un listado genérico y lo registra para que se actualice con {@link #refrescarTodo()}.
     *
     * @param origen proveedor de los datos que se listan.
     * @param <T>    tipo de entidad del listado.
     * @return el panel creado.
     */
    private <T extends Registrable> PanelListado<T> crearListado(Supplier<List<? extends T>> origen) {
        PanelListado<T> panel = new PanelListado<>(origen);
        actualizadores.add(panel::refrescar);
        return panel;
    }

    /** Vuelve a leer los datos en todos los listados y combos de la ventana. */
    private void refrescarTodo() {
        actualizadores.forEach(Runnable::run);
    }

    private JPanel crearPanelReservas() {
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(crearBoton("Confirmar", () -> {
            agencia.getReservas().confirmar(reservaSeleccionada().getCodigo());
        }, "Reserva confirmada."));
        botones.add(crearBoton("Cancelar", () -> {
            agencia.getReservas().cancelar(reservaSeleccionada().getCodigo());
        }, "Reserva cancelada. Los cupos fueron devueltos."));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(listadoReservas, BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    private Reserva reservaSeleccionada() throws DatoInvalidoException {
        return listadoReservas.getSeleccionado()
                .orElseThrow(() -> new DatoInvalidoException("Seleccione una reserva de la lista."));
    }

    /**
     * Crea un botón que ejecuta una acción, refresca la ventana y avisa el resultado;
     * si la acción falla, muestra el motivo en un cuadro de error.
     */
    private JButton crearBoton(String texto, Accion accion, String mensajeExito) {
        JButton boton = new JButton(texto);
        boton.addActionListener(e -> {
            try {
                accion.ejecutar();
                refrescarTodo();
                UtilidadesUI.mostrarInfo(this, mensajeExito);
            } catch (Exception ex) {
                UtilidadesUI.mostrarError(this, UtilidadesUI.mensaje(ex));
            }
        });
        return boton;
    }

    private JScrollPane crearPanelInforme(List<String> informe) {
        JTextArea texto = new JTextArea(String.join("\n", informe));
        texto.setEditable(false);
        texto.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        texto.setLineWrap(true);
        texto.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(texto);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    /** Inicia solo la interfaz gráfica, cargando los datos de la carpeta "resources". */
    public static void main(String[] args) {
        Agencia agencia = new Agencia();
        List<String> informe = agencia.cargarDatos(java.nio.file.Path.of(args.length > 0 ? args[0] : "resources"));
        javax.swing.SwingUtilities.invokeLater(() -> new VentanaPrincipal(agencia, informe).setVisible(true));
    }
}
