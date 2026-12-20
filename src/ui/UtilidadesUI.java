package ui;

import model.Persona;
import model.Registrable;
import model.Reserva;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JOptionPane;
import java.awt.Component;
import java.util.List;
import java.util.function.Function;

/**
 * Métodos genéricos compartidos por los componentes de la interfaz gráfica.
 */
public final class UtilidadesUI {

    private UtilidadesUI() {
        // Clase utilitaria: no se instancia.
    }

    /**
     * Describe cualquier {@link Registrable} en una línea: las personas con su
     * tipo y nombre, el resto con la primera línea de {@code mostrarDatos()}.
     *
     * @param registrable entidad a describir.
     * @return texto de una línea.
     */
    public static String describir(Registrable registrable) {
        if (registrable instanceof Persona p) {
            return p.getClass().getSimpleName() + " - " + p.getNombreCompleto();
        }
        if (registrable instanceof Reserva r) {
            return "%s - %s - %s".formatted(r.getCodigo(), r.getCliente().getNombreCompleto(), r.getEstado());
        }
        return registrable.mostrarDatos().lines().findFirst().orElse("");
    }

    /**
     * Rellena un combo con los elementos indicados y define cómo se muestra cada uno.
     *
     * @param combo     combo a rellenar.
     * @param elementos elementos que ofrecerá el combo.
     * @param etiqueta  convierte cada elemento en el texto que se ve.
     * @param <T>       tipo de los elementos.
     */
    @SuppressWarnings("unchecked")
    public static <T> void llenarCombo(JComboBox<T> combo, List<? extends T> elementos,
                                       Function<T, String> etiqueta) {
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                          boolean seleccionado, boolean foco) {
                super.getListCellRendererComponent(lista, valor, indice, seleccionado, foco);
                if (valor != null) {
                    setText(etiqueta.apply((T) valor));
                }
                return this;
            }
        });
        combo.removeAllItems();
        elementos.forEach(combo::addItem);
    }

    /**
     * Obtiene un mensaje legible de una excepción (nunca nulo).
     *
     * @param error excepción ocurrida.
     * @return su mensaje, o el nombre de la clase si no tiene mensaje.
     */
    public static String mensaje(Exception error) {
        return error.getMessage() != null ? error.getMessage() : error.getClass().getSimpleName();
    }

    /** Muestra un cuadro de error. */
    public static void mostrarError(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Muestra un cuadro informativo. */
    public static void mostrarInfo(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }
}
