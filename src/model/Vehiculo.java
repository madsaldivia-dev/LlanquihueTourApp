package model;

import utils.Validador;

/**
 * Vehículo de transporte de un operador. Implementa {@link Registrable}
 * sin heredar de {@link Persona}: la interfaz permite tratarlo junto a otras
 * entidades sin relación de herencia.
 */
public class Vehiculo implements Registrable {

    /** Capacidad desde la cual un vehículo se considera bus. */
    public static final int CAPACIDAD_BUS = 15;

    private String patente;
    private String marca;
    private int capacidad;

    /**
     * @param patente   patente (se guarda en mayúsculas).
     * @param marca     marca del vehículo.
     * @param capacidad cantidad de pasajeros (mayor que cero).
     * @throws IllegalArgumentException si algún dato es inválido.
     */
    public Vehiculo(String patente, String marca, int capacidad) {
        setPatente(patente);
        setMarca(marca);
        setCapacidad(capacidad);
    }

    public String getPatente() {
        return patente;
    }

    public void setPatente(String patente) {
        this.patente = Validador.textoNoVacio(patente, "patente").toUpperCase();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = Validador.textoNoVacio(marca, "marca");
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        this.capacidad = Validador.enteroPositivo(capacidad, "capacidad");
    }

    /** @return {@code true} si la capacidad llega al mínimo de un bus. */
    public boolean esBus() {
        return capacidad >= CAPACIDAD_BUS;
    }

    @Override
    public String registrar() {
        return "Vehículo registrado: " + patente;
    }

    @Override
    public String mostrarDatos() {
        return "Vehículo %s | %s | %d pasajeros (%s)"
                .formatted(patente, marca, capacidad, esBus() ? "bus" : "vehículo pequeño");
    }

    @Override
    public String toString() {
        return mostrarDatos();
    }
}
