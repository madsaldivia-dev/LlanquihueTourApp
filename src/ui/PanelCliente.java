package ui;

import data.GestorPersonas;
import model.Cliente;
import model.Direccion;
import model.Rut;

import javax.swing.JTextField;
import java.util.function.Consumer;

/**
 * Formulario para registrar un cliente nuevo. Reutiliza toda la lógica de
 * {@link PanelFormulario}; solo define sus campos y cómo se arma el {@link Cliente}.
 */
public class PanelCliente extends PanelFormulario<Cliente> {

    private final GestorPersonas personas;
    private final JTextField rut = agregarCampo("RUT (ej. 12345678-5)");
    private final JTextField nombre = agregarCampo("Nombre");
    private final JTextField apellido = agregarCampo("Apellido");
    private final JTextField calle = agregarCampo("Calle");
    private final JTextField numero = agregarCampo("Número");
    private final JTextField comuna = agregarCampo("Comuna");
    private final JTextField region = agregarCampo("Región");
    private final JTextField email = agregarCampo("Email");
    private final JTextField telefono = agregarCampo("Teléfono");
    private final JTextField nacionalidad = agregarCampo("Nacionalidad");

    /**
     * @param personas  gestor donde se registra el cliente.
     * @param alGuardar acción que se ejecuta tras guardar (por ejemplo, refrescar listados).
     */
    public PanelCliente(GestorPersonas personas, Consumer<Cliente> alGuardar) {
        super(alGuardar);
        this.personas = personas;
    }

    /**
     * Crea el cliente (el constructor valida cada dato) y lo registra,
     * lo que además impide repetir un RUT.
     */
    @Override
    protected Cliente crearEntidad() throws Exception {
        Direccion direccion = new Direccion(calle.getText(), leerEntero(numero, "número"),
                comuna.getText(), region.getText());
        Cliente cliente = new Cliente(nombre.getText(), apellido.getText(), new Rut(rut.getText()),
                direccion, email.getText(), telefono.getText(),
                personas.siguienteIdCliente(), nacionalidad.getText());
        personas.agregar(cliente);
        return cliente;
    }
}
