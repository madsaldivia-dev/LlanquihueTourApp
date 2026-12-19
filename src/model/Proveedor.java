package model;

import utils.Validador;

/**
 * Proveedor que trabaja con la agencia (empresa de un tipo de servicio).
 * Es la superclase de {@link OperadorTransporte} y {@link ProveedorAlojamiento}.
 */
public class Proveedor extends Persona {

    private String codigo;
    private String empresa;
    private TipoProveedor tipo;

    /**
     * @param codigo  código único del proveedor (por ejemplo "PROV001").
     * @param empresa nombre de la empresa.
     * @param tipo    tipo de servicio que ofrece.
     * @throws IllegalArgumentException si algún dato es inválido.
     * @see Persona#Persona(String, String, Rut, Direccion, String, String)
     */
    public Proveedor(String nombre, String apellido, Rut rut, Direccion direccion,
                     String email, String telefono,
                     String codigo, String empresa, TipoProveedor tipo) {
        super(nombre, apellido, rut, direccion, email, telefono);
        setCodigo(codigo);
        setEmpresa(empresa);
        setTipo(tipo);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = Validador.textoNoVacio(codigo, "código");
    }

    public String getEmpresa() {
        return empresa;
    }

    public void setEmpresa(String empresa) {
        this.empresa = Validador.textoNoVacio(empresa, "empresa");
    }

    public TipoProveedor getTipo() {
        return tipo;
    }

    public void setTipo(TipoProveedor tipo) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de proveedor no puede ser nulo.");
        }
        this.tipo = tipo;
    }

    @Override
    public String registrar() {
        return "Proveedor registrado: " + empresa + " [" + codigo + "]";
    }

    @Override
    public String mostrarDatos() {
        return "[PROVEEDOR] %s | %s | %s\n%s".formatted(codigo, empresa, tipo, super.mostrarDatos());
    }
}

