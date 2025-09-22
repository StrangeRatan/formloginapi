package com.ratan.formloginapi.wallerConfiguration;


import com.walletmicroservice.DTO.VerifyPaymentRequest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class WalletClientService {

    private final RestTemplate restTemplate = new RestTemplate();

    // Get wallet by userId
    public WalletDto getWallet(Long userId) {
        String url = "http://localhost:8081/wallet/" + userId;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<WalletDto> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<WalletDto>() {
                }
        );

        return response.getBody();
    }

    // Create wallet if not exists
    public WalletDto createWallet(Long userId) {
        String url = "http://localhost:8081/wallet/create/" + userId;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<WalletDto> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                new ParameterizedTypeReference<WalletDto>() {
                }
        );

        return response.getBody();
    }

    // Recharge wallet
    public String rechargeWallet(Long userId, Long amount) {
        String url = "http://localhost:8081/wallet/addBalance"; // Wallet microservice

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-User-Id", String.valueOf(userId));  //  Pass logged-in studentId

        Map<String, Object> body = new HashMap<>();
        body.put("amount", amount);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                String.class
        );

        return response.getBody();

    }
    public String verifyPayment(Long userId, VerifyPaymentRequest request) {
        String url = "http://localhost:8081/wallet/verify";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-User-Id", String.valueOf(userId)); // userId passed automatically

        HttpEntity<VerifyPaymentRequest> entity = new HttpEntity<>(request, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                String.class
        );

        return response.getBody();
    }

}
