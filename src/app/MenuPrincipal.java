package app;


import data.Agencia;
import data.GestorPaquetes;
import data.GestorPersonas;
import data.GestorReservas;
import model.Cliente;
import model.Guia;
import model.Proveedor;
import model.Registrable;

import java.nio.file.Path;
import java.util.List;

/**
 * Menú de consola de Llanquihue Tour. Carga los datos de los archivos .txt al
 * iniciar y permite consultar, filtrar y registrar información.
 * Aquí se atrapan y muestran los errores: el modelo y los gestores solo los lanzan.
 */
public class MenuPrincipal {

    private final Path carpetaDatos;
    private final EntradaConsola entrada = new EntradaConsola();
    private final Agencia agencia = new Agencia();
    private final GestorPersonas personas = agencia.getPersonas();
//    private final GestorPaquetes paquetes = agencia.getPaquetes();
//    private final GestorReservas reservas = agencia.getReservas();

    public MenuPrincipal(Path carpetaDatos) {
        this.carpetaDatos = carpetaDatos;
    }

    /** Carga los datos y muestra el menú hasta que el usuario elige salir. */
    public void iniciar(){
        System.out.println("=== LLANQUIHUE TOUR ===");
        cargarDatos();
        listarPersonas();
    }
    /** Carga los .txt mediante {@link Agencia} y muestra el informe de la carga. */
    private void cargarDatos() {
        System.out.println("Cargando datos desde " + carpetaDatos.toAbsolutePath() + " ...");
        agencia.cargarDatos(carpetaDatos).forEach(linea -> System.out.println("  " + linea));

        System.out.println("Hasta pronto");
    }

    // ---------- Consultas ----------

    private void mostrar(String titulo, List<? extends Registrable> lista) {
        System.out.println("\n=== " + titulo.toUpperCase() + " (" + lista.size() + ") ===");
        if (lista.isEmpty()) {
            System.out.println("No hay resultados.");
        }
        lista.forEach(r -> System.out.println(r.mostrarDatos() + "\n"));
    }

    private void listarPersonas(){
        System.out.println("1. Clientes 2. Guias 3. Proveedores  4. Todas");
        switch (entrada.opcion( 4)){
            case 1 -> mostrar ( "Clientes", personas.listarPorTipo(Cliente.class));
            case 2 -> mostrar("Guias", personas.listarPorTipo(Guia.class));
            case 3 -> mostrar("Proveedores", personas.listarPorTipo(Proveedor.class));
            case 4 -> mostrar("Personas", personas.listarTodas());
            default -> { }
        }

    }



}
