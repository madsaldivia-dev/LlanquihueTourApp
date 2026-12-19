package model;

/**
 * Contrato común para todas las entidades que el sistema puede registrar
 * y mostrar (personas, vehículos, paquetes y reservas).
 * Permite guardarlas en una misma colección {@code List<Registrable>}
 * y tratarlas de forma polimórfica.
 */
public interface Registrable {

    /**
     * Registra la entidad en el sistema.
     *
     * @return mensaje de confirmación del registro.
     */
    String registrar();

    /**
     * Devuelve los datos de la entidad listos para mostrar.
     *
     * @return texto con los datos de la entidad.
     */
    String mostrarDatos();
}
