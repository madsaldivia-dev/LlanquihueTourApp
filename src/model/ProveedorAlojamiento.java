package model;

import utils.Validador;

/**
 * Proveedor de alojamiento (hotel, cabaña, hostal) con categoría y habitaciones.
 */
public class ProveedorAlojamiento extends Proveedor {

    private int estrellas;
    private int habitaciones;

    /**
     * @param estrellas    categoría del alojamiento, de 1 a 5.
     * @param habitaciones cantidad de habitaciones (mayor que cero).
     * @throws IllegalArgumentException si algún dato es inválido.
     * @see Proveedor#Proveedor(String, String, Rut, Direccion, String, String, String, String, TipoProveedor)
     */
    public ProveedorAlojamiento(String nombre, String apellido, Rut rut, Direccion direccion,
                                String email, String telefono, String codigo, String empresa,
                                int estrellas, int habitaciones) {
        super(nombre, apellido, rut, direccion, email, telefono,
                codigo, empresa, TipoProveedor.ALOJAMIENTO);
        setEstrellas(estrellas);
        setHabitaciones(habitaciones);
    }

    public int getEstrellas() {
        return estrellas;
    }

    public void setEstrellas(int estrellas) {
        if (estrellas < 1 || estrellas > 5) {
            throw new IllegalArgumentException("Las estrellas deben estar entre 1 y 5.");
        }
        this.estrellas = estrellas;
    }

    public int getHabitaciones() {
        return habitaciones;
    }

    public void setHabitaciones(int habitaciones) {
        this.habitaciones = Validador.enteroPositivo(habitaciones, "habitaciones");
    }

    @Override
    public String mostrarDatos() {
        return super.mostrarDatos() + "\nCategoría    : %d estrella(s), %d habitaciones"
                .formatted(estrellas, habitaciones);
    }
}
