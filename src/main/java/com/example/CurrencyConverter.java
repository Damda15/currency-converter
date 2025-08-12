package com.example;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;
import java.util.Set;

public class CurrencyConverter {

    private static final HttpClient client = HttpClient.newHttpClient();

    // Lista simple de códigos válidos ISO 4217 para evitar errores 404
    private static final Set<String> VALID_CURRENCIES = Set.of(
            "USD", "EUR", "JPY", "GBP", "ARS", "AUD", "CAD", "CHF", "CNY", "SEK", "NZD"
    );

    private static String getApiKey() {
        String k = System.getenv("EXCHANGERATE_API_KEY");
        if (k == null || k.isBlank()) {
            System.err.println("ERROR: no encontré la variable de entorno EXCHANGERATE_API_KEY.");
            System.err.println("Define EXCHANGERATE_API_KEY antes de ejecutar el programa.");
            System.exit(1);
        }
        return k;
    }

    private static JsonObject fetchPair(String apiKey, String from, String to, String amountOpt)
            throws IOException, InterruptedException {
        String url = String.format("https://v6.exchangerate-api.com/v6/%s/pair/%s/%s", apiKey, from, to);
        if (amountOpt != null && !amountOpt.isBlank()) {
            url += "/" + amountOpt;
        }
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 200) {
            throw new IOException("HTTP " + resp.statusCode() + ": " + resp.body());
        }
        return JsonParser.parseString(resp.body()).getAsJsonObject();
    }

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            String apiKey = getApiKey();

            System.out.print("Desde (ej. USD): ");
            String from = sc.next().toUpperCase().trim();

            System.out.print("Hacia (ej. EUR): ");
            String to = sc.next().toUpperCase().trim();

            // Validación de códigos de moneda
            if (!VALID_CURRENCIES.contains(from)) {
                System.out.println("Código de moneda de origen inválido: " + from);
                return;
            }
            if (!VALID_CURRENCIES.contains(to)) {
                System.out.println("Código de moneda destino inválido: " + to);
                return;
            }

            System.out.print("Cantidad (ej. 10.5): ");
            String amount = sc.next().replace(",", ".").trim();

            JsonObject json = fetchPair(apiKey, from, to, amount);

            if (json.has("result") && json.get("result").getAsString().equals("error")) {
                System.err.println("API error: " + json.get("error-type").getAsString());
                return;
            }

            double rate = json.has("conversion_rate") ? json.get("conversion_rate").getAsDouble() : Double.NaN;
            BigDecimal result;

            if (json.has("conversion_result")) {
                result = BigDecimal.valueOf(json.get("conversion_result").getAsDouble());
            } else {
                BigDecimal amt = new BigDecimal(amount);
                result = amt.multiply(BigDecimal.valueOf(rate));
            }

            result = result.setScale(2, RoundingMode.HALF_UP);
            System.out.printf("%s %s = %s %s%n", amount, from, result.toPlainString(), to);

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
