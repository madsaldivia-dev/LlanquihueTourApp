package model;

import utils.RutInvalidoException;

/**
 * Objeto de valor que representa un RUT chileno ya validado.
 * Al crearse (o modificarse) comprueba el formato XXXXXXXX-Y y
 * el dígito verificador mediante el algoritmo módulo 11.
 */
public class Rut {

    private String numero;

    /**
     * Crea un RUT validándolo y normalizándolo (sin puntos, con K en mayúscula).
     *
     * @param numero texto del RUT, por ejemplo "12.345.678-5".
     * @throws RutInvalidoException si el formato o el dígito verificador son incorrectos.
     */
    public Rut(String numero) throws RutInvalidoException {
        this.numero = validar(numero);
    }

    /**
     * Obtiene el RUT normalizado.
     *
     * @return RUT con formato XXXXXXXX-Y.
     */
    public String getNumero() {
        return numero;
    }

    /**
     * Reemplaza el RUT, validándolo nuevamente.
     *
     * @param numero nuevo RUT.
     * @throws RutInvalidoException si el nuevo RUT es inválido.
     */
    public void setNumero(String numero) throws RutInvalidoException {
        this.numero = validar(numero);
    }

    /**
     * Valida el formato y el dígito verificador de un RUT.
     *
     * @param texto RUT ingresado.
     * @return RUT normalizado.
     * @throws RutInvalidoException si no cumple el formato o el dígito no coincide.
     */
    private static String validar(String texto) throws RutInvalidoException {
        String rut = (texto == null) ? "" : texto.replace(".", "").trim().toUpperCase();

        if (!rut.matches("[0-9]{7,8}-[0-9K]")) {
            throw new RutInvalidoException(
                    "Formato de RUT inválido: '" + texto + "'. Se esperaba XXXXXXXX-Y.");
        }

        String cuerpo = rut.substring(0, rut.indexOf('-'));
        char digitoIngresado = rut.charAt(rut.length() - 1);
        char digitoEsperado = calcularDigito(cuerpo);

        if (digitoIngresado != digitoEsperado) {
            throw new RutInvalidoException(
                    "Dígito verificador incorrecto en '" + texto + "'. Se esperaba " + digitoEsperado + ".");
        }
        return rut;
    }

    /**
     * Calcula el dígito verificador con el algoritmo módulo 11.
     *
     * @param cuerpo parte numérica del RUT, sin dígito verificador.
     * @return '0'-'9' o 'K'.
     */
    private static char calcularDigito(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        return (resto == 10) ? 'K' : (char) ('0' + resto);
    }

    /**
     * Dos RUT son iguales si tienen el mismo número normalizado
     * (necesario para usarlos como clave de un HashMap).
     */
    @Override
    public boolean equals(Object otro) {
        return otro instanceof Rut r && numero.equals(r.numero);
    }

    @Override
    public int hashCode() {
        return numero.hashCode();
    }

    /**
     * @return el RUT normalizado.
     */
    @Override
    public String toString() {
        return numero;
    }
}

