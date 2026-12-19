package utils;

import model.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

/**
 * Clase utilitaria que lee los archivos .txt (UTF-8, campos separados por ';')
 * y los convierte en objetos del modelo.
 * Una línea con error no detiene la carga: se salta y se informa en el
 * {@link ResultadoCarga}. Las líneas vacías y las que empiezan con '#' se ignoran.
 */
public final class LectorArchivos {

    private static final String SEPARADOR = ";";

    private LectorArchivos() {
        // Clase utilitaria: no se instancia.
    }

    /** Convierte los campos de una línea en un objeto. */
    @FunctionalInterface
    private interface ParserLinea<T> {
        T parsear(String[] campos) throws RutInvalidoException, DatoInvalidoException, CupoInsuficienteException;
    }

    /**
     * Lee un archivo línea a línea aplicando un parser a cada una.
     * Es el único lugar donde se abre el archivo y se manejan los errores.
     */
    private static <T> ResultadoCarga<T> cargar(Path ruta, int camposEsperados, ParserLinea<T> parser) {
        ResultadoCarga<T> resultado = new ResultadoCarga<>(ruta.getFileName().toString());
        List<String> lineas;
        try {
            lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);
        } catch (IOException e) {
            resultado.agregarError("no se pudo leer el archivo (" + e.getMessage() + ")");
            return resultado;
        }

