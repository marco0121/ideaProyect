package org.example.commons.model;

/**
 * Clase EntResponse
 *
 * Almacena datos del response que se regresan en cada uno de lo servicios
 *
 * @author Marco Antonio Lara de la Cruz
 * @version 1.0
 */
public class Response {
    // Propiedades privadas de la clase
    private String mensaje;
    private int codigoOperacion;

    /**
     * Constructor
     *
     * @param codigoOperacion
     * @param tipoMensaje
     * @param mensaje
     * @param detalleMensaje
     * @param datosSalida
     */
    public Response(int codigoOperacion, String mensaje) {

        /**
         * Inicialización de valores para cada uno de los atributos de la clase
         */
        this.mensaje = mensaje;
        this.codigoOperacion = codigoOperacion;

    }

    /**
     * Constructor por defecto sin parametros
     */
    public Response() {
        // Llamada a la clase padre
        super();
    }

    /**
     * @return the mensaje
     */
    public String getMensaje() {
        return mensaje;
    }

    /**
     * @param mensaje the mensaje to set
     */
    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    /**
     * @return the codigoOperacion
     */
    public int getCodigoOperacion() {
        return codigoOperacion;
    }

    /**
     * @param codigoOperacion the codigoOperacion to set
     */
    public void setCodigoOperacion(int codigoOperacion) {
        this.codigoOperacion = codigoOperacion;
    }

    @Override
    public String toString() {
        return "Response [Codigo de operacion = " + codigoOperacion + ", Mensaje = " + mensaje + "]";
    }

}
