package com.baz.captacion.jobs.reporteportabilidad.main;

import com.baz.captacion.jobs.commons.utilidades.ConstantesCommons;
import com.baz.captacion.jobs.commons.utilidades.UtilidadesCommons;
import com.baz.captacion.jobs.reporteportabilidad.cntrl.ReportePortabilidadNuevoCntrl;
import com.baz.captacion.jobs.reporteportabilidad.utils.ConstantesReportePortabilidad;

/**
 * Clase principal que ejecuta un SP y genera un archivo TXT con los resultados.
 */
public class ReportePortabilidadNuevoInit {

    public static void main(String[] args) {

        long tiempoInicio = System.currentTimeMillis();

        // Obtener y configurar directorio base
        String userDir = System.getProperty("user.dir");
        String mensaje = "***** Directorio del usuario: " + userDir + " *****";
        userDir = UtilidadesCommons.obtenerUserDir(userDir);
        System.setProperty(ConstantesCommons.DIR_CONFIG_BASE, userDir);
        UtilidadesCommons.escribirMensajeEnLog(mensaje);
        mensaje = "***** Directorio modificado: " + userDir + " *****";
        UtilidadesCommons.escribirMensajeEnLog(mensaje);

        // Inicia proceso
        mensaje = "***** INICIANDO PROCESO SRVreporteportabilidad NUEVO *****";
        UtilidadesCommons.escribirMensajeEnLog(mensaje);

        // Ejecutar SP y generar archivo TXT
        ReportePortabilidadNuevoCntrl.generarArchivoDesdeSP(ConstantesReportePortabilidad.CLAVESSP.SP_00010);

        // Validar resultado
        if (ReportePortabilidadNuevoCntrl.getResponseArchivoGenerado().getCodigoOperacion() == 1) {
            mensaje = "Archivo generado correctamente.";
            UtilidadesCommons.escribirMensajeEnLog(mensaje);
            ReportePortabilidadNuevoCntrl.enviarEmail(null);
        } else {
            mensaje = "Error al generar archivo desde SP.";
            UtilidadesCommons.escribirMensajeEnLog(mensaje);
            ReportePortabilidadNuevoCntrl.enviarEmail("Error al generar archivo desde SP");
        }

        mensaje = "***** Fin del proceso SRVreporteportabilidad NUEVO *****";
        UtilidadesCommons.escribirMensajeEnLog(mensaje);

        long tiempoFin = System.currentTimeMillis();
        long tiempoEjecucionMillis = tiempoFin - tiempoInicio;
        double tiempoEjecucionSegundos = tiempoEjecucionMillis / ConstantesReportePortabilidad.MIL;
        UtilidadesCommons.escribirMensajeEnLog("Tiempo de ejecución: " + tiempoEjecucionSegundos + " segundos");
    }
}