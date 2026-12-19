package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Proveedor de transporte que administra una flota de {@link Vehiculo}
 * (composición: la flota pertenece al operador).
 */
public class OperadorTransporte extends Proveedor {

    private final List<Vehiculo> flota = new ArrayList<>();

    /**
     * Crea un operador de transporte sin vehículos; se agregan después.
     *
     * @see Proveedor#Proveedor(String, String, Rut, Direccion, String, String, String, String, TipoProveedor)
     */
    public OperadorTransporte(String nombre, String apellido, Rut rut, Direccion direccion,
                              String email, String telefono, String codigo, String empresa) {
        super(nombre, apellido, rut, direccion, email, telefono,
                codigo, empresa, TipoProveedor.TRANSPORTE);
    }

    /** @return copia de la flota del operador. */
    public List<Vehiculo> getFlota() {
        return new ArrayList<>(flota);
    }

    /**
     * Agrega un vehículo ya creado a la flota.
     *
     * @param vehiculo vehículo a agregar.
     * @throws IllegalArgumentException si el vehículo es nulo o la patente ya existe.
     */
    public void agregarVehiculo(Vehiculo vehiculo) {
        if (vehiculo == null) {
            throw new IllegalArgumentException("El vehículo no puede ser nulo.");
        }
        boolean repetido = flota.stream()
                .anyMatch(v -> v.getPatente().equals(vehiculo.getPatente()));
        if (repetido) {
            throw new IllegalArgumentException("Ya existe un vehículo con patente " + vehiculo.getPatente() + ".");
        }
        flota.add(vehiculo);
    }

    /**
     * Sobrecarga: crea el vehículo a partir de sus datos y lo agrega a la flota.
     *
     * @param patente   patente del vehículo.
     * @param marca     marca del vehículo.
     * @param capacidad cantidad de pasajeros.
     */
    public void agregarVehiculo(String patente, String marca, int capacidad) {
        agregarVehiculo(new Vehiculo(patente, marca, capacidad));
    }

    /** @return suma de la capacidad de todos los vehículos de la flota. */
    public int capacidadTotal() {
        return flota.stream().mapToInt(Vehiculo::getCapacidad).sum();
    }

    @Override
    public String mostrarDatos() {
        return super.mostrarDatos() + "\nFlota        : %d vehículo(s), %d pasajeros en total"
                .formatted(flota.size(), capacidadTotal());
    }
}

