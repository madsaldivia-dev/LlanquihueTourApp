package model;

import utils.CupoInsuficienteException;
import utils.Validador;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase base abstracta de los paquetes turísticos de la agencia.
 * Relaciona un {@link Guia}, una lista de {@link Proveedor} y un itinerario
 * de {@link Parada}, y controla los cupos para evitar la sobreventa.
 * Cada subclase define cómo calcula su precio.
 */
public abstract class PaqueteTuristico implements Registrable {

    private String codigo;
    private String nombre;
    private String descripcion;
    private double precioBase;
    private int cupos;
    private Guia guia;
    private final List<Proveedor> proveedores = new ArrayList<>();
    private final List<Parada> itinerario = new ArrayList<>();

    /**
     * @param codigo      código único del paquete (por ejemplo "TOUR001").
     * @param nombre      nombre comercial.
     * @param descripcion descripción breve.
     * @param precioBase  precio por persona (mayor que cero).
     * @param cupos       cupos disponibles (mayor que cero).
     * @param guia        guía asignado.
     * @throws IllegalArgumentException si algún dato es inválido.
     */
    protected PaqueteTuristico(String codigo, String nombre, String descripcion,
                               double precioBase, int cupos, Guia guia) {
        setCodigo(codigo);
        setNombre(nombre);
        setDescripcion(descripcion);
        setPrecioBase(precioBase);
        setCupos(cupos);
        setGuia(guia);
    }

    /**
     * Calcula el total a pagar por un grupo según las reglas de cada tipo de paquete.
     *
     * @param personas cantidad de personas (mayor que cero).
     * @return precio total.
     */
    public abstract double calcularPrecio(int personas);

    /**
     * Sobrecarga: calcula el total aplicando un descuento porcentual.
     *
     * @param personas  cantidad de personas.
     * @param descuento porcentaje de descuento, entre 0 y 100.
     * @return precio total con descuento.
     * @throws IllegalArgumentException si el descuento está fuera de rango.
     */
    public double calcularPrecio(int personas, double descuento) {
        if (descuento < 0 || descuento > 100) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100.");
        }
        return calcularPrecio(personas) * (1 - descuento / 100);
    }

    /** @return nombre del tipo de paquete, usado al mostrar los datos. */
    protected abstract String getTipo();

    /** @return texto con los atributos propios de la subclase. */
    protected abstract String detalleEspecifico();

    /**
     * @param personas cupos que se necesitan.
     * @return {@code true} si quedan al menos esos cupos.
     */
    public boolean hayCupo(int personas) {
        return personas > 0 && personas <= cupos;
    }

    /**
     * Descuenta cupos del paquete.
     *
     * @param personas cupos a reservar.
     * @throws CupoInsuficienteException si no quedan suficientes cupos.
     */
    public void reservarCupos(int personas) throws CupoInsuficienteException {
        Validador.enteroPositivo(personas, "personas");
        if (!hayCupo(personas)) {
            throw new CupoInsuficienteException(personas, cupos);
        }
        cupos -= personas;
    }

    /**
     * Devuelve cupos al paquete (por ejemplo, al cancelar una reserva).
     *
     * @param personas cupos a liberar.
     */
    public void liberarCupos(int personas) {
        cupos += Validador.enteroPositivo(personas, "personas");
    }

    /**
     * Agrega un proveedor al paquete si todavía no estaba asignado.
     *
     * @param proveedor proveedor a agregar (por ejemplo transporte o alojamiento).
     * @throws IllegalArgumentException si el proveedor es nulo.
     */
    public void agregarProveedor(Proveedor proveedor) {
        if (proveedor == null) {
            throw new IllegalArgumentException("El proveedor no puede ser nulo.");
        }
        if (!proveedores.contains(proveedor)) {
            proveedores.add(proveedor);
        }
    }

    /**
     * Agrega una parada al final del itinerario.
     *
     * @param parada parada a agregar.
     * @throws IllegalArgumentException si la parada es nula.
     */
    public void agregarParada(Parada parada) {
        if (parada == null) {
            throw new IllegalArgumentException("La parada no puede ser nula.");
        }
        itinerario.add(parada);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = Validador.textoNoVacio(codigo, "código");
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validador.textoNoVacio(nombre, "nombre");
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = Validador.textoNoVacio(descripcion, "descripción");
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if (precioBase <= 0) {
            throw new IllegalArgumentException("El precio base debe ser mayor que cero.");
        }
        this.precioBase = precioBase;
    }

    public int getCupos() {
        return cupos;
    }

    public void setCupos(int cupos) {
        if (cupos < 0) {
            throw new IllegalArgumentException("Los cupos no pueden ser negativos.");
        }
        this.cupos = cupos;
    }

    public Guia getGuia() {
        return guia;
    }

    public void setGuia(Guia guia) {
        if (guia == null) {
            throw new IllegalArgumentException("El paquete debe tener un guía asignado.");
        }
        this.guia = guia;
    }

    /** @return copia de la lista de proveedores. */
    public List<Proveedor> getProveedores() {
        return new ArrayList<>(proveedores);
    }

    /** @return copia del itinerario. */
    public List<Parada> getItinerario() {
        return new ArrayList<>(itinerario);
    }

    @Override
    public String registrar() {
        return "Paquete registrado: " + nombre + " [" + codigo + "]";
    }

    @Override
    public String mostrarDatos() {
        StringBuilder sb = new StringBuilder("[%s] %s - %s%n".formatted(getTipo().toUpperCase(), codigo, nombre));
        sb.append("Descripción : ").append(descripcion).append('\n');
        sb.append("Precio base : $%,.0f por persona | Cupos: %d%n".formatted(precioBase, cupos));
        sb.append(detalleEspecifico()).append('\n');
        sb.append("Guía        : ").append(guia.getNombreCompleto()).append('\n');
        sb.append("Proveedores : ");
        proveedores.forEach(p -> sb.append(p.getEmpresa()).append(" (").append(p.getTipo()).append(") "));
        sb.append("\nItinerario  :");
        itinerario.forEach(p -> sb.append("\n  ").append(p));
        return sb.toString();
    }

    @Override
    public String toString() {
        return mostrarDatos();
    }
}

