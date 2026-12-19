package app;

import java.nio.file.Path;

/**
 * Punto de entrada de la aplicación de consola de Llanquihue Tour.
 * Uso: {@code java app.Main [carpeta-con-los-txt]} (por defecto, "resources").
 */
public class Main {

    /**
     * Inicia el menú de consola.
     *
     * @param args opcional: ruta de la carpeta con los archivos .txt.
     */
    public static void main(String[] args) {
        Path carpetaDatos = Path.of(args.length > 0 ? args[0] : "resources");
        new MenuPrincipal(carpetaDatos).iniciar();
    }
}
