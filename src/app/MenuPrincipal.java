package app;


import data.Agencia;
import data.GestorPaquetes;
import data.GestorPersonas;
import data.GestorReservas;
import model.*;
import utils.CupoInsuficienteException;
import utils.DatoInvalidoException;
import utils.Validador;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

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
    private final GestorPaquetes paquetes = agencia.getPaquetes();
    private final GestorReservas reservas = agencia.getReservas();

    public MenuPrincipal(Path carpetaDatos) {
        this.carpetaDatos = carpetaDatos;
    }

    /** Carga los datos y muestra el menú hasta que el usuario elige salir. */
    public void iniciar(){
        System.out.println("=== LLANQUIHUE TOUR ===");
        cargarDatos();
   //     listarPersonas();
        int opcion;
        do {
            imprimirMenu();
            opcion = entrada.opcion(13);
            try {
                ejecutar(opcion);
            } catch (DatoInvalidoException | CupoInsuficienteException
                     | IllegalStateException | IllegalArgumentException e) {
                System.out.println("\n[ERROR] " + e.getMessage());
            }
            if (opcion != 0) {
                entrada.pausa();
            }
        } while (opcion != 0);
        System.out.println("¡Hasta pronto!");

    }
    private void imprimirMenu() {
        System.out.println("""

                ----- MENÚ PRINCIPAL -----
                 1. Listar personas              8. Crear reserva
                 2. Buscar persona (RUT/nombre)  9. Confirmar reserva
                 3. Filtrar guías por idioma    10. Cancelar reserva
                 4. Listar paquetes             11.  Listar reservas
                 5. Filtrar paquetes            12. Resumen general (polimorfismo)
                 6. Detalle y cotización         0. Salir
                 7. Registrar cliente nuevo""");
    }
    private void ejecutar(int opcion) throws DatoInvalidoException, CupoInsuficienteException {
        switch (opcion) {
            case 1 -> listarPersonas();
            case 2 -> buscarPersona();
            case 3 -> mostrar("Guías", personas.filtrarGuiasPorIdioma(entrada.texto("Idioma")));
           case 4 -> mostrar("Paquetes", paquetes.listarTodos());
           case 5 -> filtrarPaquetes();
            case 6 -> detalleYCotizacion();
            case 7 -> registrarCliente();
           case 8 -> crearReserva();
            case 9 -> confirmarReserva();
            case 10 -> cancelarReserva();
            case 11 -> listarReservas();
            case 12 -> resumenGeneral();
            default -> { }
        }
    }
    private void detalleYCotizacion(){
        entrada.elegir("Elija un paquete", paquetes.listarTodos(), p -> p.getCodigo() + " - " + p.getNombre()).ifPresent(
                 p -> {
                     System.out.println("\n" + p.mostrarDatos());
                     int cantidad = entrada.entero( "Cantidad de personas");
                     double descuento = entrada.porcentaje( "Descuento % (0 = sin descuento)");
                     System.out.printf("Total sin descuento: %,.0f%n", p.calcularPrecio(cantidad));
                     if (descuento >0){
                         System.out.printf("Total con %.0f%% de descuento: $%,.0f%n", descuento, p.calcularPrecio(cantidad,descuento));
                     }
                 } );
    }

    private void buscarPersona() {
        String consulta = entrada.texto("RUT o nombre a buscar");
        List<Persona> encontradas = personas.buscarPorRut(consulta.replace(".", "").toUpperCase())
                .map(List::of)
                .orElseGet(() -> personas.buscarPorNombre(consulta));
        mostrar("Resultados para '" + consulta + "'", encontradas);
    }

    private void filtrarPaquetes(){
        System.out.println("1. Gastronómica  2. Cultural  3. Lacustre");
        switch (entrada.opcion(3)) {
            case 1 -> mostrar("Rutas gastronómicas", paquetes.filtrarPorTipo(RutaGastronomica.class));
            case 2 -> mostrar("Excursiones culturales", paquetes.filtrarPorTipo(ExcursionCultural.class));
            case 3 -> mostrar("Paseos lacustres", paquetes.filtrarPorTipo(PaseoLacustre.class));
            default -> { }
        }
    }
    // ---------- Registro y reservas ----------

    private void registrarCliente() throws DatoInvalidoException {
        System.out.println("\n--- Registro de cliente nuevo ---");
        Rut rut = entrada.pedir("RUT (ej. 12345678-5)", Rut::new);
        if (personas.buscarPorRut(rut.getNumero()).isPresent()) {
            throw new DatoInvalidoException("Ya existe una persona registrada con RUT " + rut + ".");
        }
        String nombre = entrada.texto("Nombre");
        String apellido = entrada.texto("Apellido");
        String calle = entrada.texto("Calle");
        int numero = entrada.entero("Número");
        String comuna = entrada.texto("Comuna");
        String region = entrada.texto("Región");
        String email = entrada.pedir("Email", Validador::email);
        String telefono = entrada.pedir("Teléfono", Validador::telefono);
        String nacionalidad = entrada.texto("Nacionalidad");

        Cliente cliente = new Cliente(nombre, apellido, rut, new Direccion(calle, numero, comuna, region),
                email, telefono, personas.siguienteIdCliente(), nacionalidad);
        personas.agregar(cliente);
        System.out.println("\n" + cliente.registrar());
    }

    private void crearReserva() throws CupoInsuficienteException {

        var cliente = entrada.elegir("Cliente que reserva", personas.listarPorTipo(Cliente.class),
                c -> c.getNombreCompleto() + "(" + c.getRut() + ")");
        if (cliente.isEmpty()) {
            return;
        }
        var paquete = entrada.elegir("Paquete a reservar", paquetes.listarTodos(),
                p -> "%s - %s (cupos: %d)".formatted(p.getCodigo(), p.getNombre(), p.getCupos()));
        if (paquete.isEmpty()) {
            return;
        }
        var fecha = entrada.fecha("Fecha del tour");
        int cantidad = entrada.entero("Cantidad de personas");
        Reserva reserva = reservas.crearReserva(cliente.get(), paquete.get(), fecha, cantidad);
        System.out.println("\n" + reserva.registrar() + "\n" + reserva.mostrarDatos());
    }

    private void confirmarReserva() throws DatoInvalidoException {
        var elegida = entrada.elegir("Reserva a confirmar", reservas.filtrarPorEstado(EstadoReserva.PENDIENTE),
                Reserva::mostrarDatos);
        if (elegida.isPresent()) {
            reservas.confirmar(elegida.get().getCodigo());
            System.out.println("Reserva " + elegida.get().getCodigo() + " confirmada.");
        }
    }
    private void cancelarReserva() throws DatoInvalidoException {
        List<Reserva> activas = reservas.listarTodas().stream()
                .filter(r -> r.getEstado() != EstadoReserva.CANCELADA).toList();
        var elegida = entrada.elegir("Reserva a cancelar", activas, Reserva::mostrarDatos);
        if (elegida.isPresent()) {
            reservas.cancelar(elegida.get().getCodigo());
            System.out.println("Reserva " + elegida.get().getCodigo() + " cancelada. Cupos devueltos.");
        }
    }
    private void listarReservas() {
        System.out.println("1. Todas  2. De un cliente  3. Por estado");
        switch (entrada.opcion(3)) {
            case 1 -> {
                mostrar("Reservas", reservas.listarTodas());
                System.out.printf("Total de reservas confirmadas: $%,.0f%n", reservas.totalConfirmado());
            }
            case 2 -> entrada.elegir("Cliente", personas.listarPorTipo(Cliente.class), Cliente::getNombreCompleto)
                    .ifPresent(c -> mostrar("Reservas de " + c.getNombreCompleto(), reservas.listarPorCliente(c)));
            case 3 -> entrada.elegir("Estado", Arrays.asList(EstadoReserva.values()), EstadoReserva::getDescripcion)
                    .ifPresent(e -> mostrar("Reservas " + e, reservas.filtrarPorEstado(e)));
            default -> { }
        }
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
    private void resumenGeneral() {
        List<Registrable> todo = new ArrayList<>(personas.listarTodas());
        for (OperadorTransporte operador : personas.listarPorTipo(OperadorTransporte.class)) {
            todo.addAll(operador.getFlota());
        }
        todo.addAll(paquetes.listarRegistrables());
        todo.addAll(reservas.listarRegistrables());

        int nPersonas = 0, nVehiculos = 0, nPaquetes = 0, nReservas = 0;
        System.out.println("\n=== TODAS LAS ENTIDADES REGISTRABLES (" + todo.size() + ") ===");
        for (Registrable r : todo) {
            String linea = r.mostrarDatos().lines().findFirst().orElse("");
            if (r instanceof Persona p) {
                nPersonas++;
                linea = p.getClass().getSimpleName() + " - " + p.getNombreCompleto();
            } else if (r instanceof Vehiculo) {
                nVehiculos++;
            } else if (r instanceof PaqueteTuristico p) {
                nPaquetes++;
                linea += " | cupos: " + p.getCupos();
            } else if (r instanceof Reserva) {
                nReservas++;
            }
            System.out.println(" - " + linea);
        }
        System.out.printf("%nPersonas: %d | Vehículos: %d | Paquetes: %d | Reservas: %d%n",
                nPersonas, nVehiculos, nPaquetes, nReservas);
    }
}




