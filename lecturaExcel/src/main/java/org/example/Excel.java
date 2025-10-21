package org.example;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Excel {

    private static final int THREAD_COUNT = Runtime.getRuntime().availableProcessors();

    public static void main(String[] args) throws Exception {
        String excelFilePath = "E:\\Users\\1058065\\Desktop\\EXPEDIENTESNUEVO.xlsx";
        FileInputStream fis = new FileInputStream(excelFilePath);
        Workbook workbook = new XSSFWorkbook(fis);
        Sheet sheet = workbook.getSheetAt(0);
        FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
        ObjectMapper mapper = new ObjectMapper();

        Set<String> camposDirectos = new HashSet<>(Arrays.asList(
                "origen", "numeroEmpleado", "Gaveta", "DescProd", "NumContrato",
                "LlaveProd", "dato02", "Pais", "Canal", "Sucursal", "Folio",
                "Origen", "CanalDig", "SucDig", "NumEmpleado", "StatusDoc", "Solicitud", "Documentos"
        ));

        Set<String> camposConFormatoDosDigitos = new HashSet<>(Arrays.asList(
                "DiaNa", "MesNa", "DiaSol", "MesSol", "BeneficDiaNa", "BeneficMesNa",
                "DiaNacimientoBeneficiario1", "MesNacimientoBeneficiario1",
                "DiaNaBeneficiario", "MesNaBeneficiario", "MesClie", "DiaClie"
        ));

        Set<String> camposDeFecha = new HashSet<>(Arrays.asList(
                "FechaFATCA", "FechaCuestionario", "FechaNa", "Fecha", "FechaCon", "FechaCte"
        ));

        Row headerRow = sheet.getRow(0);
        if (headerRow == null) {
            System.err.println("❌ Error: La fila de encabezados (fila 0) está vacía o no existe.");
            workbook.close();
            fis.close();
            return;
        }

        List<String> headers = new ArrayList<>();
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            Cell cell = headerRow.getCell(i);
            String header = (cell != null) ? cell.getStringCellValue().trim() : "columna_" + i;
            headers.add(header);
        }

        File outputDir = new File("output");
        if (!outputDir.exists()) outputDir.mkdirs();

        int totalRows = sheet.getLastRowNum();
        AtomicInteger progressCounter = new AtomicInteger(0);

        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        List<Future<Integer>> futures = new ArrayList<>();

        for (int rowIndex = 1; rowIndex <= totalRows; rowIndex++) {
            final int currentRow = rowIndex;

            futures.add(executor.submit(() -> {
                Row row = sheet.getRow(currentRow);
                if (row == null) return 0;

                Map<String, Object> jsonMap = new LinkedHashMap<>();

                String SolicitantMunicip = "";
                String SolicitantEdo = "";
                String FechaFATCAString = "";

                int dia = -1, mes = -1, año = -1;

                for (int j = 0; j < headers.size(); j++) {
                    String header = headers.get(j);
                    Cell cell = row.getCell(j, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                    String rawValue = getRawCellValue(cell, evaluator);

                    if (camposConFormatoDosDigitos.contains(header)) {
                        try {
                            int valor = Integer.parseInt(rawValue);
                            rawValue = String.format("%02d", valor);
                        } catch (NumberFormatException e) {
                            // Si no es número, lo dejamos como está
                        }
                    }

                    if (camposDeFecha.contains(header)) {
                        if (cell != null) {
                            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
                            if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                                Date fecha = cell.getDateCellValue();
                                rawValue = sdf.format(fecha);
                            } else if (cell.getCellType() == CellType.NUMERIC) {
                                Date fecha = DateUtil.getJavaDate(cell.getNumericCellValue());
                                rawValue = sdf.format(fecha);
                            } else if (cell.getCellType() == CellType.FORMULA) {
                                CellValue evaluated = evaluator.evaluate(cell);
                                if (evaluated != null && evaluated.getCellType() == CellType.NUMERIC) {
                                    Date fecha = DateUtil.getJavaDate(evaluated.getNumberValue());
                                    rawValue = sdf.format(fecha);
                                }
                            }
                        }
                        if (header.equalsIgnoreCase("FechaFATCA")) {
                            FechaFATCAString = rawValue;
                        }
                    }

                    if (header.equalsIgnoreCase("SolicitantMunicip")) SolicitantMunicip = rawValue;
                    if (header.equalsIgnoreCase("SolicitantEdo")) SolicitantEdo = rawValue;

                    if (header.equalsIgnoreCase("Dia")) {
                        try { dia = Integer.parseInt(rawValue); } catch (NumberFormatException ignored) {}
                    }
                    if (header.equalsIgnoreCase("Mes")) {
                        try { mes = Integer.parseInt(rawValue); } catch (NumberFormatException ignored) {}
                    }
                    if (header.equalsIgnoreCase("Año")) {
                        try { año = Integer.parseInt(rawValue); } catch (NumberFormatException ignored) {}
                    }

                    if (camposDirectos.contains(header)) {
                        jsonMap.put(header, rawValue);
                    } else {
                        jsonMap.put(header, Map.of("texto", rawValue));
                    }
                }

                if (!SolicitantMunicip.isEmpty()) {
                    jsonMap.put("SolicitantMunicip", Map.of("texto", SolicitantMunicip));
                }
                if (!SolicitantEdo.isEmpty()) {
                    jsonMap.put("SolicitantEdo", Map.of("texto", SolicitantEdo));
                }
                if (!FechaFATCAString.isEmpty()) {
                    jsonMap.put("FechaFATCA", Map.of("texto", FechaFATCAString));
                }

                if (dia > 0 && mes > 0 && año > 0) {
                    String fechaFormateada = String.format("%02d/%02d/%04d", mes, dia, año);
                    jsonMap.put("FechaFormateada", fechaFormateada);
                }

                File jsonFile = new File(outputDir, "registro_" + currentRow + ".json");
                try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(jsonFile), "UTF-8"))) {
                    mapper.writeValue(writer, jsonMap);
                    System.out.println("✅ Archivo generado: " + jsonFile.getName());
                } catch (IOException e) {
                    System.err.println("❌ Error al escribir archivo JSON de la fila " + currentRow + ": " + e.getMessage());
                }

                int current = progressCounter.incrementAndGet();
                if (current % 100 == 0 || current == totalRows) {
                    showProgressBar(current, totalRows);
                }
                return 1;
            }));
        }

        executor.shutdown();
        executor.awaitTermination(2, TimeUnit.HOURS);

        int totalGenerated = 0;
        for (Future<Integer> future : futures) {
            totalGenerated += future.get();
        }

        workbook.close();
        fis.close();
        System.out.println("🎉 Proceso completado. Se generaron " + totalGenerated + " archivos JSON.");
    }

    private static String getRawCellValue(Cell cell, FormulaEvaluator evaluator) {
        if (cell == null) return "";

        try {
            CellType type = cell.getCellType();
            if (type == CellType.FORMULA) {
                CellValue cellValue = evaluator.evaluate(cell);
                type = cellValue.getCellType();
                switch (type) {
                    case STRING:
                        return cellValue.getStringValue().trim();
                    case NUMERIC:
                        double num = cellValue.getNumberValue();
                        return isInteger(num) ? String.valueOf((long) num) : BigDecimal.valueOf(num).toPlainString().trim();
                    case BOOLEAN:
                        return String.valueOf(cellValue.getBooleanValue()).trim();
                    default:
                        return "";
                }
            }

            switch (type) {
                case STRING:
                    return cell.getStringCellValue().trim();
                case NUMERIC:
                    double num = cell.getNumericCellValue();
                    return isInteger(num) ? String.valueOf((long) num) : BigDecimal.valueOf(num).toPlainString().trim();
                case BOOLEAN:
                    return String.valueOf(cell.getBooleanCellValue()).trim();
                case BLANK:
                default:
                    return "";
            }
        } catch (Exception e) {
            return "ERROR";
        }
    }

    private static boolean isInteger(double value) {
        return value == Math.floor(value) && !Double.isInfinite(value);
    }

    private static void showProgressBar(int current, int total) {
        int barLength = 50;
        int filledLength = (int) ((double) current / total * barLength);
        StringBuilder bar = new StringBuilder();
        bar.append("\r[");
        for (int i = 0; i < barLength; i++) {
            bar.append(i < filledLength ? "█" : " ");
        }
        bar.append("] ");
        bar.append(String.format("%d%% (%d/%d)", (current * 100) / total, current, total));
        System.out.print(bar.toString());
        if (current == total) System.out.println();
    }
}
