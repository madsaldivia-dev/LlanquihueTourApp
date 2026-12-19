package app;

import utils.RutInvalidoException;
import utils.Validador;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Function;

/**
 * Lectura de datos por consola. Cuando el usuario escribe un dato inválido
 * muestra el motivo y vuelve a preguntar, en lugar de cerrar el programa.
 */
public class EntradaConsola {

    /** Convierte el texto escrito en un valor; lanza una excepción si es inválido. */
    @FunctionalInterface
    public interface Convertidor<T> {
        T convertir(String texto) throws RutInvalidoException;
    }

    private final Scanner scanner = new Scanner(System.in);

    /**
     * Pregunta una y otra vez hasta que el texto sea convertible.
     *
     * @param etiqueta nombre del dato que se pide.
     * @param conv     conversión y validación del texto.
     * @param <T>      tipo del dato obtenido.
     * @return el dato válido.
     */
    public <T> T pedir(String etiqueta, Convertidor<T> conv) {
        while (true) {
            System.out.print(etiqueta + ": ");
            String linea = scanner.nextLine().trim();
            try {
                return conv.convertir(linea);
            } catch (RutInvalidoException | IllegalArgumentException e) {
                System.out.println("  [ERROR] " + e.getMessage());
            }
        }
    }

    /** Pide un texto que no puede estar vacío. */
    public String texto(String etiqueta) {
        return pedir(etiqueta, s -> Validador.textoNoVacio(s, etiqueta));
    }

    /** Pide un número entero positivo. */
    public int entero(String etiqueta) {
        return pedir(etiqueta, s -> {
            try {
                return Validador.enteroPositivo(Integer.parseInt(s), etiqueta);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("'" + s + "' no es un número entero válido.");
            }
        });
    }

    /** Pide un porcentaje entre 0 y 100. */
    public double porcentaje(String etiqueta) {
        return pedir(etiqueta, s -> {
            try {
                double valor = Double.parseDouble(s.replace(',', '.'));
                if (valor < 0 || valor > 100) {
                    throw new IllegalArgumentException("El porcentaje debe estar entre 0 y 100.");
                }
                return valor;
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("'" + s + "' no es un número válido.");
            }
        });
    }

    /** Pide una fecha futura (o de hoy) con formato yyyy-MM-dd. */
    public LocalDate fecha(String etiqueta) {
        return pedir(etiqueta + " (yyyy-MM-dd)", s -> {
            try {
                LocalDate fecha = LocalDate.parse(s);
                if (fecha.isBefore(LocalDate.now())) {
                    throw new IllegalArgumentException("La fecha no puede ser anterior a hoy.");
                }
                return fecha;
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("'" + s + "' no es una fecha válida (use yyyy-MM-dd).");
            }
        });
    }

    /**
     * Pide una opción numérica entre 0 y el máximo indicado.
     *
     * @param maximo última opción válida.
     * @return la opción elegida.
     */
    public int opcion(int maximo) {
        return pedir("Opción", s -> {
            try {
                int valor = Integer.parseInt(s);
                if (valor < 0 || valor > maximo) {
                    throw new IllegalArgumentException("Elija un número entre 0 y " + maximo + ".");
                }
                return valor;
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("'" + s + "' no es una opción válida.");
            }
        });
    }

    /**
     * Muestra una lista numerada y pide elegir un elemento.
     *
     * @param titulo      encabezado de la lista.
     * @param elementos   elementos entre los que elegir.
     * @param descripcion cómo se muestra cada elemento.
     * @param <T>         tipo de los elementos.
     * @return el elemento elegido, o vacío si no hay elementos o se eligió 0 (cancelar).
     */
    public <T> Optional<T> elegir(String titulo, List<T> elementos, Function<T, String> descripcion) {
        if (elementos.isEmpty()) {
            System.out.println("No hay elementos para elegir en: " + titulo);
            return Optional.empty();
        }
        System.out.println("\n" + titulo);
        for (int i = 0; i < elementos.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, descripcion.apply(elementos.get(i)));
        }
        System.out.println("  0. Cancelar");
        int opcion = opcion(elementos.size());
        return opcion == 0 ? Optional.empty() : Optional.of(elementos.get(opcion - 1));
    }

    /** Espera a que el usuario presione Enter. */
    public void pausa() {
        System.out.print("\nPresione Enter para continuar...");
        scanner.nextLine();
    }
}
