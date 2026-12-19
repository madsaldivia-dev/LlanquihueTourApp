package model;

import utils.Validador;

import java.util.ArrayList;
import java.util.List;

/**
 * Guía turístico de la agencia, con idiomas, experiencia y especialidades.
 */
public class Guia extends Persona {

    /** Años de experiencia desde los cuales un guía se considera senior. */
    public static final int ANIOS_SENIOR = 5;

    private final List<String> idiomas = new ArrayList<>();
    private final List<String> especialidades = new ArrayList<>();
    private int aniosExperiencia;

    /**
     * @param idiomas          idiomas que habla (al menos uno).
     * @param aniosExperiencia años de experiencia (no negativo).
     * @param especialidades   especialidades del guía.
     * @throws IllegalArgumentException si algún dato es inválido.
     * @see Persona#Persona(String, String, Rut, Direccion, String, String)
     */
    public Guia(String nombre, String apellido, Rut rut, Direccion direccion,
                String email, String telefono,
                List<String> idiomas, int aniosExperiencia, List<String> especialidades) {
        super(nombre, apellido, rut, direccion, email, telefono);
        if (idiomas == null || idiomas.isEmpty()) {
            throw new IllegalArgumentException("El guía debe hablar al menos un idioma.");
        }
        idiomas.forEach(this::agregarIdioma);
        if (especialidades != null) {
            especialidades.forEach(this::agregarEspecialidad);
        }
        setAniosExperiencia(aniosExperiencia);
    }

    /** @return copia de la lista de idiomas. */
    public List<String> getIdiomas() {
        return new ArrayList<>(idiomas);
    }

    /** @return copia de la lista de especialidades. */
    public List<String> getEspecialidades() {
        return new ArrayList<>(especialidades);
    }

    public int getAniosExperiencia() {
        return aniosExperiencia;
    }

    public void setAniosExperiencia(int aniosExperiencia) {
        if (aniosExperiencia < 0) {
            throw new IllegalArgumentException("Los años de experiencia no pueden ser negativos.");
        }
        this.aniosExperiencia = aniosExperiencia;
    }

    /**
     * Agrega un idioma si todavía no estaba registrado.
     *
     * @param idioma idioma a agregar.
     */
    public void agregarIdioma(String idioma) {
        String limpio = Validador.textoNoVacio(idioma, "idioma");
        if (!hablaIdioma(limpio)) {
            idiomas.add(limpio);
        }
    }

    /**
     * Agrega una especialidad si todavía no estaba registrada.
     *
     * @param especialidad especialidad a agregar.
     */
    public void agregarEspecialidad(String especialidad) {
        String limpio = Validador.textoNoVacio(especialidad, "especialidad");
        if (!especialidades.contains(limpio)) {
            especialidades.add(limpio);
        }
    }

    /**
     * @param idioma idioma buscado (sin distinguir mayúsculas).
     * @return {@code true} si el guía habla ese idioma.
     */
    public boolean hablaIdioma(String idioma) {
        return idiomas.stream().anyMatch(i -> i.equalsIgnoreCase(idioma));
    }

    /** @return {@code true} si tiene {@value #ANIOS_SENIOR} años de experiencia o más. */
    public boolean esSenior() {
        return aniosExperiencia >= ANIOS_SENIOR;
    }

    @Override
    public String registrar() {
        return "Guía registrado: " + getNombreCompleto();
    }

    @Override
    public String mostrarDatos() {
        return "[GUÍA] %s\n%s\nIdiomas      : %s\nExperiencia  : %d años\nEspecialidades: %s"
                .formatted(esSenior() ? "Senior" : "Junior", super.mostrarDatos(),
                        String.join(", ", idiomas), aniosExperiencia,
                        String.join(", ", especialidades));
    }
}
