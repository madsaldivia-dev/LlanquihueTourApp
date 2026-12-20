package data;

import model.*;
import utils.DatoInvalidoException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Administra los paquetes turísticos en un {@code ArrayList}.
 * Impide registrar dos paquetes con el mismo código.
 */
public class GestorPaquetes {

    private final List<PaqueteTuristico> paquetes = new ArrayList<>();

    /**
     * Agrega un paquete si su código todavía no existe.
     *
     * @param paquete paquete a agregar.
     * @throws DatoInvalidoException si es nulo o el código ya está registrado.
     */
    public void agregar(PaqueteTuristico paquete) throws DatoInvalidoException {
        if (paquete == null) {
            throw new DatoInvalidoException("No se puede registrar un paquete nulo.");
        }
        if (buscarPorCodigo(paquete.getCodigo()).isPresent()) {
            throw new DatoInvalidoException("Ya existe un paquete con código " + paquete.getCodigo() + ".");
        }
        paquetes.add(paquete);
    }

    /**
     * Agrega varios paquetes; los repetidos no detienen el proceso.
     *
     * @param nuevos paquetes a agregar.
     * @return mensajes de los paquetes que no se pudieron agregar.
     */
    public List<String> agregarTodos(List<? extends PaqueteTuristico> nuevos) {
        List<String> errores = new ArrayList<>();
        for (PaqueteTuristico p : nuevos) {
            try {
                agregar(p);
            } catch (DatoInvalidoException e) {
                errores.add(e.getMessage());
            }
        }
        return errores;
    }

    /**
     * @param codigo código del paquete.
     * @return el paquete, o vacío si no existe.
     */
    public Optional<PaqueteTuristico> buscarPorCodigo(String codigo) {
        return paquetes.stream().filter(p -> p.getCodigo().equals(codigo)).findFirst();
    }

    /** @return todos los paquetes en orden de ingreso. */
    public List<PaqueteTuristico> listarTodos() {
        return new ArrayList<>(paquetes);
    }

    /**
     * Lista los paquetes de un tipo concreto.
     *
     * @param tipo clase buscada, por ejemplo {@code PaseoLacustre.class}.
     * @param <T>  subtipo de {@link PaqueteTuristico}.
     * @return paquetes de ese tipo.
     */
    public <T extends PaqueteTuristico> List<T> filtrarPorTipo(Class<T> tipo) {
        return paquetes.stream().filter(tipo::isInstance).map(tipo::cast).toList();
    }

    /**
     * @param maximo precio base máximo por persona.
     * @return paquetes cuyo precio base no supera el máximo.
     */
    public List<PaqueteTuristico> filtrarPorPrecioMaximo(double maximo) {
        return paquetes.stream().filter(p -> p.getPrecioBase() <= maximo).toList();
    }

    /**
     * @param personas cantidad de personas del grupo.
     * @return paquetes con cupos suficientes para ese grupo.
     */
    public List<PaqueteTuristico> filtrarConCupo(int personas) {
        return paquetes.stream().filter(p -> p.hayCupo(personas)).toList();
    }

    /**
     * @param guia guía buscado.
     * @return paquetes que dirige ese guía.
     */
    public List<PaqueteTuristico> filtrarPorGuia(Guia guia) {
        return paquetes.stream().filter(p -> p.getGuia() == guia).toList();
    }

    /**
     * @param proveedor proveedor buscado.
     * @return paquetes que usan ese proveedor.
     */
    public List<PaqueteTuristico> filtrarPorProveedor(Proveedor proveedor) {
        return paquetes.stream().filter(p -> p.getProveedores().contains(proveedor)).toList();
    }

    /** @return todos los paquetes como lista polimórfica de {@link Registrable}. */
    public List<Registrable> listarRegistrables() {
        return new ArrayList<>(paquetes);
    }

    /** @return cantidad de paquetes registrados. */
    public int total() {
        return paquetes.size();
    }
}
