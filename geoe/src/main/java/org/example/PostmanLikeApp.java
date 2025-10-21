package org.example;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.apache.http.HttpResponse;

import java.io.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PostmanLikeApp {

    public static void main(String[] args) {
        String csvInput = "E:\\Users\\1058065\\Desktop\\centro.csv";
        String csvOutput = "resultado.csv";
        String url = "http://10.51.216.228:8380/Callcenter/servicio/MonitorService/ejecutaCadenaTXN";

        try (
                CSVReader reader = new CSVReader(new FileReader(csvInput));
                CSVWriter writer = new CSVWriter(new FileWriter(csvOutput))
        ) {
            writer.writeNext(new String[]{"Sucursal", "CVEGEO"});

            String[] nextLine;
            while ((nextLine = reader.readNext()) != null) {
                String sucursal = nextLine[0];

                String datos = "TERMINAL/@@~ENTITY/0127~BRANCH/0184~USER/B245749~OPCION/C~CENTRO/" + sucursal +
                        "~TXTLIB1/~TXTLIB2/~TXTLIB3/~DECLIB1/~DECLIB2/~DECLIB3/";

                String response = sendPostRequest(url, "TC75", datos, "MEXICO");
                System.out.println("Respuesta completa: " + response);

                String cvegeo = extractCvegeo(response);
                writer.writeNext(new String[]{sucursal, cvegeo});
                System.out.println("Sucursal: " + sucursal + " → CVEGEO: " + cvegeo);
            }

            System.out.println("Archivo resultado.csv generado correctamente.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String sendPostRequest(String url, String transaccion, String datos, String nomPais) throws Exception {
        CloseableHttpClient client = HttpClients.createDefault();
        HttpPost post = new HttpPost(url);

        List<BasicNameValuePair> params = new ArrayList<>();
        params.add(new BasicNameValuePair("transaccion", transaccion));
        params.add(new BasicNameValuePair("datos", datos));
        params.add(new BasicNameValuePair("nomPais", nomPais));

        post.setEntity(new UrlEncodedFormEntity(params, "UTF-8"));
        post.setHeader("Content-Type", "application/x-www-form-urlencoded");

        HttpResponse response = client.execute(post);
        String result = EntityUtils.toString(response.getEntity());
        client.close();

        return result;
    }

    private static String extractCvegeo(String response) {
        Pattern pattern = Pattern.compile("CVEGEO/\\s*(\\d+)");
        Matcher matcher = pattern.matcher(response);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "No encontrado";
    }
}