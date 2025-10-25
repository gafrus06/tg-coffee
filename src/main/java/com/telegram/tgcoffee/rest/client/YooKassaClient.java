package com.telegram.tgcoffee.rest.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class YooKassaClient {
    private final ObjectMapper om = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Value("${yookassa.shop-id}")   private String shopId;
    @Value("${yookassa.secret-key}") private String secretKey;

    public JsonNode createPayment(String jsonBody) {
        try {
            String basic = Base64.getEncoder()
                    .encodeToString((shopId + ":" + secretKey).getBytes(StandardCharsets.UTF_8));

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.yookassa.ru/v3/payments"))
                    .header(HttpHeaders.AUTHORIZATION, "Basic " + basic)
                    .header(HttpHeaders.CONTENT_TYPE, "application/json")
                    .header("Idempotence-Key", UUID.randomUUID().toString())
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                return om.readTree(resp.body());
            }
            throw new RuntimeException("YooKassa error " + resp.statusCode() + ": " + resp.body());
        } catch (Exception e) {
            throw new RuntimeException("YooKassa createPayment failed", e);
        }
    }
}
