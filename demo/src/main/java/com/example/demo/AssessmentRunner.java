package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

@Component
public class AssessmentRunner implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
        System.out.println("------------------------------------------------");
        System.out.println("   STARTING BAJAJ HEALTH ASSESSMENT AUTOMATION  ");
        System.out.println("------------------------------------------------");

        RestTemplate restTemplate = new RestTemplate();

        // -------------------------------------------------------------
        // STEP 1: REGISTER
        // -------------------------------------------------------------
        String regUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        RegistrationRequest regRequest = new RegistrationRequest(
                "AKULA VENKATESWARA VARA PRASAD",
                "22BKT0131",
                "venkateswarakula4@gmail.com"
        );

        System.out.println("1. Sending Registration Request...");

        try {
            ResponseEntity<RegistrationResponse> responseEntity =
                    restTemplate.postForEntity(regUrl, regRequest, RegistrationResponse.class);

            RegistrationResponse response = responseEntity.getBody();

            if (response == null) {
                throw new RuntimeException("Registration response returned NULL.");
            }

            String webhookUrl = response.getWebhookUrl();
            String token = response.getAccessToken();

            System.out.println("   Success! Token received.");
            System.out.println("   Webhook URL: " + webhookUrl);

            // -------------------------------------------------------------
            // STEP 2: SQL SOLUTION
            // -------------------------------------------------------------
            String mySqlQuery =
                    "WITH EmployeeTotals AS (" +
                    "SELECT d.DEPARTMENT_NAME, SUM(p.AMOUNT) AS SALARY, " +
                    "CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS EMPLOYEE_NAME, " +
                    "TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, " +
                    "RANK() OVER (PARTITION BY d.DEPARTMENT_NAME ORDER BY SUM(p.AMOUNT) DESC) AS rnk " +
                    "FROM EMPLOYEE e " +
                    "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
                    "JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID " +
                    "WHERE DAY(p.PAYMENT_TIME) != 1 " +
                    "GROUP BY e.EMP_ID, d.DEPARTMENT_NAME, e.FIRST_NAME, e.LAST_NAME, e.DOB" +
                    ") " +
                    "SELECT DEPARTMENT_NAME, SALARY, EMPLOYEE_NAME, AGE " +
                    "FROM EmployeeTotals WHERE rnk = 1";

            System.out.println("2. Submitting SQL Solution...");

            // -------------------------------------------------------------
            // STEP 3: SUBMIT SOLUTION
            // -------------------------------------------------------------
            SolutionSubmission submission = new SolutionSubmission(mySqlQuery);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", token); // as per PDF

            HttpEntity<SolutionSubmission> entity = new HttpEntity<>(submission, headers);

            restTemplate.postForLocation(webhookUrl, entity);

            System.out.println("------------------------------------------------");
            System.out.println("   SOLUTION SUBMITTED SUCCESSFULLY!");
            System.out.println("------------------------------------------------");

        } catch (Exception e) {
            System.err.println("CRITICAL ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
