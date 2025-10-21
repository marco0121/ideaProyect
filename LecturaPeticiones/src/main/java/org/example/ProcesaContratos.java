package org.example;
import java.io.*;
import java.nio.file.*;
import java.net.URI;
import java.net.http.*;
import java.util.*;
import java.util.concurrent.*;
import com.fasterxml.jackson.databind.*;

public class ProcesaContratos {

    private static final String CARPETA_ENTRADA = "entrada_json";
    private static final String CARPETA_PDFS = "pdfs";
    private static final String ARCHIVO_RESULTADOS = "resultados.csv";
    private static final int NUM_HILOS = 8; // Puedes cambiar este valor

    private static final HttpClient client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.ALWAYS)
            .build();
    private static final ObjectMapper mapper = new ObjectMapper();

    public static void main(String[] args) throws Exception {
        File folder = new File(CARPETA_ENTRADA);
        File[] archivos = folder.listFiles((dir, name) -> name.endsWith(".json"));

        if (archivos == null || archivos.length == 0) {
            System.out.println("No se encontraron archivos JSON en la carpeta " + CARPETA_ENTRADA);
            return;
        }

        ExecutorService executor = Executors.newFixedThreadPool(NUM_HILOS);
        List<Future<List<String>>> resultadosFuturos = new ArrayList<>();

        int total = archivos.length;
        int contador = 0;

        for (File archivo : archivos) {
            contador++;
            final int numArchivo = contador;
            resultadosFuturos.add(executor.submit(() -> {
                String nombreJson = archivo.getName().replace(".json", "");
                System.out.println("Procesando archivo " + numArchivo + " de " + total + ": " + archivo.getName());
                List<String> resultados = new ArrayList<>();
                try {
                    String jsonInput = Files.readString(archivo.toPath());

                    // 1. Primera consulta
                    HttpRequest request1 = HttpRequest.newBuilder()
                            .uri(URI.create("http://pruebas.digitalizacionserv.des:8081/WsCertContratos/service/GeneraContratos/insert"))
                            .header("Content-Type", "application/json")
                            .POST(HttpRequest.BodyPublishers.ofString(jsonInput))
                            .build();

                    HttpResponse<String> response1 = client.send(request1, HttpResponse.BodyHandlers.ofString());

                    // 2. Extraer URLs de documentos PDF
                    List<JsonNode> documentos = new ArrayList<>();
                    JsonNode root = mapper.readTree(response1.body());
                    if (root.isArray()) {
                        for (JsonNode doc : root) {
                            documentos.add(doc);
                        }
                    } else if (root.has("documentos")) {
                        for (JsonNode doc : root.get("documentos")) {
                            documentos.add(doc);
                        }
                    }

                    // Crear carpeta para los PDFs de este JSON
                    Path carpetaPdf = Paths.get(CARPETA_PDFS, nombreJson);
                    Files.createDirectories(carpetaPdf);

                    for (JsonNode doc : documentos) {
                        String numDoc = doc.has("documento") ? doc.get("documento").asText() : "desconocido";
                        String pdfUrl = doc.has("http") ? doc.get("http").asText() : null;
                        if (pdfUrl == null) continue;

                        // 3. Descargar PDF
                        try (InputStream in = client.send(
                                HttpRequest.newBuilder().uri(URI.create(pdfUrl)).build(),
                                HttpResponse.BodyHandlers.ofInputStream()
                        ).body()) {
                            Path pdfPath = carpetaPdf.resolve(numDoc + ".pdf");
                            Files.copy(in, pdfPath, StandardCopyOption.REPLACE_EXISTING);
                        } catch (Exception e) {
                            System.out.println("Error descargando PDF " + pdfUrl + " (" + nombreJson + "/" + numDoc + "): " + e.getMessage());
                        }

                        // 4. Segunda consulta por cada documento
                        String urlFinal = "";
                        try {
                            HttpRequest request2 = HttpRequest.newBuilder()
                                    .uri(URI.create("http://10.51.216.228:8380/Callcenter/servicio/MonitorService/consultaImagenes"))
                                    .header("Content-Type", "application/x-www-form-urlencoded")
                                    .POST(HttpRequest.BodyPublishers.ofString("url=" + pdfUrl))
                                    .build();

                            HttpResponse<String> response2 = client.send(request2, HttpResponse.BodyHandlers.ofString());
                            urlFinal = response2.body();
                        } catch (Exception e) {
                            System.out.println("Error en segunda consulta para " + pdfUrl + ": " + e.getMessage());
                        }

                        resultados.add(nombreJson + "," + numDoc + "," + pdfUrl + "," + urlFinal);
                    }
                } catch (Exception e) {
                    System.out.println("Error procesando " + archivo.getName() + ": " + e.getMessage());
                }
                System.out.println("Archivo procesado: " + archivo.getName());
                return resultados;
            }));
        }

        executor.shutdown();
        List<String> resultadosTotales = new ArrayList<>();
        for (Future<List<String>> futuro : resultadosFuturos) {
            try {
                resultadosTotales.addAll(futuro.get());
            } catch (Exception e) {
                System.out.println("Error en procesamiento paralelo: " + e.getMessage());
            }
        }

        // Guardar resultados en CSV
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(ARCHIVO_RESULTADOS))) {
            writer.write("ArchivoJSON,NumDocumento,URL_PDF,URL_Final\n");
            for (String linea : resultadosTotales) {
                writer.write(linea + "\n");
            }
        }
        System.out.println("¡Proceso terminado! Resultados guardados en " + ARCHIVO_RESULTADOS);
    }
}