        for (int i = 0; i < lineas.size(); i++) {
            String linea = lineas.get(i).trim();
            if (linea.isEmpty() || linea.startsWith("#")) {
                continue;
            }
            String[] campos = Arrays.stream(linea.split(SEPARADOR, -1)).map(String::trim).toArray(String[]::new);
            if (campos.length != camposEsperados) {
                resultado.agregarError(i + 1, "se esperaban %d campos y hay %d."
                        .formatted(camposEsperados, campos.length));
                continue;
            }
            try {
                resultado.agregarDato(parser.parsear(campos));
            } catch (RutInvalidoException | DatoInvalidoException | CupoInsuficienteException
                     | IllegalArgumentException | IllegalStateException e) {
                resultado.agregarError(i + 1, e.getMessage());
            }
        }
        return resultado;
    }

    /** Convierte un campo a entero con un mensaje de error claro. */
    private static int entero(String valor, String campo) throws DatoInvalidoException {
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new DatoInvalidoException("'" + valor + "' no es un número válido para " + campo + ".", e);
        }
    }

    /** Separa una lista escrita como "a,b,c". */
    private static List<String> lista(String valor) {
        return valor.isEmpty() ? new ArrayList<>() : Arrays.asList(valor.split(","));
    }

    /** Construye la dirección a partir de los campos calle, número, comuna y región. */
    private static Direccion direccion(String[] c, int desde) throws DatoInvalidoException {
        return new Direccion(c[desde], entero(c[desde + 1], "número de dirección"), c[desde + 2], c[desde + 3]);
    }

    /**
     * Formato: rut;nombre;apellido;calle;numero;comuna;region;email;telefono;idCliente;nacionalidad
     *
     * @param ruta archivo de clientes.
     * @return clientes cargados y errores encontrados.
     */
    public static ResultadoCarga<Cliente> cargarClientes(Path ruta) {
        return cargar(ruta, 11, c -> new Cliente(c[1], c[2], new Rut(c[0]), direccion(c, 3),
                c[7], c[8], c[9], c[10]));
    }

    /**
     * Formato: rut;nombre;apellido;calle;numero;comuna;region;email;telefono;idiomas;anios;especialidades
     * (idiomas y especialidades separados por coma).
     *
     * @param ruta archivo de guías.
     * @return guías cargados y errores encontrados.
     */
    public static ResultadoCarga<Guia> cargarGuias(Path ruta) {
        return cargar(ruta, 12, c -> new Guia(c[1], c[2], new Rut(c[0]), direccion(c, 3),
                c[7], c[8], lista(c[9]), entero(c[10], "años de experiencia"), lista(c[11])));
    }

    /**
     * Formato: codigo;tipo;rut;nombre;apellido;calle;numero;comuna;region;email;telefono;empresa;estrellas;habitaciones
     * Según el tipo se crea un {@link OperadorTransporte}, un {@link ProveedorAlojamiento}
     * (usa estrellas y habitaciones) o un {@link Proveedor} genérico.
     *
     * @param ruta archivo de proveedores.
     * @return proveedores cargados y errores encontrados.
     */
    public static ResultadoCarga<Proveedor> cargarProveedores(Path ruta) {
        return cargar(ruta, 14, c -> {
            TipoProveedor tipo = TipoProveedor.desdeTexto(c[1]);
            Rut rut = new Rut(c[2]);
            Direccion dir = direccion(c, 5);
            return switch (tipo) {
                case TRANSPORTE -> new OperadorTransporte(c[3], c[4], rut, dir, c[9], c[10], c[0], c[11]);
                case ALOJAMIENTO -> new ProveedorAlojamiento(c[3], c[4], rut, dir, c[9], c[10], c[0], c[11],
                        entero(c[12], "estrellas"), entero(c[13], "habitaciones"));
                default -> new Proveedor(c[3], c[4], rut, dir, c[9], c[10], c[0], c[11], tipo);
            };
        });
    }

    /**
     * Formato: patente;marca;capacidad;codigoProveedor
     * Cada vehículo se agrega a la flota del operador de transporte indicado.
     *
     * @param ruta       archivo de vehículos.
     * @param operadores operadores de transporte disponibles.
     * @return vehículos cargados y errores encontrados.
     */
    public static ResultadoCarga<Vehiculo> cargarVehiculos(Path ruta, List<OperadorTransporte> operadores) {
        return cargar(ruta, 4, c -> {
            OperadorTransporte operador = buscar(operadores, OperadorTransporte::getCodigo, c[3],
                    "un operador de transporte con código");
            Vehiculo vehiculo = new Vehiculo(c[0], c[1], entero(c[2], "capacidad"));
            operador.agregarVehiculo(vehiculo);
            return vehiculo;
        });
    }

    /**
     * Formato: codigo;lugar;hora;descripcion
     *
     * @param ruta archivo de paradas.
     * @return paradas cargadas y errores encontrados.
     */
    public static ResultadoCarga<Parada> cargarParadas(Path ruta) {
        return cargar(ruta, 4, c -> new Parada(c[0], c[1], c[2], c[3]));
    }

    /** Convierte un campo a número decimal con un mensaje de error claro. */
    private static double decimal(String valor, String campo) throws DatoInvalidoException {
        try {
            return Double.parseDouble(valor);
        } catch (NumberFormatException e) {
            throw new DatoInvalidoException("'" + valor + "' no es un número válido para " + campo + ".", e);
        }
    }

    /** Convierte "true" o "false" en booleano; cualquier otro texto es un error. */
    private static boolean logico(String valor, String campo) throws DatoInvalidoException {
        if (!valor.equalsIgnoreCase("true") && !valor.equalsIgnoreCase("false")) {
            throw new DatoInvalidoException("'" + valor + "' debe ser true o false en " + campo + ".");
        }
        return Boolean.parseBoolean(valor);
    }

    /**
     * Busca en una lista el elemento cuya clave coincide, o falla con un mensaje
     * que nombra lo que no se encontró.
     */
    private static <V> V buscar(List<V> lista, Function<V, String> clave, String valor, String descripcion)
            throws DatoInvalidoException {
        return lista.stream().filter(e -> clave.apply(e).equals(valor)).findFirst()
                .orElseThrow(() -> new DatoInvalidoException("no existe " + descripcion + " '" + valor + "'."));
    }

    /**
     * Formato: tipo;codigo;nombre;descripcion;precioBase;cupos;rutGuia;codigosProveedores;codigosParadas;extra1;extra2
     * El tipo (GASTRONOMICA, CULTURAL o LACUSTRE) define los dos últimos campos:
     * cocina y almuerzo, temática y museo, o embarcación y horas de navegación.
     *
     * @param ruta        archivo de paquetes.
     * @param guias       guías disponibles.
     * @param proveedores proveedores disponibles.
     * @param paradas     paradas disponibles.
     * @return paquetes cargados y errores encontrados.
     */
    public static ResultadoCarga<PaqueteTuristico> cargarPaquetes(Path ruta, List<Guia> guias,
                                                                  List<Proveedor> proveedores, List<Parada> paradas) {
        return cargar(ruta, 11, c -> {
            Guia guia = buscar(guias, g -> g.getRut().getNumero(), c[6], "un guía con RUT");
            double precio = decimal(c[4], "precio base");
            int cupos = entero(c[5], "cupos");
            PaqueteTuristico paquete = switch (c[0].toUpperCase()) {
                case "GASTRONOMICA" -> new RutaGastronomica(c[1], c[2], c[3], precio, cupos, guia,
                        c[9], logico(c[10], "incluye almuerzo"));
                case "CULTURAL" -> new ExcursionCultural(c[1], c[2], c[3], precio, cupos, guia,
                        c[9], logico(c[10], "incluye museo"));
                case "LACUSTRE" -> new PaseoLacustre(c[1], c[2], c[3], precio, cupos, guia,
                        c[9], decimal(c[10], "duración"));
                default -> throw new DatoInvalidoException("tipo de paquete desconocido: '" + c[0] + "'.");
            };
            for (String codigo : lista(c[7])) {
                paquete.agregarProveedor(buscar(proveedores, Proveedor::getCodigo, codigo.trim(), "un proveedor con código"));
            }
            for (String codigo : lista(c[8])) {
                paquete.agregarParada(buscar(paradas, Parada::getCodigo, codigo.trim(), "una parada con código"));
            }
            return paquete;
        });
    }

    /**
     * Formato: codigo;rutCliente;codigoPaquete;fecha(yyyy-MM-dd);personas;estado
     * El estado (PENDIENTE, CONFIRMADA o CANCELADA) se aplica después de crear la reserva,
     * por lo que descuenta cupos igual que una reserva hecha desde el menú.
     *
     * @param ruta     archivo de reservas.
     * @param clientes clientes disponibles.
     * @param paquetes paquetes disponibles.
     * @return reservas cargadas y errores encontrados (incluye las que no tenían cupos).
     */
    public static ResultadoCarga<Reserva> cargarReservas(Path ruta, List<Cliente> clientes,
                                                         List<PaqueteTuristico> paquetes) {
        return cargar(ruta, 6, c -> {
            Cliente cliente = buscar(clientes, cl -> cl.getRut().getNumero(), c[1], "un cliente con RUT");
            PaqueteTuristico paquete = buscar(paquetes, PaqueteTuristico::getCodigo, c[2], "un paquete con código");
            LocalDate fecha;
            try {
                fecha = LocalDate.parse(c[3]);
            } catch (DateTimeParseException e) {
                throw new DatoInvalidoException("la fecha '" + c[3] + "' debe tener formato yyyy-MM-dd.", e);
            }
            Reserva reserva = new Reserva(c[0], cliente, paquete, fecha, entero(c[4], "personas"));
            switch (c[5].toUpperCase()) {
                case "PENDIENTE" -> { }
                case "CONFIRMADA" -> reserva.confirmar();
                case "CANCELADA" -> reserva.cancelar();
                default -> {
                    reserva.cancelar();
                    throw new DatoInvalidoException("estado de reserva desconocido: '" + c[5] + "'.");
                }
            }
            return reserva;
        });
    }
}
