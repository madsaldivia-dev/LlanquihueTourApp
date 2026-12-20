package ui;

import model.Registrable;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Panel genérico que lista cualquier tipo de {@link Registrable}
 * (personas, paquetes, reservas...). Incluye un buscador que filtra por texto
 * y muestra el detalle del elemento seleccionado.
 *
 * @param <T> tipo de entidad que se lista.
 */
public class PanelListado<T extends Registrable> extends JPanel {

    private final Supplier<List<? extends T>> origen;
    private final DefaultListModel<T> modelo = new DefaultListModel<>();
    private final JList<T> lista = new JList<>(modelo);
    private final JTextField filtro = new JTextField();
    private final JTextArea detalle = new JTextArea("Seleccione un elemento para ver su detalle.");
    private final JLabel contador = new JLabel();

    /**
     * @param origen proveedor de la lista actual; se vuelve a consultar en cada
     *               {@link #refrescar()}, por lo que siempre muestra datos al día.
     */
    public PanelListado(Supplier<List<? extends T>> origen) {
        this.origen = origen;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel barra = new JPanel(new BorderLayout(6, 0));
        barra.add(new JLabel("Buscar:"), BorderLayout.WEST);
        barra.add(filtro, BorderLayout.CENTER);
        barra.add(contador, BorderLayout.EAST);
        add(barra, BorderLayout.NORTH);

        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object valor, int indice,
                                                          boolean seleccionado, boolean foco) {
                super.getListCellRendererComponent(l, valor, indice, seleccionado, foco);
                setText(UtilidadesUI.describir((Registrable) valor));
                return this;
            }
        });
        lista.addListSelectionListener(e -> mostrarDetalle());

        detalle.setEditable(false);
        detalle.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        detalle.setLineWrap(true);          // el detalle salta de línea en vez de desplazarse
        detalle.setWrapStyleWord(true);

        JScrollPane scrollLista = new JScrollPane(lista);
        scrollLista.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        JScrollPane scrollDetalle = new JScrollPane(detalle);
        scrollDetalle.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        JSplitPane divisor = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollLista, scrollDetalle);
        divisor.setResizeWeight(0.4);
        divisor.setDividerLocation(380);
        add(divisor, BorderLayout.CENTER);

        filtro.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refrescar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refrescar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refrescar();
            }
        });
        refrescar();
    }

    /**
     * Vuelve a leer los datos del origen y aplica el filtro de texto,
     * conservando la selección si el elemento sigue en la lista.
     */
    public void refrescar() {
        T seleccionado = lista.getSelectedValue();
        String texto = filtro.getText().trim().toLowerCase();
        modelo.clear();
        origen.get().stream()
                .filter(r -> r.mostrarDatos().toLowerCase().contains(texto))
                .forEach(modelo::addElement);
        contador.setText(modelo.size() + " resultado(s)");
        if (seleccionado != null && modelo.contains(seleccionado)) {
            lista.setSelectedValue(seleccionado, true);
        }
        mostrarDetalle();
    }

    /** @return el elemento seleccionado, o vacío si no hay ninguno. */
    public Optional<T> getSeleccionado() {
        return Optional.ofNullable(lista.getSelectedValue());
    }

    private void mostrarDetalle() {
        T elegido = lista.getSelectedValue();
        detalle.setText(elegido == null ? "Seleccione un elemento para ver su detalle." : elegido.mostrarDatos());
        detalle.setCaretPosition(0);
    }
}
