package data;

import model.*;
import utils.LectorArchivos;
import utils.ResultadoCarga;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Agrupa los tres gestores del sistema y sabe cargarlos desde los archivos .txt.
 * La consola y la interfaz gráfica comparten esta clase, por lo que la lógica
 * de carga y de negocio no se repite.
 */
public class Agencia {

    private final GestorPersonas personas = new GestorPersonas();
    private final GestorPaquetes paquetes = new GestorPaquetes();
    private final GestorReservas reservas = new GestorReservas();

    public GestorPersonas getPersonas() {
        return personas;
    }

    public GestorPaquetes getPaquetes() {
        return paquetes;
    }

    public GestorReservas getReservas() {
        return reservas;
    }

    /**
     * Lee todos los archivos en el orden en que dependen unos de otros
     * (personas, vehículos, paradas, paquetes y reservas).
     * Una línea con error se informa pero no detiene la carga.
     *
     * @param carpeta carpeta que contiene los .txt.
     * @return informe línea a línea: un resumen por archivo y cada error encontrado.
     */
    public List<String> cargarDatos(Path carpeta) {
        List<String> informe = new ArrayList<>();

        var clientes = LectorArchivos.cargarClientes(carpeta.resolve("clientes.txt"));
        informar(informe, clientes, personas.agregarTodas(clientes.getDatos()));
        var guias = LectorArchivos.cargarGuias(carpeta.resolve("guias.txt"));
        informar(informe, guias, personas.agregarTodas(guias.getDatos()));
        var proveedores = LectorArchivos.cargarProveedores(carpeta.resolve("proveedores.txt"));
        informar(informe, proveedores, personas.agregarTodas(proveedores.getDatos()));

        informar(informe, LectorArchivos.cargarVehiculos(carpeta.resolve("vehiculos.txt"),
                personas.listarPorTipo(OperadorTransporte.class)), List.of());
        var paradas = LectorArchivos.cargarParadas(carpeta.resolve("paradas.txt"));
        informar(informe, paradas, List.of());

        var paq = LectorArchivos.cargarPaquetes(carpeta.resolve("paquetes.txt"),
                personas.listarPorTipo(Guia.class), personas.listarPorTipo(Proveedor.class), paradas.getDatos());
        informar(informe, paq, paquetes.agregarTodos(paq.getDatos()));

        var res = LectorArchivos.cargarReservas(carpeta.resolve("reservas.txt"),
                personas.listarPorTipo(Cliente.class), paquetes.listarTodos());
        informar(informe, res, reservas.agregarTodas(res.getDatos()));

        informe.add("");
        informe.add("Carga terminada. " + personas.contarPorTipo());
        return informe;
    }

    /** Agrega al informe el resumen de un archivo y cada una de sus líneas con error. */
    private void informar(List<String> informe, ResultadoCarga<?> resultado, List<String> erroresExtra) {
        informe.add(resultado.toString());
        resultado.getErrores().forEach(e -> informe.add("    [ERROR] " + e));
        erroresExtra.forEach(e -> informe.add("    [ERROR] " + e));
    }
}
