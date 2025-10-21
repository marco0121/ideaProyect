package reporte;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class ReporteDis {

        public static void main(String[] args) {
            // Configuración de conexión
            String jdbcUrl = "jdbc:oracle:thin:@//localhost:1521/XEPDB1";
            String username = "tu_usuario";
            String password = "tu_contraseña";

            // Consulta SQL
            String query = "SELECT * FROM tu_tabla";

            // Ruta personalizada para guardar el archivo
            String rutaDestino = "C:/ruta/deseada/resultado.txt";

            try (
                    Connection conn = DriverManager.getConnection(jdbcUrl, username, password);
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(query);
                    BufferedWriter writer = new BufferedWriter(new FileWriter(rutaDestino))
            ) {
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();

                // Escribir encabezados
                for (int i = 1; i <= columnCount; i++) {
                    writer.write(metaData.getColumnName(i));
                    if (i < columnCount) writer.write(", ");
                }
                writer.newLine();

                // Escribir datos
                while (rs.next()) {
                    for (int i = 1; i <= columnCount; i++) {
                        String value = rs.getString(i);
                        writer.write(value != null ? value : "NULL");
                        if (i < columnCount) writer.write(", ");
                    }
                    writer.newLine();
                }

                System.out.println("Archivo generado exitosamente en: " + rutaDestino);

            } catch (Exception e) {
                System.err.println("Error al ejecutar el job:");
                e.printStackTrace();
            }
        }
    }