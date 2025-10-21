package org.example;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
       long tiempoInicio = System.currentTimeMillis();

       //Logs cambio de directorio
        String userDir = System.getProperty("user.dir");
        String mensaje = "****** Directorio del usuario:" + userDir + "******";
        //validar ruta en que se esta ejecutando el jar
        userDir = UtilidadesCommons.obtenerUserDir(userDir);
        //setear un jobss.server.base.dir el directorio base de ejecucion
        System.setProperty(ConstantesCommons.DIR_CONFIG_BASE,userDir);
        // Log de verificacion de directorio cambiado
        UtilidadesCommons.escribirMensajeEnLog(mensaje);
        mensaje = "***** Directorio modificado: " + userDir + " *****" ;
        UtilidadesCommons.escribirMensajeEnLog(mensaje);

        // Inicia proceso
        mensaje = "***** INICIANDO PROCESO SRVreporteportabilidad *****";
        UtilidadesCommons.escribirMensajeEnLog(mensaje);

        if(ReportePortabilidadNuevoCntrl.getResponseProcesarArchivo().getCodigoOperacion() == 1) {
            // Comienza proceso de traspaso de TT a TA.
            mensaje = "***** Comienza envio de tabla temporal (TT) a tabla historica (TA) *****";
            UtilidadesCommons.escribirMensajeEnLog(mensaje);
            ReportePortabilidadNuevoCntrl.enviarTablaTemporal(ConstantesReportePortabilidad.CLAVESSP.SP_00011);
            if(ReportePortabilidadNuevoCntrl.getResponseEnviarTablaTemporal().getCodigoOperacion() == 1) {
                mensaje = "***** Comienza creacion de reporte *****";
                UtilidadesCommons.escribirMensajeEnLog(mensaje);
                ReportePortabilidadNuevoCntrl.generarArchivoReporte(ConstantesReportePortabilidad.CLAVESSP.SP_00012);
                ReportePortabilidadNuevoCntrl.enviarEmail(null);
            }
            else
                ReportePortabilidadNuevoCntrl.enviarEmail("Error al enviar registros de tabla temporal a tabla historica");
        } else {
            if(ReportePortabilidadNuevoCntrl.getArchivoEncontrado())
                ReportePortabilidadNuevoCntrl.enviarEmail("Error al cargar registros a tabla temporal");
            else
                ReportePortabilidadNuevoCntrl.enviarEmail("El archivo no existe");
        }
        mensaje = "***** Fin del proceso SRVreporteportabilidad *****";
        UtilidadesCommons.escribirMensajeEnLog(mensaje);

        long tiempoFin = System.currentTimeMillis();
        long tiempoEjecucionMillis = tiempoFin - tiempoInicio;
        double tiempoEjecucionSegundos = tiempoEjecucionMillis / ConstantesReportePortabilidad.MIL;
        UtilidadesCommons.escribirMensajeEnLog("Tiempo de ejecución: " + tiempoEjecucionSegundos + " segundos");
    }
}
