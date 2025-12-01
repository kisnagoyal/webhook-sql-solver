package com.bajaj.challenge.webhook_sql_solvero.runner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

@Component
public class StartupRunner implements CommandLineRunner {

    private static final String GENERATE_WEBHOOK_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    private static final String NAME = "Kisna Goyal";
    private static final String REG_NO = "22BCE2367";
    private static final String EMAIL = "kisna2goyal@gmail.com";

    @Override
    public void run(String... args) throws Exception {

        RestTemplate restTemplate = new RestTemplate();

        // Prepare request body
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", NAME);
        requestBody.put("regNo", REG_NO);
        requestBody.put("email", EMAIL);

        // Headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);

        System.out.println("📡 Sending Generate Webhook Request...");

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    GENERATE_WEBHOOK_URL,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            System.out.println("✅ Webhook Generated Successfully!");
            System.out.println("Response: " + response.getBody());

            // Extract values from response JSON (fix applied)
            String webhookUrl = (String) response.getBody().get("webhook");
            String accessToken = (String) response.getBody().get("accessToken");

            System.out.println("📌 webhook: " + webhookUrl);
            System.out.println("🔑 accessToken: " + accessToken);

            String finalSqlQuery =
                    "SELECT d.DEPARTMENT_NAME, t.total_salary AS SALARY, " +
                            "CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS EMPLOYEE_NAME, " +
                            "TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE " +
                            "FROM ( SELECT p.EMP_ID, SUM(p.AMOUNT) AS total_salary " +
                            "FROM PAYMENTS p WHERE DAY(p.PAYMENT_TIME) != 1 GROUP BY p.EMP_ID ) t " +
                            "JOIN EMPLOYEE e ON t.EMP_ID = e.EMP_ID " +
                            "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
                            "WHERE (t.EMP_ID, t.total_salary) IN ( " +
                            "SELECT e2.EMP_ID, SUM(p2.AMOUNT) AS total_salary " +
                            "FROM EMPLOYEE e2 JOIN PAYMENTS p2 ON e2.EMP_ID = p2.EMP_ID " +
                            "WHERE DAY(p2.PAYMENT_TIME) != 1 GROUP BY e2.EMP_ID, e2.DEPARTMENT " +
                            "HAVING SUM(p2.AMOUNT) = ( SELECT MAX(inner_sum) FROM ( " +
                            "SELECT SUM(p3.AMOUNT) AS inner_sum FROM EMPLOYEE e3 " +
                            "JOIN PAYMENTS p3 ON e3.EMP_ID = p3.EMP_ID " +
                            "WHERE e3.DEPARTMENT = e2.DEPARTMENT AND DAY(p3.PAYMENT_TIME) != 1 " +
                            "GROUP BY e3.EMP_ID ) x ) ) ORDER BY d.DEPARTMENT_NAME;";

            Map<String, String> sqlBody = new HashMap<>();
            sqlBody.put("finalQuery", finalSqlQuery);

            HttpHeaders sqlHeaders = new HttpHeaders();
            sqlHeaders.setContentType(MediaType.APPLICATION_JSON);
            sqlHeaders.set("Authorization", accessToken);
            HttpEntity<Map<String, String>> sqlEntity = new HttpEntity<>(sqlBody, sqlHeaders);

            System.out.println("🚀 Submitting SQL Solution to Webhook...");

            ResponseEntity<String> sqlResponse = restTemplate.exchange(
                    webhookUrl,
                    HttpMethod.POST,
                    sqlEntity,
                    String.class
            );

            System.out.println("🎉 Webhook Response: " + sqlResponse.getBody());

        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
}
