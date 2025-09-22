package com.example.bfh;

import com.example.bfh.entity.SolutionLog;
import com.example.bfh.entity.SolutionLogRepository;
import com.example.bfh.model.SolutionRequest;
import com.example.bfh.model.WebhookRequest;
import com.example.bfh.model.WebhookResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

@SpringBootApplication
public class BfhApplication implements CommandLineRunner {

    @Value("${app.name:Your Name}")
    private String name;
    
    @Value("${app.regNo:REG12345}")
    private String regNo;
    
    @Value("${app.email:your.email@example.com}")
    private String email;

    private final WebClient webClient;
    private final SolutionLogRepository solutionLogRepository;

    public BfhApplication(SolutionLogRepository solutionLogRepository) {
        this.solutionLogRepository = solutionLogRepository;
        this.webClient = WebClient.builder()
                .baseUrl("https://bfhldevapigw.healthrx.co.in")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public static void main(String[] args) {
        SpringApplication.run(BfhApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Starting BFH Qualifier App...");
        
        try {
            // Step 1: Generate webhook
            System.out.println("Calling generate webhook API...");
            WebhookRequest request = new WebhookRequest(name, regNo, email);
            
            WebhookResponse response = webClient.post()
                    .uri("/hiring/generateWebhook/JAVA")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(WebhookResponse.class)
                    .timeout(Duration.ofSeconds(30))
                    .block();
            
            if (response == null) {
                throw new RuntimeException("Failed to generate webhook");
            }
            
            System.out.println("Webhook generated successfully");
            
            // Step 2: Select question based on regNo
            String question = selectQuestion(regNo);
            System.out.println("Selected question: " + question + " (based on regNo: " + regNo + ")");
            
            // Step 3: Get SQL solution
            String finalQuery = getSqlSolution(question);
            System.out.println("Retrieved SQL solution for " + question);
            
            // Step 4: Save to database
            SolutionLog solutionLog = new SolutionLog();
            solutionLog.setRegNo(regNo);
            solutionLog.setQuestion(question);
            solutionLog.setFinalQuery(finalQuery);
            
            solutionLogRepository.save(solutionLog);
            System.out.println("Solution saved to database with ID: " + solutionLog.getId());
            
            // Step 5: Submit solution
            System.out.println("Submitting solution to webhook...");
            SolutionRequest solutionRequest = new SolutionRequest(finalQuery);
            
            webClient.post()
                    .uri(response.getWebhook())
                    .header(HttpHeaders.AUTHORIZATION, response.getAccessToken())
                    .bodyValue(solutionRequest)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .timeout(Duration.ofSeconds(30))
                    .block();
            
            System.out.println("✅ BFH Qualifier App completed successfully!");
            System.out.println("Question: " + question + ", RegNo: " + regNo + ", Solution submitted to webhook");
            
        } catch (Exception e) {
            System.err.println("❌ BFH Qualifier App failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String selectQuestion(String regNo) {
        // Extract last two digits
        String digitsOnly = regNo.replaceAll("[^0-9]", "");
        if (digitsOnly.length() < 2) {
            throw new IllegalArgumentException("Registration number must contain at least 2 digits");
        }
        
        String lastTwoDigits = digitsOnly.substring(digitsOnly.length() - 2);
        int lastTwoDigitsInt = Integer.parseInt(lastTwoDigits);
        
        // Return Q1 if odd, Q2 if even
        return (lastTwoDigitsInt % 2 == 1) ? "Q1" : "Q2";
    }

    private String getSqlSolution(String question) {
        if ("Q1".equals(question)) {
            return """
                SELECT
                    p.AMOUNT AS SALARY,
                    CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME,
                    TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE,
                    d.DEPARTMENT_NAME
                FROM PAYMENTS p
                JOIN EMPLOYEE e ON e.EMP_ID = p.EMP_ID
                JOIN DEPARTMENT d ON d.DEPARTMENT_ID = e.DEPARTMENT
                WHERE DAYOFMONTH(p.PAYMENT_TIME) <> 1
                ORDER BY p.AMOUNT DESC
                LIMIT 1;
                """;
        } else {
            return "/* TODO: Q2 final SQL here */";
        }
    }

}