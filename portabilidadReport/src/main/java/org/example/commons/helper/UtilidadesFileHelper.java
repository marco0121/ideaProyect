package org.example.commons.helper;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;

import com.baz.captacion.jobs.commons.utilidades.UtilidadesCommons;

/**
 * @author mlara
 *
 */
public class UtilidadesFileHelper {

    private static final String ANSI = "windows-1252";
    /**
     * Constructor por defecto sin parametros
     */
    public UtilidadesFileHelper() {
        // Constructor por defecto sin parametros
    }

    /**
     * Metodo para cargar en BufferedReader un archivo
     *
     * @param nombreArchivo
     * @return
     */
    public BufferedReader leerArchivo(String nombreArchivo) {

        // Escribir mensaje en el log
        String mensajeInicio = "Leyendo archivo: " + nombreArchivo;
        UtilidadesCommons.escribirMensajeEnLog(mensajeInicio);

        // Inicializar instancia de BufferedReader
        BufferedReader bufferedReader = null;

        try {
            // Crear instancia de BufferedReader
            bufferedReader = new BufferedReader(
                    new InputStreamReader(new FileInputStream(nombreArchivo), ANSI));
        }
        catch (IOException ioex) {
            // Mensaje de la excepcion
            String msgException = UtilidadesCommons.getMessageException(ioex);
            // Mensaje a escribir en el log
            String mensaje = "Ocurrio un problema al cargar el archivo en un BufferedReader, " + nombreArchivo + ", "
                    + msgException;
            // Escribir mensaje en el log
            UtilidadesCommons.escribirMensajeEnLog(mensaje);
        }

        // Devolver instancia de BufferedReader
        return bufferedReader;
    }

    /**
     * Metodo que obtiene el numero de lineas que tiene el archivo cargado.
     *
     * @param nombreArchivo
     * @return
     */
    public Long obtenerNumeroDeLineas(String nombreArchivo) {
        // Escribir mensaje en el log
        String mensajeInicio = "Contabilizando lineas del archivo: " + nombreArchivo;
        UtilidadesCommons.escribirMensajeEnLog(mensajeInicio);

        // Inicializar el número de lineas del archivo en 0
        Long numeroDeLineas = 0L;
        try (BufferedReader bufferedReader = new BufferedReader(
                new InputStreamReader(new FileInputStream(nombreArchivo), ANSI))) {
            // Numero de lineas del archivo
            numeroDeLineas = bufferedReader.lines().count();
        }
        catch (IOException e) {
            // Mensaje de la excepcion
            String msgException = UtilidadesCommons.getMessageException(e);
            // Mensaje a escribir en el log
            String mensaje = "Ocurrio un problema al obtener el numero de lineas del archivo " + nombreArchivo + ", "
                    + msgException;
            // Escribir mensaje en el log
            UtilidadesCommons.escribirMensajeEnLog(mensaje);
        }

        // Devolver numero de lineas
        return numeroDeLineas;
    }

    /**
     * Metodo para validar la existencia de un archivo en la ruta especifica que se
     * pasa como parametro.
     *
     * @param pathFile Path absoluto del archivo
     * @return
     */
    public String buscarArchivo(String pathFile) {

        // Escribir mensaje en el log
        UtilidadesCommons.escribirMensajeEnLog("Buscando archivo: " + pathFile);
        // Mensaje de EXITO
        String mensaje = "ARCHIVO_ENCONTRADO";
        // Instancia de FileSystem
        FileSystem fileSys = FileSystems.getDefault();
        // Se crea el Path
        Path path = fileSys.getPath(pathFile);
        // Se valida si existe el archivo
        if (!Files.exists(path)) {
            // Mensaje cuando no existe el archivo
            mensaje = "Archivo no encontrado: " + pathFile;
        }
        return mensaje;
    }

}
