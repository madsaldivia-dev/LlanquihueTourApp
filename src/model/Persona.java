package model;

import utils.Validador;

/**
 * Clase base abstracta de todas las personas del sistema
 * (clientes, guías y proveedores). Agrupa los datos comunes y
 * usa composición con {@link Rut} y {@link Direccion}.
 * Implementa {@link Registrable}; cada subclase agrega sus propios datos.
 */
public abstract class Persona implements Registrable {

    private String nombre;
    private String apellido;
    private Rut rut;
    private Direccion direccion;
    private String email;
    private String telefono;

    /**
     * Crea una persona validando todos sus datos.
     *
     * @param nombre    nombre (no vacío).
     * @param apellido  apellido (no vacío).
     * @param rut       RUT ya validado.
     * @param direccion dirección de la persona.
     * @param email     correo con formato válido.
     * @param telefono  teléfono de 8 a 12 dígitos.
     * @throws IllegalArgumentException si algún dato es inválido.
     */
    protected Persona(String nombre, String apellido, Rut rut,
                      Direccion direccion, String email, String telefono) {
        setNombre(nombre);
        setApellido(apellido);
        setRut(rut);
        setDireccion(direccion);
        setEmail(email);
        setTelefono(telefono);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validador.textoNoVacio(nombre, "nombre");
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = Validador.textoNoVacio(apellido, "apellido");
    }

    public Rut getRut() {
        return rut;
    }

    public void setRut(Rut rut) {
        if (rut == null) {
            throw new IllegalArgumentException("El RUT no puede ser nulo.");
        }
        this.rut = rut;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public void setDireccion(Direccion direccion) {
        if (direccion == null) {
            throw new IllegalArgumentException("La dirección no puede ser nula.");
        }
        this.direccion = direccion;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = Validador.email(email);
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = Validador.telefono(telefono);
    }

    /**
     * @return nombre y apellido separados por un espacio.
     */
    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    /**
     * Confirma el registro de la persona. Las subclases pueden sobrescribirlo
     * para indicar su rol.
     *
     * @return mensaje de confirmación.
     */
    @Override
    public String registrar() {
        return "Persona registrada: " + getNombreCompleto() + " (" + rut + ")";
    }

    /**
     * Datos comunes de una persona. Las subclases lo sobrescriben
     * y agregan los datos propios de su rol.
     *
     * @return datos de la persona en varias líneas.
     */
    @Override
    public String mostrarDatos() {
        return """
                Nombre    : %s
                RUT       : %s
                Email     : %s
                Teléfono  : %s
                Dirección : %s""".formatted(getNombreCompleto(), rut, email, telefono, direccion);
    }

    /**
     * @return los mismos datos que {@link #mostrarDatos()}.
     */
    @Override
    public String toString() {
        return mostrarDatos();
    }
}
