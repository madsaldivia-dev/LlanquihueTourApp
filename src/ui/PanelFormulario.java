package ui;

import model.Registrable;
import utils.Validador;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Base abstracta de los formularios. Se encarga del diseño, de los botones
 * Guardar y Limpiar y de mostrar los errores; cada subclase solo declara sus
 * campos e implementa {@link #crearEntidad()}.
 *
 * @param <T> tipo de entidad que crea el formulario.
 */
public abstract class PanelFormulario<T extends Registrable> extends JPanel {

    private final JPanel campos = new JPanel(new GridBagLayout());
    private final List<JTextField> camposTexto = new ArrayList<>();
    private final Consumer<T> alGuardar;
    private int fila = 0;

    /**
     * @param alGuardar acción que se ejecuta cuando la entidad se creó correctamente
     *                  (normalmente, refrescar los listados).
     */
    protected PanelFormulario(Consumer<T> alGuardar) {
        this.alGuardar = alGuardar;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JButton guardar = new JButton("Guardar");
        guardar.addActionListener(e -> guardar());
        JButton limpiar = new JButton("Limpiar");
        limpiar.addActionListener(e -> limpiar());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(limpiar);
        botones.add(guardar);

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.add(campos, BorderLayout.NORTH);
        add(contenedor, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
    }

    /**
     * Crea la entidad con los datos del formulario y la registra en el sistema.
     * Debe lanzar una excepción con un mensaje claro si algún dato es inválido.
     *
     * @return la entidad creada.
     * @throws Exception si los datos no son válidos o la entidad no se pudo registrar.
     */
    protected abstract T crearEntidad() throws Exception;

    /**
     * Agrega una fila con una etiqueta y un componente cualquiera.
     *
     * @param etiqueta   texto de la etiqueta.
     * @param componente componente que se agrega (combo, campo de texto...).
     * @param <C>        tipo del componente.
     * @return el mismo componente, para guardarlo en un atributo.
     */
    protected <C extends JComponent> C agregarComponente(String etiqueta, C componente) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = fila++;
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        campos.add(new JLabel(etiqueta + ":"), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        campos.add(componente, c);
        return componente;
    }

    /**
     * Agrega una fila con un campo de texto, que {@link #limpiar()} vaciará.
     *
     * @param etiqueta texto de la etiqueta.
     * @return el campo creado.
     */
    protected JTextField agregarCampo(String etiqueta) {
        JTextField campo = agregarComponente(etiqueta, new JTextField(20));
        camposTexto.add(campo);
        return campo;
    }

    /**
     * Lee un campo de texto como entero positivo.
     *
     * @param campo  campo de texto a leer.
     * @param nombre nombre del dato, usado en el mensaje de error.
     * @return el número escrito.
     * @throws IllegalArgumentException si no es un entero positivo.
     */
    protected int leerEntero(JTextField campo, String nombre) {
        try {
            return Validador.enteroPositivo(Integer.parseInt(campo.getText().trim()), nombre);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + campo.getText() + "' no es un número entero válido para " + nombre + ".");
        }
    }

    /** Vacía todos los campos de texto. Las subclases pueden ampliarlo. */
    protected void limpiar() {
        camposTexto.forEach(c -> c.setText(""));
    }

    private void guardar() {
        try {
            T entidad = crearEntidad();
            alGuardar.accept(entidad);
            UtilidadesUI.mostrarInfo(this, entidad.registrar());
            limpiar();
        } catch (Exception e) {
            UtilidadesUI.mostrarError(this, UtilidadesUI.mensaje(e));
        }
    }
}
