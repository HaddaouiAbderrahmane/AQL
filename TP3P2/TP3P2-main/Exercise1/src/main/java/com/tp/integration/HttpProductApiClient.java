package com.tp.integration;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Real HTTP implementation of ProductApiClient that calls an external API.
 */
public class HttpProductApiClient implements ProductApiClient {
    private final String baseUrl;

    public HttpProductApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    @Override
    public Product getProduct(String productId) {
        try {
            URL url = new URL(baseUrl + "/api/products/" + productId);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            int responseCode = conn.getResponseCode();

            if (responseCode == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    response.append(line);
                }
                in.close();

                // Simple JSON parsing (no external library needed)
                String json = response.toString();
                String id = extractJsonValue(json, "id");
                String name = extractJsonValue(json, "name");
                double price = Double.parseDouble(extractJsonValue(json, "price"));
                return new Product(id, name, price);
            } else if (responseCode == 400) {
                throw new IncompatibleDataException("Format de donnée incompatible");
            } else {
                throw new ApiException("Échec d'appel d'API - HTTP " + responseCode);
            }
        } catch (IncompatibleDataException | ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Échec d'appel d'API: " + e.getMessage());
        }
    }

    private String extractJsonValue(String json, String key) {
        String pattern = "\"" + key + "\"";
        int keyIdx = json.indexOf(pattern);
        if (keyIdx == -1) return "";
        int colonIdx = json.indexOf(":", keyIdx);
        int valueStart = colonIdx + 1;
        // Skip whitespace
        while (valueStart < json.length() && json.charAt(valueStart) == ' ') valueStart++;
        
        if (json.charAt(valueStart) == '"') {
            // String value
            int valueEnd = json.indexOf('"', valueStart + 1);
            return json.substring(valueStart + 1, valueEnd);
        } else {
            // Numeric value
            int valueEnd = valueStart;
            while (valueEnd < json.length() && json.charAt(valueEnd) != ',' && json.charAt(valueEnd) != '}') {
                valueEnd++;
            }
            return json.substring(valueStart, valueEnd).trim();
        }
    }
}
