package data;

import model.*;
import utils.DatoInvalidoException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Administra todas las personas del sistema (clientes, guías y proveedores)
 * en un {@code ArrayList}. Impide registrar dos personas con el mismo RUT.
 */
public class GestorPersonas {

    private final List<Persona> personas = new ArrayList<>();

    /**
     * Agrega una persona si su RUT todavía no está registrado.
     *
     * @param persona persona a agregar.
     * @throws DatoInvalidoException si es nula o ya existe una persona con ese RUT.
     */
    public void agregar(Persona persona) throws DatoInvalidoException {
        if (persona == null) {
            throw new DatoInvalidoException("No se puede registrar una persona nula.");
        }
        String rut = persona.getRut().getNumero();
        if (buscarPorRut(rut).isPresent()) {
            throw new DatoInvalidoException("Ya existe una persona registrada con RUT " + rut + ".");
        }
        personas.add(persona);
    }

    /**
     * Agrega varias personas; las repetidas no detienen el proceso.
     *
     * @param nuevas personas a agregar.
     * @return mensajes de las personas que no se pudieron agregar (vacío si todas entraron).
     */
    public List<String> agregarTodas(List<? extends Persona> nuevas) {
        List<String> errores = new ArrayList<>();
        for (Persona p : nuevas) {
            try {
                agregar(p);
            } catch (DatoInvalidoException e) {
                errores.add(e.getMessage());
            }
        }
        return errores;
    }

    /**
     * @param rut RUT a buscar (formato XXXXXXXX-Y).
     * @return la persona, o vacío si no existe.
     */
    public Optional<Persona> buscarPorRut(String rut) {
        return personas.stream().filter(p -> p.getRut().getNumero().equals(rut)).findFirst();
    }

    /**
     * Busca personas cuyo nombre completo contenga el texto indicado.
     *
     * @param texto texto a buscar, sin distinguir mayúsculas.
     * @return personas que coinciden.
     */
    public List<Persona> buscarPorNombre(String texto) {
        String buscado = texto.toLowerCase();
        return personas.stream()
                .filter(p -> p.getNombreCompleto().toLowerCase().contains(buscado))
                .toList();
    }

    /**
     * Lista las personas de un tipo concreto.
     *
     * @param tipo clase buscada, por ejemplo {@code Guia.class}.
     * @param <T>  subtipo de {@link Persona}.
     * @return personas de ese tipo (incluye sus subclases).
     */
    public <T extends Persona> List<T> listarPorTipo(Class<T> tipo) {
        return personas.stream().filter(tipo::isInstance).map(tipo::cast).toList();
    }

    /**
     * Filtra los guías que hablan un idioma.
     *
     * @param idioma idioma buscado.
     * @return guías que lo hablan.
     */
    public List<Guia> filtrarGuiasPorIdioma(String idioma) {
        return listarPorTipo(Guia.class).stream().filter(g -> g.hablaIdioma(idioma)).toList();
    }

    /**
     * Elimina una persona.
     *
     * @param rut RUT de la persona.
     * @return {@code true} si existía y fue eliminada.
     */
    public boolean eliminar(String rut) {
        return personas.removeIf(p -> p.getRut().getNumero().equals(rut));
    }

    /** @return todas las personas como lista polimórfica de {@link Registrable}. */
    public List<Registrable> listarTodas() {
        return new ArrayList<>(personas);
    }

    /**
     * Cuenta las personas por tipo usando {@code instanceof}.
     *
     * @return resumen como "Clientes: 3 | Guías: 2 | Proveedores: 3".
     */
    public String contarPorTipo() {
        int clientes = 0, guias = 0, proveedores = 0;
        for (Persona p : personas) {
            if (p instanceof Cliente) {
                clientes++;
            } else if (p instanceof Guia) {
                guias++;
            } else if (p instanceof Proveedor) {
                proveedores++;
            }
        }
        return "Clientes: %d | Guías: %d | Proveedores: %d".formatted(clientes, guias, proveedores);
    }

    /**
     * Genera el primer código CLInnn que ningún cliente use todavía.
     *
     * @return código disponible, por ejemplo "CLI004".
     */
    public String siguienteIdCliente() {
        List<Cliente> clientes = listarPorTipo(Cliente.class);
        int numero = clientes.size() + 1;
        while (true) {
            String id = "CLI%03d".formatted(numero);
            boolean enUso = clientes.stream().anyMatch(c -> c.getIdCliente().equals(id));
            if (!enUso) {
                return id;
            }
            numero++;
        }
    }

    /** @return cantidad total de personas registradas. */
    public int total() {
        return personas.size();
    }
}
